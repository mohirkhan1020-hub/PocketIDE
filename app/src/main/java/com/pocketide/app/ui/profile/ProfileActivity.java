package com.pocketide.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityProfileBinding;
import com.pocketide.app.ui.auth.LoginActivity;
import com.pocketide.app.ui.settings.SettingsActivity;
import com.pocketide.app.util.TokenStore;
import java.util.Set;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {
    private ActivityProfileBinding b;
    private TokenStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        store = new TokenStore(this);

        b.btnBack.setOnClickListener(v -> finish());
        b.btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        b.tvName.setText(store.getUsername());
        b.tvUsername.setText("@" + store.getUsername());

        ApiClient.get(this).getMe().enqueue(new Callback<GitHubModels.User>() {
            @Override
            public void onResponse(Call<GitHubModels.User> call, Response<GitHubModels.User> res) {
                if (res.isSuccessful() && res.body() != null) {
                    GitHubModels.User u = res.body();
                    b.tvName.setText(u.name != null ? u.name : u.login);
                    b.tvUsername.setText("@" + u.login);
                    b.tvStats.setText("Repos: " + u.publicRepos + "  •  Followers: " + u.followers + "  •  Following: " + u.following);
                    if (u.avatarUrl != null) {
                        Glide.with(ProfileActivity.this).load(u.avatarUrl).circleCrop().into(b.ivAvatar);
                    }
                }
            }
            @Override public void onFailure(Call<GitHubModels.User> call, Throwable t) {}
        });

        b.btnSwitchAccount.setOnClickListener(v -> {
            Set<String> accs = store.getAccounts();
            String[] arr = accs.toArray(new String[0]);
            new AlertDialog.Builder(this)
                    .setTitle("Switch Account")
                    .setItems(arr, (d, which) -> {
                        store.switchAccount(arr[which]);
                        recreate();
                    })
                    .setPositiveButton("Add Account", (d, w) -> startActivity(new Intent(this, LoginActivity.class)))
                    .show();
        });

        b.btnLogout.setOnClickListener(v -> {
            store.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
}
