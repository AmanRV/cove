package dev.amanrv.cove;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.InputStream;
import java.io.IOException;

/** Prepare only a small backdrop texture on the worker thread. */
final class Scene {
    final Bitmap full, frost;
    Scene(Context context,int index,int width) {
        Bitmap image = null;
        try (InputStream in = context.getAssets().open("scene"+index+".jpg")) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = width <= 1920 ? 2 : 1;
            image = BitmapFactory.decodeStream(in,null,options);
        } catch (IOException ignored) {}
        if (image == null) {
            image = Bitmap.createBitmap(480,270,Bitmap.Config.ARGB_8888);
            Paint p = new Paint();
            int[] hues = {0xff186885,0xff7e4864,0xff407866};
            p.setShader(new LinearGradient(0,0,360,270,hues[index],0xff0b1728,Shader.TileMode.CLAMP));
            new Canvas(image).drawRect(0,0,480,270,p);
        }
        full = image;
        // Three separable box passes approximate a Gaussian at 1/8 interface scale.
        int w=240,h=135;
        frost=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        new Canvas(frost).drawBitmap(full,null,new Rect(0,0,w,h),new Paint(Paint.FILTER_BITMAP_FLAG));
        int[] a=new int[w*h], b=new int[w*h];
        frost.getPixels(a,0,w,0,0,w,h);
        for(int pass=0;pass<3;pass++){
            blur(a,b,w,h);
            blur(b,a,h,w);
        }
        frost.setPixels(a,0,w,0,0,w,h);
        full.prepareToDraw();
        frost.prepareToDraw();
    }
    private static void blur(int[] src,int[] dst,int width,int height) {
        for(int y=0;y<height;y++) for(int x=0;x<width;x++){
            int r=0,g=0,b=0;
            for(int k=-5;k<=5;k++){
                int value=src[y*width+Math.min(width-1,Math.max(0,x+k))];
                r+=Color.red(value); g+=Color.green(value); b+=Color.blue(value);
            }
            dst[x*height+y]=Color.rgb(r/11,g/11,b/11);
        }
    }
    static final class Layer extends View {
        Scene scene;
        final Paint p=new Paint(3), tint=new Paint(3);
        final RectF screen=new RectF(0,0,1920,1080);
        final RectF dock=new RectF(42,744,1878,1008);
        final Path clip=new Path();
        Layer(Context c){
            super(c);
            clip.addRoundRect(dock,56,56,Path.Direction.CW);
            tint.setShader(new LinearGradient(0,744,0,1008,0x80fafaff,0x62e8e9f2,Shader.TileMode.CLAMP));
        }
        protected void onDraw(Canvas c){
            if(scene==null)return;
            c.scale(getWidth()/1920f,getHeight()/1080f);
            c.drawBitmap(scene.full,null,screen,p);
            c.save();
            c.clipPath(clip);
            c.drawBitmap(scene.frost,null,screen,p);
            c.drawRoundRect(dock,56,56,tint);
            c.restore();
        }
    }
}
