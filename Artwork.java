package dev.amanrv.cove;

import android.graphics.*;

/** Rasterize the shaped symbols at peak focus size. App wordmarks come from TV banners. */
final class Artwork {
    private final Bitmap image=Bitmap.createBitmap(640,384,Bitmap.Config.ARGB_8888);
    private final Canvas c=new Canvas(image);
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);

    static Bitmap render(int index){
        Artwork art=new Artwork();
        art.c.translate(320,192);
        switch(index){
            case 1:art.spotify();break;
            case 3:art.settings();break;
            case 4:art.store();break;
            default:throw new IllegalArgumentException("No symbol for index "+index);
        }
        art.image.prepareToDraw();
        return art.image;
    }
    private void gradient(float top,float bottom,int... colors){
        p.reset();p.setAntiAlias(true);
        p.setShader(new LinearGradient(0,top,0,bottom,colors,null,Shader.TileMode.CLAMP));
    }
    private void background(int... colors){
        gradient(-192,192,colors);
        c.drawRoundRect(-320,-192,320,192,79,79,p);
    }
    private void solid(int color){
        p.reset();p.setAntiAlias(true);p.setColor(color);
    }
    private void stroke(float w){
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    }
    private void spotify(){
        background(0xff393c95,0xff44479a,0xff5151a6);
        gradient(-150,150,0xff00ff81,0xff00eb70);
        c.drawCircle(0,0,150,p);
        for(int i=0;i<3;i++){
            Path wave=new Path();
            float base=-48+46*i, x=100-14*i;
            wave.moveTo(-x-5,base);
            wave.cubicTo(-x*.35f,base-22+i*3,x*.50f,base-15+i*3,x,base+16);
            solid(0xff155269);stroke(25-i*4.5f);
            c.drawPath(wave,p);
        }
    }
    private void settings(){
        background(0xff98e1ff,0xff629dff,0xff5078f8);
        Path gear=new Path();
        gear.addCircle(0,0,122,Path.Direction.CW);
        for(int i=0;i<36;i++){
            Path tooth=new Path();tooth.addRoundRect(-6,-146,6,-117,5,5,Path.Direction.CW);
            Matrix m=new Matrix();m.setRotate(i*10);tooth.transform(m);
            gear.op(tooth,Path.Op.UNION);
        }
        Path cut=new Path();cut.addCircle(0,0,104,Path.Direction.CW);
        gear.op(cut,Path.Op.DIFFERENCE);
        for(int i=0;i<3;i++){
            Path spoke=new Path();spoke.addRoundRect(-10,-114,10,0,9,9,Path.Direction.CW);
            Matrix m=new Matrix();m.setRotate(i*120+90);spoke.transform(m);
            gear.op(spoke,Path.Op.UNION);
        }
        Path center=new Path();center.addCircle(0,0,22,Path.Direction.CW);
        gear.op(center,Path.Op.UNION);
        cut.reset();cut.addCircle(0,0,10,Path.Direction.CW);
        gear.op(cut,Path.Op.DIFFERENCE);
        gradient(-146,146,0xfff1ffff,0xffcbf5ff,0xffafe4ff);
        c.drawPath(gear,p);
        for(int i=0;i<30;i++){
            c.save();c.rotate(i*12+6);
            solid(0xffc6f1ff);stroke(8);c.drawLine(0,-94,0,-79,p);
            c.restore();
        }
        solid(0xffd9f8ff);stroke(9);c.drawCircle(0,0,76,p);
    }
    private void bar(float x1,float y1,float x2,float y2,int top,int bottom){
        gradient(y1-17,y2+17,top,bottom);stroke(34);c.drawLine(x1,y1,x2,y2,p);
    }
    private void store(){
        background(0xff00bdff,0xff0096ff,0xff006bf7);
        bar(23,-109,-104,109,0xfff2fcff,0x9bbfddff);
        bar(-127,51,127,51,0xf0ecfcff,0xc997caff);
        bar(-23,-109,104,109,0xffd1f2ff,0xb19bceff);
    }
}
