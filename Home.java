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
    final RectF screen=new RectF(0,0,1920,1080), dock=new RectF(42,744,1878,1008);
    final Path clip=new Path();
    final Bitmap[] icons=new Bitmap[5];
    final float[] zoom={0,0,1,0,0},from=new float[5];
    final SimpleDateFormat time=new SimpleDateFormat("HH:mm",Locale.getDefault());
    String label="";
    SurfaceView surface;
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
        if(!visible){previous=null;scene=null;deadline=0;page=null;packages=null;}
    };

    public void onCreate(Bundle state){
        super.onCreate(state);
        surface=new SurfaceView(this);
        setContentView(surface);
        Display.Mode mode=getWindowManager().getDefaultDisplay().getMode();
        width=mode.getPhysicalWidth()>=3840?3840:1920;
        surface.getHolder().setFixedSize(width,width*9/16);
        surface.getHolder().addCallback(this);
        clip.addRoundRect(dock,56,56,Path.Direction.CW);
        glass.setShader(new LinearGradient(0,744,0,1008,0x95fafaff,0x72e8e9f2,Shader.TileMode.CLAMP));
        clock.setTypeface(Typeface.createFromAsset(getAssets(),"Inter.ttf"));
        clock.setTextSize(72);clock.setLetterSpacing(-0.055f);
        clock.setTextAlign(Paint.Align.RIGHT);clock.setColor(0xdaffffff);
        clock.setShadowLayer(12,1,3,0x66000000);
        for(int i=0;i<5;i++){
            icons[i]=makeTile(apps[i],i);
        }
        caption.setTypeface(clock.getTypeface());
        caption.setTextAlign(Paint.Align.CENTER);
    }
    Bitmap makeTile(String pkg,int i){
            Tile t=new Tile(this,pkg,i,2);
            t.layout(0,0,600,360);
            Bitmap iconBitmap=Bitmap.createBitmap(600,360,Bitmap.Config.ARGB_8888);
            Canvas icon=new Canvas(iconBitmap); Path mask=new Path();mask.addRoundRect(0,0,600,360,54,54,Path.Direction.CW);icon.clipPath(mask);t.draw(icon);
            iconBitmap.prepareToDraw();
            return iconBitmap;
    }

    public void surfaceCreated(SurfaceHolder holder){ready=true;draw();}
    public void surfaceChanged(SurfaceHolder holder,int format,int w,int h){draw();}
    public void surfaceDestroyed(SurfaceHolder holder){ready=false;}
    protected void onResume(){super.onResume();ui.removeCallbacks(release);visible=true;tick.run();}
    protected void onPause(){visible=false;ui.postDelayed(release,30000);ui.removeCallbacks(rotate);ui.removeCallbacks(tick);super.onPause();}
    protected void onDestroy(){ui.removeCallbacksAndMessages(null);worker.shutdownNow();super.onDestroy();}
    protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);
        closeGrid();
    }
    final Runnable tick=new Runnable(){
        public void run(){
            long now=System.currentTimeMillis();
            label=time.format(new Date(now));
            if(SystemClock.elapsedRealtime()>=deadline)next(); else {ui.removeCallbacks(rotate);ui.postDelayed(rotate,deadline-SystemClock.elapsedRealtime());}
            draw();
            ui.removeCallbacks(this);
            ui.postDelayed(this,60000-now%60000);
        }
    };
    void next(){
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
    final RectF tile=new RectF();
    void draw(){
        if(!ready||!visible||scene==null)return;
        long now=SystemClock.uptimeMillis();
        float t=Math.min(1f,(now-move)/185f);
        float u=(1-t)*(1-t)*(1-t);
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
            c.save();c.clipPath(clip);
            if(previous!=null)c.drawBitmap(previous.frost,null,screen,paint);
            paint.setAlpha(previous==null?255:(int)(255*alpha));
            c.drawBitmap(scene.frost,null,screen,paint);
            paint.setAlpha(255);
            c.drawRoundRect(dock,56,56,glass);
            c.restore();
            c.drawText(label,1805,135,clock);
            for(int i=0;i<5;i++){
                zoom[i]=from[i]*u+(i==selected?1-u:0);
                float x=960+(i-2)*355, z=1+0.195f*zoom[i];
                c.save();c.translate(x,876);c.scale(z,z);
                tile.set(-150,-90,150,90);
                float radius=27;
                for(int j=6;j>0;j--){
                    float pad=j*(1.25f+zoom[i]);
                    paint.setColor(0x0c000000);
                    c.drawRoundRect(-150-pad,-84-pad,150+pad,96+pad,radius+pad,radius+pad,paint);
                }
                paint.setColor(Color.WHITE);
                c.drawBitmap(icons[i],null,tile,paint);
                c.restore();
            }
            if(packages!=null)drawGrid(c);
        }finally{holder.unlockCanvasAndPost(c);}
        surface.removeCallbacks(frame);
        if(t<1||previous!=null)surface.postOnAnimation(frame);
    }
    public boolean onKeyDown(int key,KeyEvent event){
        if(packages!=null)return gridKey(key,event);
        switch(key){
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                int dest=Math.max(0,Math.min(4,selected+(key==21?-1:1)));
                if(dest!=selected){
                    System.arraycopy(zoom,0,from,0,5);
                    move=SystemClock.uptimeMillis();selected=dest;draw();
                }
                return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:case KeyEvent.KEYCODE_ENTER:
                if(event.getRepeatCount()==0)open(apps[selected]);return true;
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
        if(packages.isEmpty()){closeGrid();return;}
        cursor=Math.max(0,packages.indexOf(apps[selected]));
        loadPage();
    }
    void loadPage(){
        pageStart=cursor/15*15;
        page=new Bitmap[Math.min(15,packages.size()-pageStart)];
        for(int i=0;i<page.length;i++){
            String pkg=packages.get(i+pageStart);
            int n=Arrays.asList(apps).indexOf(pkg);
            page[i]=n>=0?icons[n]:makeTile(pkg,-1);
        }
        draw();
    }
    void closeGrid(){packages=null;page=null;draw();}
    boolean gridKey(int key,KeyEvent e){
        switch(key){
            case KeyEvent.KEYCODE_BACK:case KeyEvent.KEYCODE_MENU:closeGrid();return true;
            case KeyEvent.KEYCODE_DPAD_UP:if(cursor<5){closeGrid();return true;}cursor-=5;break;
            case KeyEvent.KEYCODE_DPAD_DOWN:if((cursor/5+1)*5<packages.size())cursor=Math.min(cursor+5,packages.size()-1);break;
            case KeyEvent.KEYCODE_DPAD_LEFT:cursor=Math.max(cursor-1,0);break;
            case KeyEvent.KEYCODE_DPAD_RIGHT:cursor=Math.min(cursor+1,packages.size()-1);break;
            case KeyEvent.KEYCODE_DPAD_CENTER:case KeyEvent.KEYCODE_ENTER:
                if(e.getRepeatCount()==0){String pkg=packages.get(cursor);closeGrid();open(pkg);}return true;
            default:return false;
        }
        if(cursor/15!=pageStart/15)loadPage();else draw();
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
            if(active)c.scale(1.12f,1.12f);
            if(active)c.drawRoundRect(-154,-94,154,94,31,31,paint);
            tile.set(-150,-90,150,90);c.drawBitmap(page[i],null,tile,paint);
            c.restore();
            caption.setColor(active?Color.WHITE:0xbfffffff);
            String title=names.get(i+pageStart);
            while(caption.measureText(title)>310)title=title.substring(0,title.length()-2)+"…";
            c.drawText(title,x,y+146,caption);
        }
    }
}
