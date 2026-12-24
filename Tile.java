package dev.amanrv.cove;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

/** Use the installed app's own TV artwork so the wordmark stays current. */
final class Tile extends ImageView {
    Tile(Home home,String pkg) {
        super(home);
        setScaleType(ScaleType.FIT_XY);
        setBackgroundColor(0xffffffff);
        PackageManager pm=home.getPackageManager();
        try {
            ApplicationInfo info=pm.getApplicationInfo(pkg,0);
            Drawable banner=info.loadBanner(pm);
            if(banner==null && pm.getLeanbackLaunchIntentForPackage(pkg)!=null)
                banner=pm.getActivityBanner(pm.getLeanbackLaunchIntentForPackage(pkg));
            if(banner==null){
                banner=info.loadIcon(pm);
                setScaleType(ScaleType.FIT_CENTER);
            }
            setImageDrawable(banner);
        } catch(PackageManager.NameNotFoundException ignored) {
            setImageResource(android.R.drawable.ic_dialog_alert);
            setScaleType(ScaleType.CENTER_INSIDE);
        }
    }
}
