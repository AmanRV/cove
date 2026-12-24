package dev.amanrv.cove;

import android.graphics.*;
import android.content.Context;
import java.io.*;

final class Skin {
    final Paint p=new Paint(3), line=new Paint(3), monogram=new Paint(3);
    final RectF pill=new RectF(),card=new RectF(-125,-75,125,75);
    final Path shape=new Path(),chevron=new Path();
    final Shader light=new RadialGradient(0,0,170,0x60ffffff,0x00ffffff,Shader.TileMode.CLAMP);
    final Shader edge=new LinearGradient(-126,-75,110,76,new int[]{0xe6ffffff,0x25ffffff,0x08ffffff,0x8cffffff},null,Shader.TileMode.CLAMP);
    final Shader satin=new LinearGradient(0,-75,0,75,0x24ffffff,0x09000000,Shader.TileMode.CLAMP);
    final Shader avatar=new LinearGradient(0,55,0,106,0xffffd4cb,0xffbb619a,Shader.TileMode.CLAMP);
    final Shader shade=new LinearGradient(0,650,0,1080,0x00000000,0x77030a10,Shader.TileMode.CLAMP);
    final Matrix matrix=new Matrix();
    final Bitmap shadow=Bitmap.createBitmap(360,225,Bitmap.Config.ARGB_8888);
    final RectF bounds=new RectF(-180,-105,180,120);
    Skin(){
        Paint pen=new Paint(3);
        pen.setColor(0x72000000);
        pen.setMaskFilter(new BlurMaskFilter(8,BlurMaskFilter.Blur.NORMAL));
        new Canvas(shadow).drawRoundRect(31,22,329,200,37,37,pen);
        line.setStyle(Paint.Style.STROKE);line.setStrokeCap(Paint.Cap.ROUND);line.setStrokeJoin(Paint.Join.ROUND);
        chevron.moveTo(936,757);chevron.lineTo(960,748);chevron.lineTo(984,757);
    }
    void status(Canvas c,Scene current,Scene old,float alpha,Paint clock,String text,RectF screen){
        p.setShader(shade);c.drawRect(0,650,1920,1080,p);p.setShader(null);
        line.setColor(0xcaffffff);line.setStrokeWidth(5);
        c.drawPath(chevron,line);
        pill.set(1870-91-clock.measureText(text),50,1870,110);
        shape.reset();shape.addRoundRect(pill,30,30,Path.Direction.CW);
        c.save();c.clipPath(shape);
        if(old!=null)c.drawBitmap(old.frost,null,screen,p);
        p.setAlpha(old==null?255:(int)(255*alpha));
        c.drawBitmap(current.frost,null,screen,p);
        p.setColor(0x6920272e);c.drawRoundRect(pill,30,30,p);c.restore();
        border(c,pill,30);
        c.drawText(text,1802,89,clock);
        p.setColor(Color.WHITE);p.setShader(avatar);c.drawCircle(1840,80,25,p);p.setShader(null);
        monogram.setTypeface(clock.getTypeface());monogram.setColor(0xff532142);
        monogram.setTextSize(26);monogram.setTextAlign(Paint.Align.CENTER);
        c.drawText("A",1840,89,monogram);
    }
    void border(Canvas c,RectF bounds,float r){
        line.setStrokeWidth(1.25f);line.setColor(0x64ffffff);
        c.drawRoundRect(bounds,r,r,line);
    }
    void tile(Canvas c,Bitmap icon,float z,float drift){
        c.save();
        c.skew(0,drift*.036f);
        float scale=1+.219f*z;
        c.scale(scale,scale);
        p.setAlpha((int)(145+110*z));
        c.drawBitmap(shadow,null,bounds,p);
        p.setColor(Color.WHITE);
        c.drawBitmap(icon,null,card,p);
        p.setShader(satin);c.drawRoundRect(card,31,31,p);
        matrix.setTranslate(-56+drift*114,-72+12*z);
        light.setLocalMatrix(matrix);p.setShader(light);p.setAlpha((int)(23+150*z));
        c.drawRoundRect(card,31,31,p);p.setShader(null);p.setAlpha(255);
        line.setShader(edge);line.setStrokeWidth(.8f+1.25f*z);line.setAlpha((int)(95+160*z));
        c.drawRoundRect(card,31,31,line);line.setShader(null);
        c.restore();
    }
    static Bitmap art(Context context,int i) {
        if(i<0||i==4)return null;
        Bitmap b=Bitmap.createBitmap(600,360,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(b);
        Paint pen=new Paint(3);
        int[] colors={0xffffffff,0xff030303,0xff0b0b0b,0xff999a9f,0xfff8f8f8,0xff2bb9ff};
        int[] ends={0xfffdfdfd,0xff010101,0xff080808,0xff6f7076,0xffffffff,0xff175be3};
        pen.setShader(new LinearGradient(0,0,0,360,colors[i],ends[i],Shader.TileMode.CLAMP));
        c.drawRoundRect(0,0,600,360,74.4f,74.4f,pen);pen.setShader(null);
        if(i==5){
            pen.setColor(Color.WHITE);
            for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++){
                float a=300+x*78,d=180+y*78;
                c.drawRoundRect(a-31,d-31,a+31,d+31,14,14,pen);
            }
            return b;
        }
        String[] files={"544007664","324684580","363590051","settings"};
        try(InputStream in=context.getAssets().open(files[i]+".png")){
            Bitmap source=BitmapFactory.decodeStream(in);
            if(source==null)return null;
            int w=source.getWidth();
            float size=new float[]{365,339,360,424}[i];
            c.translate(300,180);c.scale(size/w,size/w);
            Path mask=new Path();
            if(i==3||i==1)mask.addCircle(0,0,w*(i==3?.351f:.414f),Path.Direction.CW);
            else if(i==0)mask.addRoundRect(-w*.45f,-w*.30f,w*.45f,w*.30f,w*.09f,w*.09f,Path.Direction.CW);
            else mask.addRoundRect(-w*.30f,-w*.38f,w*.30f,w*.38f,w*.07f,w*.07f,Path.Direction.CW);
            c.clipPath(mask);
            c.drawBitmap(source,-w*.5f,-w*.5f,pen);
            return b;
        }catch(IOException e){return null;}
    }
}
