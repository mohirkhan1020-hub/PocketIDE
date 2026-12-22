package com.pocketide.app.ui.actions;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityActionRunDetailBinding;
import com.pocketide.app.ui.artifacts.ArtifactsActivity;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActionRunDetailActivity extends AppCompatActivity {
    private ActivityActionRunDetailBinding b;
    private String owner, repo;
    private long runId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityActionRunDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        owner = getIntent().getStringExtra("owner");
        repo = getIntent().getStringExtra("repo");
        runId = getIntent().getLongExtra("run_id", 0);
        String name = getIntent().getStringExtra("run_name");
        if (name != null) b.tvRunTitle.setText(name);

        b.btnBack.setOnClickListener(v -> finish());
        b.btnViewLog.setOnClickListener(v -> {
            Intent i = new Intent(this, LogViewerActivity.class);
            i.putExtra("owner", owner);
            i.putExtra("repo", repo);
            i.putExtra("run_id", runId);
            startActivity(i);
        });
        b.btnArtifacts.setOnClickListener(v -> {
            Intent i = new Intent(this, ArtifactsActivity.class);
            i.putExtra("owner", owner);
            i.putExtra("repo", repo);
            i.putExtra("run_id", runId);
            startActivity(i);
        });
        b.btnRerun.setOnClickListener(v -> {
            if (runId == 0) return;
            ApiClient.get(this).rerunFailed(owner, repo, runId).enqueue(new Callback<ResponseBody>() {
                @Override public void onResponse(Call<ResponseBody> c, Response<ResponseBody> r) {
                    Toast.makeText(ActionRunDetailActivity.this, "Re-run triggered", Toast.LENGTH_SHORT).show();
                }
                @Override public void onFailure(Call<ResponseBody> c, Throwable t) {}
            });
        });
        b.btnCancel.setOnClickListener(v -> {
            if (runId == 0) return;
            ApiClient.get(this).cancelRun(owner, repo, runId).enqueue(new Callback<ResponseBody>() {
                @Override public void onResponse(Call<ResponseBody> c, Response<ResponseBody> r) {
                    Toast.makeText(ActionRunDetailActivity.this, "Run cancelled", Toast.LENGTH_SHORT).show();
                }
                @Override public void onFailure(Call<ResponseBody> c, Throwable t) {}
            });
        });

        if (runId > 0) loadJobs();
    }

    private void loadJobs() {
        ApiClient.get(this).getRunJobs(owner, repo, runId).enqueue(new Callback<GitHubModels.JobsResponse>() {
            @Override
            public void onResponse(Call<GitHubModels.JobsResponse> call, Response<GitHubModels.JobsResponse> res) {
                if (!res.isSuccessful() || res.body() == null || res.body().jobs == null) return;
                StringBuilder sb = new StringBuilder();
                for (GitHubModels.Job job : res.body().jobs) {
                    sb.append("Job: ").append(job.name).append("\n");
                    if (job.steps != null) {
                        for (GitHubModels.JobStep s : job.steps) {
                            String icon = "success".equals(s.conclusion) ? "✓ " : ("failure".equals(s.conclusion) ? "✕ " : "● ");
                            sb.append("  ").append(icon).append(s.name).append("\n");
                        }
                    }
                }
                b.tvSteps.setText(sb.toString());
            }
            @Override public void onFailure(Call<GitHubModels.JobsResponse> call, Throwable t) {}
        });
    }
}
