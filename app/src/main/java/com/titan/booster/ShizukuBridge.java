package com.titan.booster;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

public final class ShizukuBridge {

    public static final String SHIZUKU_PACKAGE = "moe.shizuku.privileged.api";

    private ShizukuBridge() {
    }

    public static boolean isShizukuInstalled(Context context) {
        if (context == null) {
            return false;
        }
        try {
            PackageManager pm = context.getPackageManager();
            pm.getPackageInfo(SHIZUKU_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public static String getStatusSummary(Context context) {
        if (!isShizukuInstalled(context)) {
            return "Shizuku: App not installed";
        }
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(SHIZUKU_PACKAGE);
        if (launchIntent == null) {
            return "Shizuku: Installed (no launch intent)";
        }
        return "Shizuku: Ready for SDK binder integration";
    }
}
