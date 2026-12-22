package com.pocketide.app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.pocketide.app.R;
import com.pocketide.app.databinding.ActivityMainBinding;
import com.pocketide.app.ui.actions.ActionsListFragment;
import com.pocketide.app.ui.profile.ProfileActivity;
import com.pocketide.app.ui.repo.ReposFragment;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        b.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_repos) {
                loadFragment(new ReposFragment());
                return true;
            } else if (id == R.id.nav_actions) {
                loadFragment(new ActionsListFragment());
                return true;
            } else if (id == R.id.nav_more) {
                startActivity(new Intent(this, ProfileActivity.class));
                return false;
            }
            return false;
        });
    }

    public void loadFragment(Fragment f) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, f)
                .commit();
    }
}
