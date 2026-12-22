package com.pocketide.app.service;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.pocketide.app.util.TokenStore;

public class BuildPollWorker extends Worker {
    public BuildPollWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        TokenStore store = new TokenStore(getApplicationContext());
        if (!store.isLoggedIn()) return Result.success();
        return Result.success();
    }
}
