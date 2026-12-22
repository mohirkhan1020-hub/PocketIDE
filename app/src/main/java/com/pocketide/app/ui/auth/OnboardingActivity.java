package com.pocketide.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketide.app.R;
import com.pocketide.app.databinding.ActivityOnboardingBinding;
import com.pocketide.app.util.TokenStore;

public class OnboardingActivity extends AppCompatActivity {
    private ActivityOnboardingBinding b;
    private int step = 0;

    private final int[] titles = {R.string.ob_title_1, R.string.ob_title_2, R.string.ob_title_3};
    private final int[] subs = {R.string.ob_sub_1, R.string.ob_sub_2, R.string.ob_sub_3};
    private final String[] dots = {"●  ○  ○", "○  ●  ○", "○  ○  ●"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        render();
        b.tvSkip.setOnClickListener(v -> finishOnboarding());
        b.btnNext.setOnClickListener(v -> {
            if (step < 2) {
                step++;
                render();
            } else {
                finishOnboarding();
            }
        });
    }

    private void render() {
        b.tvSlideTitle.setText(titles[step]);
        b.tvSlideSub.setText(subs[step]);
        b.tvDots.setText(dots[step]);
        b.btnNext.setText(step == 2 ? R.string.get_started : R.string.next);
    }

    private void finishOnboarding() {
        new TokenStore(this).setOnboarded(true);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
