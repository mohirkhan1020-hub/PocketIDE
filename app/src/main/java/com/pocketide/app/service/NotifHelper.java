package com.pocketide.app.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.pocketide.app.R;

public class NotifHelper {
    public static final String CHANNEL_BUILDS = "pocketide_builds";

    public static void createChannels(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_BUILDS, "Build & CI/CD Alerts", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    public static void showBuildNotif(Context ctx, String title, String msg) {
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, CHANNEL_BUILDS)
                .setSmallIcon(R.drawable.ic_logo_pocketide)
                .setContentTitle(title)
                .setContentText(msg)
                .setAutoCancel(true);
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify((int) System.currentTimeMillis(), b.build());
    }
}
