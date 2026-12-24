package dev.amanrv.cove;

import android.graphics.*;

/** Rasterize at peak focus size once, without a lighting pass over the finished art. */
final class Artwork {
    private final Bitmap image=Bitmap.createBitmap(640,384,Bitmap.Config.ARGB_8888);
    private final Canvas c=new Canvas(image);
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final int[] TOP={0xffff5053,0xff3af47b,0xff29272b,0xffadb6c7,0xff41c3ff,0xff926afa};
    private static final int[] BASE={0xffe00029,0xff09ae4a,0xff070609,0xff515967,0xff1256e4,0xff4921bd};

    static Bitmap render(int index){
        Artwork art=new Artwork();
        art.c.translate(320,192);
        art.gradient(-192,192,TOP[index],BASE[index]);
        art.c.drawRoundRect(-320,-192,320,192,79,79,art.p);
        switch(index){
            case 0:art.youtube();break;
            case 1:art.spotify();break;
            case 2:art.netflix();break;
            case 3:art.settings();break;
            case 4:art.store();break;
            case 5:art.apps();break;
        }
        art.image.prepareToDraw();
        return art.image;
    }
    private void gradient(float top,float bottom,int... colors){
        p.reset();p.setAntiAlias(true);
        p.setShader(new LinearGradient(0,top,0,bottom,colors,null,Shader.TileMode.CLAMP));
    }
    private void solid(int color){
        p.reset();p.setAntiAlias(true);p.setColor(color);
    }
    private void stroke(float w){
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    }
    private void face(int color,float... coords){
        Path shape=new Path();shape.moveTo(coords[0],coords[1]);
        for(int i=2;i<coords.length;i+=2)shape.lineTo(coords[i],coords[i+1]);
        shape.close();solid(color);c.drawPath(shape,p);
    }
    private void youtube(){
        Path body=new Path();
        body.moveTo(0,-108);
        body.cubicTo(141,-108,154,-109,154,0);
        body.cubicTo(154,109,141,108,0,108);
        body.cubicTo(-141,108,-154,109,-154,0);
        body.cubicTo(-154,-109,-141,-108,0,-108);
        body.close();
        Path triangle=new Path();triangle.moveTo(-33,-49);triangle.lineTo(53,0);triangle.lineTo(-33,49);triangle.close();
        body.op(triangle,Path.Op.DIFFERENCE);
        gradient(-108,108,0xffffffff,0xfffff9fa,0xffffccd6);
        c.drawPath(body,p);
        gradient(-108,108,0xffffffff,0x88ffffff);stroke(3);c.drawPath(body,p);
    }
    private void spotify(){
        gradient(-136,136,0xff18261f,0xff030906);
        c.drawCircle(0,0,136,p);
        for(int i=0;i<3;i++){
            Path wave=new Path();
            float base=-48+44*i, x=91-14*i;
            wave.moveTo(-x-3,base);
            wave.cubicTo(-x*.35f,base-20+i*3,x*.50f,base-13+i*3,x,base+14);
            gradient(base-17,base+22,0xff50ff8c,0xff19d765);stroke(27-i*4.5f);
            c.drawPath(wave,p);
        }
    }
    private void netflix(){
        face(0xffbd0017,-79,-135,-26,-135,-26,129,-79,135);
        face(0xffbd0017,26,-135,79,-135,79,135,26,129);
        face(0xff750011,-79,-135,-26,55,-26,-8);
        face(0xff750011,26,8,26,-54,79,135);
        Path ribbon=new Path();ribbon.moveTo(-79,-135);ribbon.lineTo(-26,-135);
        ribbon.lineTo(79,135);ribbon.lineTo(26,129);ribbon.close();
        gradient(-135,135,0xffff3443,0xffed001b,0xffff1728);
        c.drawPath(ribbon,p);
    }
    private void settings(){
        gradient(-145,145,0xff49505d,0xffe1e6f1);
        c.drawCircle(0,0,146,p);
        gradient(-140,140,0xff080d16,0xff414958);
        c.drawCircle(0,0,141,p);
        for(int i=0;i<60;i++){
            solid(0xff858f9f);stroke(3);c.drawLine(0,-134,0,-113,p);
            c.rotate(6);
        }
        // A single machined wheel, with three cut-outs and a separate hub.
        Path wheel=new Path();
        wheel.addCircle(0,0,101,Path.Direction.CW);
        for(int i=0;i<32;i++){
            Path tooth=new Path();tooth.addRoundRect(-6,-123,6,-96,4,4,Path.Direction.CW);
            Matrix m=new Matrix();m.setRotate(i*11.25f);tooth.transform(m);
            wheel.op(tooth,Path.Op.UNION);
        }
        Path hole=new Path();hole.addCircle(0,0,80,Path.Direction.CW);
        wheel.op(hole,Path.Op.DIFFERENCE);
        for(int i=0;i<3;i++){
            Path spoke=new Path();spoke.addRoundRect(-12,-91,12,0,9,9,Path.Direction.CW);
            Matrix m=new Matrix();m.setRotate(i*120+60);spoke.transform(m);
            wheel.op(spoke,Path.Op.UNION);
        }
        Path center=new Path();center.addCircle(0,0,35,Path.Direction.CW);
        wheel.op(center,Path.Op.UNION);
        gradient(-123,123,0xffffffff,0xffd5dceb,0xff9ea9be);
        c.drawPath(wheel,p);
        gradient(-123,123,0xffffffff,0xffced7e8);stroke(2.5f);c.drawPath(wheel,p);
        solid(0xff303746);c.drawCircle(0,0,19,p);
        gradient(-15,15,0xfff8fcff,0xffabb8cc);c.drawCircle(0,0,14,p);
    }
    private void store(){
        gradient(-135,-48,0xffffffff,0xfface0ff);stroke(17);
        c.drawArc(-53,-132,53,0,180,180,false,p);
        gradient(-81,129,0xffffffff,0xffeaf8ff,0xffb5ddff);
        c.drawRoundRect(-119,-81,119,129,30,30,p);
        solid(0xfaffffff);stroke(3);c.drawRoundRect(-119,-81,119,129,30,30,p);
        c.translate(-3,24);
        face(0xff1783f6,-43,-61,19,0,-43,61);
        face(0xff04b75e,-43,-61,-35,-63,40,-21,18,1);
        face(0xfff33143,-43,61,-35,63,40,21,18,-1);
        face(0xffffb000,17,0,38,-22,65,-7,69,0,65,7,38,22);
    }
    private void apps(){
        for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++){
            float a=x*87,d=y*87;
            gradient(d-34,d+34,0xffffffff,0xfff2eaff,0xffc3b4ff);
            c.drawRoundRect(a-34,d-34,a+34,d+34,17,17,p);
            solid(0xbeffffff);stroke(2);c.drawRoundRect(a-34,d-34,a+34,d+34,17,17,p);
        }
    }
}
