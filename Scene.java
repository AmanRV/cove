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
            image=landscape(index,width);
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
    // Locally drawn fallback for a fresh checkout without any private pictures.
    private static Bitmap landscape(int index,int width){
        int[][] palettes={
            {0xff171946,0xff6648a1,0xffff8b6b,0xffffdba0,0xffbf5866,0xff422766,0xff120e36},
            {0xff112858,0xff298eb5,0xff9ee1db,0xfffff1c7,0xff388790,0xff114967,0xff0a142d},
            {0xff3d2259,0xffc45288,0xffff9d7d,0xffffdd96,0xffb54156,0xff692053,0xff220b36}};
        int[] colors=palettes[index];
        Bitmap bitmap=Bitmap.createBitmap(width,width*9/16,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bitmap);
        c.scale(width/1920f,width/1920f);
        Paint brush=new Paint(3);
        brush.setDither(true);
        brush.setShader(new LinearGradient(0,0,0,710,
            new int[]{colors[0],colors[1],colors[2],colors[3]},null,Shader.TileMode.CLAMP));
        c.drawRect(0,0,1920,1080,brush);
        float x=1370-index*390;
        brush.setShader(new RadialGradient(x,478,620,0x72ffcb8f,0x00ffb276,Shader.TileMode.CLAMP));
        c.drawRect(0,0,1920,1080,brush);
        brush.setShader(new LinearGradient(0,350,0,573,0xfffff8da,0xffffb67c,Shader.TileMode.CLAMP));
        c.drawCircle(x,478,108,brush);
        for(int j=0;j<6;j++){
            Path path=new Path();path.moveTo(-5,1080);
            for(int i=-5;i<=1930;i+=3){
                double a=i*.0032+index+j*2.31;
                float y=555+73*j+(float)(64*Math.sin(a)+31*Math.sin(a*1.68+j)+7*Math.sin(a*5.8));
                path.lineTo(i,y);
            }
            path.lineTo(1930,1080);path.close();
            int start=j<2?colors[4]:j<4?colors[5]:colors[6];
            int end=j<2?colors[5]:colors[6];
            brush.setShader(new LinearGradient(0,465+j*75,80,790+j*75,start,end,Shader.TileMode.CLAMP));
            brush.setAlpha(120+j*25);c.drawPath(path,brush);
        }
        return bitmap;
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
}
