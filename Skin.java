package dev.amanrv.cove;

import android.graphics.*;


final class Skin {
    final Paint p=new Paint(3), line=new Paint(3), monogram=new Paint(3);
    final RectF pill=new RectF(),card=new RectF(-125,-75,125,75);
    final Path shape=new Path(),chevron=new Path();
    final Shader edge=new LinearGradient(-126,-75,110,76,
            new int[]{0x8cffffff,0x12ffffff,0x05000000,0x29ffffff},null,Shader.TileMode.CLAMP);
    final Shader rim=new LinearGradient(0,758,0,1030,
            new int[]{0x54ffffff,0x10ffffff,0x15ffffff,0x49ffffff},
            new float[]{0,.27f,.74f,1},Shader.TileMode.CLAMP);
    final Shader accent=new RadialGradient(0,0,405,0x64ffffff,0x00ffffff,Shader.TileMode.CLAMP);
    final Shader avatar=new LinearGradient(0,55,0,106,0xffffd4cb,0xffbb619a,Shader.TileMode.CLAMP);
    final Shader shade=new LinearGradient(0,650,0,1080,0x00000000,0x77030a10,Shader.TileMode.CLAMP);
    final Matrix matrix=new Matrix();
    // Cache a soft, inset contact shadow. Only its falloff extends past the tile.
    final Bitmap contact=Bitmap.createBitmap(560,360,Bitmap.Config.ARGB_8888);
    final RectF footprint=new RectF(-140,-90,140,90);
    final Paint artwork=new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    final Paint shadow=new Paint(Paint.FILTER_BITMAP_FLAG);
    Skin(){
        Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        pen.setColor(0x58000000);
        pen.setMaskFilter(new BlurMaskFilter(10,BlurMaskFilter.Blur.NORMAL));
        new Canvas(contact).drawRoundRect(33,40,527,334,60,60,pen);
        contact.prepareToDraw();
        line.setStyle(Paint.Style.STROKE);line.setStrokeCap(Paint.Cap.ROUND);line.setStrokeJoin(Paint.Join.ROUND);
        chevron.moveTo(936,731);chevron.lineTo(960,722);chevron.lineTo(984,731);
    }
    void status(Canvas c,Scene current,Scene old,float alpha,Paint clock,String text,String date,RectF screen){
        p.setShader(shade);c.drawRect(0,650,1920,1080,p);p.setShader(null);
        line.setColor(0xcaffffff);line.setStrokeWidth(5);
        c.drawPath(chevron,line);
        pill.set(1870-91-clock.measureText(text),50,1870,110);
        capsule(c,current,old,alpha,screen);
        pill.set(50,50,96+clock.measureText(date),110);
        capsule(c,current,old,alpha,screen);
        c.drawText(date,pill.right-23,89,clock);
        c.drawText(text,1802,89,clock);
        p.setColor(Color.WHITE);p.setShader(avatar);c.drawCircle(1840,80,25,p);p.setShader(null);
        monogram.setTypeface(clock.getTypeface());monogram.setColor(0xff532142);
        monogram.setTextSize(26);monogram.setTextAlign(Paint.Align.CENTER);
        c.drawText("A",1840,89,monogram);
    }
    private void capsule(Canvas c,Scene current,Scene old,float alpha,RectF screen){
        p.setColor(Color.WHITE);
        shape.reset();shape.addRoundRect(pill,30,30,Path.Direction.CW);
        c.save();c.clipPath(shape);
        if(old!=null)c.drawBitmap(old.frost,null,screen,p);
        p.setAlpha(old==null?255:(int)(255*alpha));
        c.drawBitmap(current.frost,null,screen,p);
        p.setColor(0x6920272e);c.drawRoundRect(pill,30,30,p);c.restore();
        border(c,pill,30);
    }
    void border(Canvas c,RectF bounds,float r){
        line.setStrokeWidth(1.25f);line.setColor(0x64ffffff);
        c.drawRoundRect(bounds,r,r,line);
    }
    // Only the rim changes with focus. The artwork retains its original contrast.
    void dockEdge(Canvas c,RectF dock,float x){
        line.setStrokeWidth(1.2f);line.setAlpha(255);line.setShader(rim);
        c.drawRoundRect(dock,70,70,line);
        matrix.setTranslate(x,758);
        accent.setLocalMatrix(matrix);line.setShader(accent);
        c.drawRoundRect(dock,70,70,line);
        line.setShader(null);
    }
    void tile(Canvas c,Bitmap icon,float z){
        c.save();
        float scale=1+.219f*z;
        c.scale(scale,scale);
        shadow.setAlpha((int)(155+80*z));
        c.drawBitmap(contact,null,footprint,shadow);
        c.drawBitmap(icon,null,card,artwork);
        line.setShader(edge);line.setStrokeWidth(.65f+.45f*z);
        line.setAlpha((int)(78+118*z));
        c.drawRoundRect(card,31,31,line);
        line.setShader(null);
        c.restore();
    }
}
