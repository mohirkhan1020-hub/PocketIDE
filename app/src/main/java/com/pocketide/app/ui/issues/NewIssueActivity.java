package com.pocketide.app.ui.issues;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityNewIssueBinding;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewIssueActivity extends AppCompatActivity {
    private ActivityNewIssueBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityNewIssueBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        String owner = getIntent().getStringExtra("owner");
        String repo = getIntent().getStringExtra("repo");
        b.btnBack.setOnClickListener(v -> finish());

        b.btnSubmit.setOnClickListener(v -> {
            String title = b.etTitle.getText().toString().trim();
            if (title.isEmpty()) return;
            String body = b.etBody.getText().toString();
            String rawLabels = b.etLabels.getText().toString().trim();
            List<String> labels = new ArrayList<>();
            if (!rawLabels.isEmpty()) {
                for (String s : rawLabels.split(",")) labels.add(s.trim());
            }
            ApiClient.get(this).createIssue(owner, repo, new GitHubModels.CreateIssueRequest(title, body, labels))
                    .enqueue(new Callback<GitHubModels.Issue>() {
                        @Override
                        public void onResponse(Call<GitHubModels.Issue> call, Response<GitHubModels.Issue> res) {
                            if (res.isSuccessful()) {
                                Toast.makeText(NewIssueActivity.this, "Issue created!", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        }
                        @Override public void onFailure(Call<GitHubModels.Issue> call, Throwable t) {}
                    });
        });
    }
}
