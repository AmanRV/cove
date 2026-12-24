package dev.amanrv.cove;

import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.content.pm.*;

final class Tile extends ImageView {
    Tile(Home home,String pkg,float scale) {
        super(home);
        setFocusable(true);
        setClickable(true);
        setScaleType(ScaleType.FIT_XY);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xffffffff,0xffe5ecf6});
        bg.setCornerRadius(29*scale);
        setBackground(bg);
        setClipToOutline(true);

        PackageManager pm=home.getPackageManager();
        try {
            ApplicationInfo info=pm.getApplicationInfo(pkg,0);
            setContentDescription(info.loadLabel(pm));
            {
                Drawable banner=info.loadBanner(pm);
                if(banner==null && pm.getLeanbackLaunchIntentForPackage(pkg)!=null) banner=pm.getActivityBanner(pm.getLeanbackLaunchIntentForPackage(pkg));
                if(banner==null) {banner=info.loadIcon(pm);setScaleType(ScaleType.FIT_CENTER);}
                setImageDrawable(banner);
            }
        } catch(Exception ignored){setContentDescription(pkg);}
    }
}
