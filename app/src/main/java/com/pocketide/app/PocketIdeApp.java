package com.pocketide.app;

import android.app.Application;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.pocketide.app.service.BuildPollWorker;
import com.pocketide.app.service.NotifHelper;
import com.pocketide.app.util.ThemeManager;
import java.util.concurrent.TimeUnit;

public class PocketIdeApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedTheme(this);
        NotifHelper.createChannels(this);
        scheduleBuildPolling();
    }

    private void scheduleBuildPolling() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
        PeriodicWorkRequest req = new PeriodicWorkRequest.Builder(
                BuildPollWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "pocketide_build_poll",
                ExistingPeriodicWorkPolicy.KEEP,
                req);
    }
}
