package com.pocketide.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketide.app.databinding.ActivitySplashBinding;
import com.pocketide.app.ui.home.MainActivity;
import com.pocketide.app.util.TokenStore;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding b = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            TokenStore store = new TokenStore(this);
            Intent next;
            if (!store.isOnboarded()) {
                next = new Intent(this, OnboardingActivity.class);
            } else if (store.isLoggedIn()) {
                next = new Intent(this, MainActivity.class);
            } else {
                next = new Intent(this, LoginActivity.class);
            }
            startActivity(next);
            finish();
        }, 1200);
    }
}
