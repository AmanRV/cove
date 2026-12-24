package dev.amanrv.cove;

import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.content.pm.*;

final class Tile extends ImageView {
    Tile(Home home,String pkg,int index,float scale) {
        super(home);
        setFocusable(true);
        setClickable(true);
        setScaleType(ScaleType.FIT_XY);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                index==3 ? new int[]{0xffadbcca,0xff536375} : new int[]{0xffffffff,0xffe5ecf6});
        bg.setCornerRadius(29*scale);
        setBackground(bg);
        setClipToOutline(true);
        setElevation(9*scale);
        PackageManager pm=home.getPackageManager();
        try {
            ApplicationInfo info=pm.getApplicationInfo(pkg,0);
            setContentDescription(info.loadLabel(pm));
            if(index<3){
                Drawable banner=info.loadBanner(pm);
                if(banner==null && pm.getLeanbackLaunchIntentForPackage(pkg)!=null) banner=pm.getActivityBanner(pm.getLeanbackLaunchIntentForPackage(pkg));
                if(banner==null) {banner=info.loadIcon(pm);setScaleType(ScaleType.FIT_CENTER);}
                setImageDrawable(banner);
            }
        } catch(Exception ignored){setContentDescription(pkg);}
        if(index>=3) setImageBitmap(symbol(index));
    }

    private static Bitmap symbol(int index) {
        Bitmap bitmap=Bitmap.createBitmap(600,360,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bitmap);
        Paint p=new Paint(3);
        c.translate(300,180);
        if(index==3){
            p.setColor(0xfff5f8ff);
            p.setShadowLayer(8,0,4,0x33000000);
            Path gear=new Path();
            for(int i=0;i<8;i++){
                Matrix m=new Matrix();
                m.setRotate(45*i);
                Path tooth=new Path();
                tooth.addRoundRect(-20,-104,20,-64,9,9,Path.Direction.CW);
                tooth.transform(m); gear.op(tooth,Path.Op.UNION);
            }
            Path disk=new Path();
            disk.addCircle(0,0,84,Path.Direction.CW);gear.op(disk,Path.Op.UNION);
            disk.reset();disk.addCircle(0,0,40,Path.Direction.CW);gear.op(disk,Path.Op.DIFFERENCE);
            c.drawPath(gear,p);
        } else {
            c.translate(8,0);
            p.setStyle(Paint.Style.FILL_AND_STROKE);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(3);
            face(c,p,0xff4285f4,-80,-95,16,0,-80,95);
            face(c,p,0xff34a853,-80,-95,-67,-101,58,-36,17,2);
            face(c,p,0xffea4335,-80,95,-67,101,58,36,17,-2);
            face(c,p,0xfffbbc04,16,0,55,-37,99,-12,105,-5,105,5,99,12,55,37);
        }
        return bitmap;
    }
    private static void face(Canvas c,Paint p,int color,int... xy){
        Path path=new Path();path.moveTo(xy[0],xy[1]);
        for(int i=2;i<xy.length;i+=2)path.lineTo(xy[i],xy[i+1]);
        path.close();p.setColor(color);c.drawPath(path,p);
    }
}
