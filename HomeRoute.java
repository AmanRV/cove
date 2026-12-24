package dev.amanrv.cove;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;

public final class HomeRoute extends AccessibilityService {
    public void onInterrupt() {}
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if ("com.google.android.apps.tv.launcherx.home.HomeActivity".contentEquals(String.valueOf(e.getClassName()))) {
            startActivity(new Intent(this, Home.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        }
    }
}
