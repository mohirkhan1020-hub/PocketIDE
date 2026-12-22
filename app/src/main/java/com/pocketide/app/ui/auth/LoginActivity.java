package com.pocketide.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.OAuthCredential;
import com.google.firebase.auth.OAuthProvider;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityLoginBinding;
import com.pocketide.app.ui.home.MainActivity;
import com.pocketide.app.util.TokenStore;
import java.util.Arrays;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding b;
    private TokenStore tokenStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        tokenStore = new TokenStore(this);

        b.btnGithub.setOnClickListener(v -> startGitHubOAuth());
        b.btnGoogle.setOnClickListener(v -> showPatDialog("Google / GitHub Token"));
        b.btnPat.setOnClickListener(v -> showPatDialog("GitHub Personal Access Token"));
    }

    private void startGitHubOAuth() {
        try {
            OAuthProvider.Builder provider = OAuthProvider.newBuilder("github.com");
            provider.setScopes(Arrays.asList("repo", "workflow", "read:user"));
            FirebaseAuth.getInstance()
                    .startActivityForSignInWithProvider(this, provider.build())
                    .addOnSuccessListener(res -> {
                        if (res.getCredential() instanceof OAuthCredential) {
                            String token = ((OAuthCredential) res.getCredential()).getAccessToken();
                            String user = res.getUser() != null && res.getUser().getDisplayName() != null
                                    ? res.getUser().getDisplayName() : "Developer";
                            if (token != null && !token.isEmpty()) {
                                tokenStore.saveToken(user, token);
                                goHome();
                                return;
                            }
                        }
                        showPatDialog("Enter GitHub Token");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "OAuth unavailable, use PAT token", Toast.LENGTH_SHORT).show();
                        showPatDialog("GitHub Personal Access Token");
                    });
        } catch (Exception e) {
            showPatDialog("GitHub Personal Access Token");
        }
    }

    private void showPatDialog(String title) {
        EditText et = new EditText(this);
        et.setHint("ghp_xxxxxxxxxxxxxxxxxxxx");
        et.setPadding(48, 32, 48, 32);
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(et)
                .setPositiveButton("Sign In", (d, w) -> {
                    String tok = et.getText().toString().trim();
                    if (tok.isEmpty()) return;
                    verifyAndSaveToken(tok);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void verifyAndSaveToken(String token) {
        tokenStore.saveToken("Developer", token);
        ApiClient.get(this).getMe().enqueue(new Callback<GitHubModels.User>() {
            @Override
            public void onResponse(Call<GitHubModels.User> call, Response<GitHubModels.User> res) {
                if (res.isSuccessful() && res.body() != null) {
                    tokenStore.saveToken(res.body().login, token);
                    goHome();
                } else {
                    Toast.makeText(LoginActivity.this, "Invalid token (" + res.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<GitHubModels.User> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Offline mode: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                goHome();
            }
        });
    }

    private void goHome() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
