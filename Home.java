package dev.amanrv.cove;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import java.text.SimpleDateFormat;

public final class Home extends Activity implements SurfaceHolder.Callback {
    final String[] apps={"com.google.android.youtube.tv","com.spotify.tv.android","com.netflix.ninja","com.android.tv.settings","com.android.vending"};
    final ExecutorService worker=Executors.newSingleThreadExecutor();
    final Handler ui=new Handler(Looper.getMainLooper());
    final Paint paint=new Paint(3),clock=new Paint(3),glass=new Paint(3);
    final RectF screen=new RectF(0,0,1920,1080), dock=new RectF(42,758,1878,1030);
    final Path clip=new Path();
    final Bitmap[] icons=new Bitmap[5];
    final float[] zoom={0,0,1,0,0},from=zoom.clone();
    final SimpleDateFormat time=new SimpleDateFormat("h:mm a",Locale.US);
    final Skin skin=new Skin();

    String label="", dateLabel="";
    SurfaceView surface,strip;
    View transition;
    boolean gridOpen,gridReady;
    int generation;
    boolean stripReady;
    boolean ready,visible,loading;
    Scene scene,previous;
    int selected=2,index=-1,width;
    long move,fade,deadline;
    ArrayList<String> packages;
    ArrayList<String> names;
    Bitmap[] page;
    int cursor, pageStart;
    final Paint caption=new Paint(3);
    final Runnable release=()->{
        if(!visible){resetGrid();previous=null;scene=null;deadline=0;}
    };

    public void onCreate(Bundle state){
        super.onCreate(state);
        surface=new SurfaceView(this);
        FrameLayout root=new FrameLayout(this);
        root.addView(surface);
        strip=new SurfaceView(this);
        strip.setZOrderMediaOverlay(true);
        strip.getHolder().setFormat(PixelFormat.TRANSLUCENT);
        root.addView(strip,new FrameLayout.LayoutParams(-1,1,Gravity.BOTTOM));
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            FrameLayout.LayoutParams params=(FrameLayout.LayoutParams)strip.getLayoutParams();
            int h=Math.round((b-t)*288f/1080f);
            if(params.height!=h){
                params.height=h;
                params.bottomMargin=Math.round((b-t)*42f/1080f);
                strip.setLayoutParams(params);
            }
        });
        Display.Mode mode=getWindowManager().getDefaultDisplay().getMode();
        width=mode.getPhysicalWidth()>=3840?3840:1920;
        // One grid stays in place from first frame to dismissal. The compositor
        // moves the cached surface without uploading another wallpaper per frame.
        if(Build.VERSION.SDK_INT>=34){
            SurfaceView layer=new SurfaceView(this);
            layer.setZOrderOnTop(true);
            layer.getHolder().setFixedSize(width,width*9/16);
            layer.getHolder().addCallback(new SurfaceHolder.Callback(){
                public void surfaceCreated(SurfaceHolder h){}
                public void surfaceChanged(SurfaceHolder h,int f,int w,int height){
                    boolean first=!gridReady;
                    gridReady=true;
                    if(gridOpen){
                        refreshGrid();
                        if(first){
                            int ticket=generation;
                            layer.postOnAnimation(()->{
                                if(ticket==generation && gridOpen)animateGrid(true);
                            });
                        }
                    }
                }
                public void surfaceDestroyed(SurfaceHolder h){gridReady=false;}
            });
            transition=layer;
        }else{
            transition=new View(this){
                protected void onDraw(Canvas canvas){paintGrid(canvas);}
            };
            transition.setLayerType(View.LAYER_TYPE_HARDWARE,null);
        }
        transition.setVisibility(View.GONE);
        root.addView(transition,new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);
        surface.getHolder().setFixedSize(width,width*9/16);
        surface.getHolder().addCallback(this);
        strip.getHolder().setFixedSize(width,width*3/20);
        strip.getHolder().addCallback(new SurfaceHolder.Callback(){
            public void surfaceCreated(SurfaceHolder h){stripReady=true;}
            public void surfaceChanged(SurfaceHolder h,int f,int w,int height){drawTiles();}
            public void surfaceDestroyed(SurfaceHolder h){stripReady=false;}
        });
        clip.addRoundRect(dock,70,70,Path.Direction.CW);
        glass.setShader(new LinearGradient(0,758,0,1030,0x55202936,0x730a101e,Shader.TileMode.CLAMP));
        clock.setTypeface(Typeface.createFromAsset(getAssets(),"Inter.ttf"));
        clock.setTypeface(Typeface.create(clock.getTypeface(),600,false));
        clock.setTextSize(25);clock.setLetterSpacing(-0.03f);
        clock.setTextAlign(Paint.Align.RIGHT);clock.setColor(Color.WHITE);
        clock.setShadowLayer(12,1,3,0x66000000);
        for(int i=0;i<5;i++){
            icons[i]=makeTile(apps[i],i);
        }
        caption.setTypeface(clock.getTypeface());
        caption.setTextAlign(Paint.Align.CENTER);
    }
    Bitmap makeTile(String pkg,int i){
            if(i==1||i==3||i==4)return Artwork.render(i);
            Tile t=new Tile(this,pkg);
            t.layout(0,0,600,360);
            Bitmap iconBitmap=Bitmap.createBitmap(600,360,Bitmap.Config.ARGB_8888);
            Canvas icon=new Canvas(iconBitmap); Path mask=new Path();mask.addRoundRect(0,0,600,360,74,74,Path.Direction.CW);icon.clipPath(mask);t.draw(icon);
            iconBitmap.prepareToDraw();
            return iconBitmap;
    }

    public void surfaceCreated(SurfaceHolder holder){ready=true;draw();}
    public void surfaceChanged(SurfaceHolder holder,int format,int w,int h){draw();}
    public void surfaceDestroyed(SurfaceHolder holder){ready=false;}
    protected void onResume(){super.onResume();ui.removeCallbacks(release);visible=true;tick.run();}
    protected void onPause(){resetGrid();visible=false;ui.postDelayed(release,30000);ui.removeCallbacks(rotate);ui.removeCallbacks(tick);super.onPause();}
    protected void onDestroy(){ui.removeCallbacksAndMessages(null);worker.shutdownNow();super.onDestroy();}
    protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);
        resetGrid();draw();
    }
    final Runnable tick=new Runnable(){
        public void run(){
            long now=System.currentTimeMillis();
            time.setTimeZone(TimeZone.getDefault());
            label=time.format(new Date(now));
            dateLabel=DateLabel.format(now);
            if(SystemClock.elapsedRealtime()>=deadline)next(); else {ui.removeCallbacks(rotate);ui.postDelayed(rotate,deadline-SystemClock.elapsedRealtime());}
            draw();
            ui.removeCallbacks(this);
            ui.postDelayed(this,60000-now%60000);
        }
    };
    void next(){
        if(gridOpen){ui.removeCallbacks(rotate);ui.postDelayed(rotate,30000);return;}
        if(loading||previous!=null && visible && SystemClock.uptimeMillis()-fade<550)return;
        loading=true;
        index=(index+1)%3;
        worker.execute(()->{
            Scene loaded=new Scene(this,index,width);
            ui.post(()->{
                if(isDestroyed())return;
                previous=scene; scene=loaded;
                fade=SystemClock.uptimeMillis();loading=false;
                deadline=SystemClock.elapsedRealtime()+300000;
                ui.removeCallbacks(rotate);
                if(visible)ui.postDelayed(rotate,300000);
                draw();
            });
        });
    }
    final Runnable rotate=()->{if(visible)next();};
    final Runnable frame=this::draw;
    final Runnable tileFrame=this::drawTiles;

    void draw(){
        if(!ready||!visible||scene==null)return;
        long now=SystemClock.uptimeMillis();
        float alpha=Math.min(1f,(now-fade)/550f);
        if(alpha>=1)previous=null;
        SurfaceHolder holder=surface.getHolder();
        Canvas c=holder.lockHardwareCanvas();
        if(c==null)return;
        try{
            c.scale(c.getWidth()/1920f,c.getHeight()/1080f);
            if(previous!=null)c.drawBitmap(previous.full,null,screen,paint);
            paint.setAlpha(previous==null?255:(int)(255*alpha));
            c.drawBitmap(scene.full,null,screen,paint);
            paint.setAlpha(255);
            skin.status(c,scene,previous,alpha,clock,label,dateLabel,screen);
            c.save();c.clipPath(clip);
            if(previous!=null)c.drawBitmap(previous.frost,null,screen,paint);
            paint.setAlpha(previous==null?255:(int)(255*alpha));
            c.drawBitmap(scene.frost,null,screen,paint);
            paint.setAlpha(255);
            c.drawRoundRect(dock,70,70,glass);
            c.restore();


        }finally{holder.unlockCanvasAndPost(c);}
        surface.removeCallbacks(frame);
        if(previous!=null)surface.postOnAnimation(frame);
        else drawTiles();
    }
    // Isolate focus motion from the expensive full-screen wallpaper surface.
    void drawTiles(){
        if(!stripReady||!visible)return;
        long now=SystemClock.uptimeMillis();
        float t=Math.min(1f,(now-move)/185f);
        float u=(1-t)*(1-t)*(1-t);
        SurfaceHolder holder=strip.getHolder();
        Canvas c=holder.lockHardwareCanvas();
        if(c==null)return;
        try {
            c.drawColor(Color.TRANSPARENT,PorterDuff.Mode.CLEAR);

            c.scale(c.getWidth()/1920f,c.getHeight()/288f);
            c.translate(0,-750);
            float center=0;
            for(int i=0;i<5;i++){
                zoom[i]=from[i]*u+(i==selected?1-u:0);
                center+=zoom[i]*(960+(i-2f)*355);
            }
            skin.dockEdge(c,dock,center);
            for(int i=0;i<5;i++){
                c.save();
                c.translate(960+(i-2f)*355,894);
                c.scale(1.16f,1.16f);
                skin.tile(c,icons[i],zoom[i]);
                c.restore();
            }
        } finally {holder.unlockCanvasAndPost(c);}
        strip.removeCallbacks(tileFrame);
        if(t<1)strip.postOnAnimation(tileFrame);
    }
    public boolean onKeyDown(int key,KeyEvent event){
        if(gridOpen)return gridKey(key,event);
        switch(key){
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                int dest=Math.max(0,Math.min(4,selected+(key==21?-1:1)));
                if(dest!=selected){
                    System.arraycopy(zoom,0,from,0,5);
                    move=SystemClock.uptimeMillis();selected=dest;drawTiles();
                }
                return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:case KeyEvent.KEYCODE_ENTER:
                if(event.getRepeatCount()==0){open(apps[selected]);}return true;
            case KeyEvent.KEYCODE_DPAD_UP:
                if(event.getRepeatCount()==0)next();return true;
            case KeyEvent.KEYCODE_MENU:case KeyEvent.KEYCODE_DPAD_DOWN:
                if(event.getRepeatCount()==0)allApps();return true;
            case KeyEvent.KEYCODE_BACK:return true;
            default:return super.onKeyDown(key,event);
        }
    }
    public void onBackPressed(){closeGrid();}
    void open(String pkg){
        Intent intent=getPackageManager().getLeanbackLaunchIntentForPackage(pkg);
        if(intent==null)intent=getPackageManager().getLaunchIntentForPackage(pkg);
        try{
            if(intent!=null){startActivity(intent);return;}
        }catch(RuntimeException ignored){}
        Toast.makeText(this,"App unavailable. Open Play Store to install it.",Toast.LENGTH_SHORT).show();
    }
    void allApps(){
        if(scene==null)return;
        if(packages!=null){animateGrid(true);return;}
        PackageManager pm=getPackageManager();
        packages=new ArrayList<>();
        names=new ArrayList<>();
        Intent query=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> results=pm.queryIntentActivities(query,0);
        results.sort(new ResolveInfo.DisplayNameComparator(pm));
        for(ResolveInfo info:results){
            String pkg=info.activityInfo.packageName;
            if(!getPackageName().equals(pkg)&&!packages.contains(pkg)){
                packages.add(pkg); names.add(info.loadLabel(pm).toString());
            }
        }
        if(packages.isEmpty()){resetGrid();return;}
        cursor=Math.max(0,packages.indexOf(apps[selected]));
        loadPage();
        gridOpen=true;
        transition.setPivotX(surface.getWidth()/2f);
        transition.setPivotY(surface.getHeight());
        transition.setScaleX(1.042f);
        transition.setScaleY(1.042f);
        transition.setAlpha(0);
        transition.setVisibility(View.VISIBLE);
        if(!(transition instanceof SurfaceView)||gridReady){
            refreshGrid();
            animateGrid(true);
        }
    }
    void loadPage(){
        pageStart=cursor/15*15;
        page=new Bitmap[Math.min(15,packages.size()-pageStart)];
        for(int i=0;i<page.length;i++){
            String pkg=packages.get(i+pageStart);
            int n=Arrays.asList(apps).indexOf(pkg);
            page[i]=n>=0?icons[n]:makeTile(pkg,-1);
        }
        if(gridOpen)refreshGrid();
    }
    void paintGrid(Canvas c){
        if(page==null||scene==null)return;
        c.save();
        c.scale(c.getWidth()/1920f,c.getHeight()/1080f);
        drawGrid(c);
        c.restore();
    }
    void refreshGrid(){
        if(!(transition instanceof SurfaceView)){
            transition.invalidate();
            return;
        }
        if(!gridReady||!gridOpen||!visible)return;
        SurfaceHolder h=((SurfaceView)transition).getHolder();
        if(!h.getSurface().isValid())return;
        Canvas c=h.lockHardwareCanvas();
        if(c==null)return;
        try{paintGrid(c);}finally{h.unlockCanvasAndPost(c);}
    }
    void resetGrid(){
        generation++;
        transition.animate().cancel();
        gridOpen=false;
        gridReady=false;
        transition.setVisibility(View.GONE);
        packages=null;page=null;
    }
    void closeGrid(){
        if(gridOpen)animateGrid(false);
    }
    void animateGrid(boolean opening){
        int ticket=++generation;
        gridOpen=opening;
        transition.animate().cancel();
        if(transition instanceof SurfaceView && !gridReady){
            if(!opening)resetGrid();
            return;
        }
        transition.animate().alpha(opening?1:0)
            .scaleX(opening?1:1.042f).scaleY(opening?1:1.042f)
            .setDuration(opening?320:260)
            .setInterpolator(new android.view.animation.PathInterpolator(.32f,.1f,.25f,1))
            .withEndAction(()->{
                if(ticket==generation&&!opening)resetGrid();
            }).start();
    }
    boolean gridKey(int key,KeyEvent e){
        switch(key){
            case KeyEvent.KEYCODE_BACK:case KeyEvent.KEYCODE_MENU:closeGrid();return true;
            case KeyEvent.KEYCODE_DPAD_UP:if(cursor<5){closeGrid();return true;}cursor-=5;break;
            case KeyEvent.KEYCODE_DPAD_DOWN:if((cursor/5+1)*5<packages.size())cursor=Math.min(cursor+5,packages.size()-1);break;
            case KeyEvent.KEYCODE_DPAD_LEFT:cursor=Math.max(cursor-1,0);break;
            case KeyEvent.KEYCODE_DPAD_RIGHT:cursor=Math.min(cursor+1,packages.size()-1);break;
            case KeyEvent.KEYCODE_DPAD_CENTER:case KeyEvent.KEYCODE_ENTER:
                if(e.getRepeatCount()==0){String pkg=packages.get(cursor);resetGrid();open(pkg);}return true;
            default:return false;
        }
        if(cursor/15!=pageStart/15)loadPage();else refreshGrid();
        return true;
    }
    void drawGrid(Canvas c){
        c.drawBitmap(scene.frost,null,screen,paint);
        c.drawColor(0x99081220);
        caption.setTextSize(54);caption.setColor(Color.WHITE);caption.setTextAlign(Paint.Align.LEFT);
        c.drawText("Apps",100,112,caption);
        caption.setTextAlign(Paint.Align.CENTER);caption.setTextSize(30);
        for(int i=0;i<page.length;i++){
            boolean active=i+pageStart==cursor;
            float x=960+(i%5-2)*355,y=282+i/5*295;
            c.save();c.translate(x,y);
            if(active)c.scale(1.11f,1.11f);
            c.scale(1.2f,1.2f);skin.tile(c,page[i],0);
            c.restore();
            caption.setColor(active?Color.WHITE:0xbfffffff);
            String title=names.get(i+pageStart);
            while(caption.measureText(title)>310)title=title.substring(0,title.length()-2)+"…";
            c.drawText(title,x,y+146,caption);
        }
    }
}
