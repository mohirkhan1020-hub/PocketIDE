package com.pocketide.app.ui.settings;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketide.app.databinding.ActivitySettingsBinding;
import com.pocketide.app.util.LocaleManager;
import com.pocketide.app.util.ThemeManager;

public class SettingsActivity extends AppCompatActivity {
    private ActivitySettingsBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.btnBack.setOnClickListener(v -> finish());
        b.swAmoled.setChecked(ThemeManager.isAmoled(this));
        b.swAmoled.setOnCheckedChangeListener((v, checked) -> ThemeManager.setAmoled(this, checked));

        b.swWordWrap.setChecked(ThemeManager.isWordWrap(this));
        b.swWordWrap.setOnCheckedChangeListener((v, checked) -> ThemeManager.setWordWrap(this, checked));

        b.swBangla.setChecked("bn".equals(LocaleManager.getLanguage(this)));
        b.swBangla.setOnCheckedChangeListener((v, checked) ->
                LocaleManager.setLanguage(this, checked ? "bn" : "en"));

        b.btnTheme.setOnClickListener(v -> {
            String[] modes = {"Dark", "Light", "System"};
            new AlertDialog.Builder(this)
                    .setTitle("Theme")
                    .setItems(modes, (d, which) -> ThemeManager.setThemeMode(this, which))
                    .show();
        });

        b.btnClearCache.setOnClickListener(v -> {
            getCacheDir().delete();
            Toast.makeText(this, "Cache cleared", Toast.LENGTH_SHORT).show();
        });
    }
}
