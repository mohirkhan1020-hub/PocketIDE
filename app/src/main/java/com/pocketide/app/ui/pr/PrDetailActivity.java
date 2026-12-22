package com.pocketide.app.ui.pr;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityPrDetailBinding;
import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PrDetailActivity extends AppCompatActivity {
    private ActivityPrDetailBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityPrDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        String owner = getIntent().getStringExtra("owner");
        String repo = getIntent().getStringExtra("repo");
        int number = getIntent().getIntExtra("number", 0);
        String title = getIntent().getStringExtra("title");

        b.tvPrHeader.setText("PR #" + number);
        if (title != null) b.tvPrTitle.setText(title);
        b.btnBack.setOnClickListener(v -> finish());

        ApiClient.get(this).getPrFiles(owner, repo, number).enqueue(new Callback<List<GitHubModels.PrFile>>() {
            @Override
            public void onResponse(Call<List<GitHubModels.PrFile>> call, Response<List<GitHubModels.PrFile>> res) {
                if (!res.isSuccessful() || res.body() == null) return;
                StringBuilder sb = new StringBuilder();
                for (GitHubModels.PrFile f : res.body()) {
                    sb.append("📄 ").append(f.filename)
                            .append(" (+").append(f.additions).append(" -").append(f.deletions).append(")\n");
                    if (f.patch != null) sb.append(f.patch).append("\n\n");
                }
                b.tvDiff.setText(sb.toString());
            }
            @Override public void onFailure(Call<List<GitHubModels.PrFile>> call, Throwable t) {}
        });

        b.btnMerge.setOnClickListener(v -> ApiClient.get(this).mergePr(owner, repo, number)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> res) {
                        if (res.isSuccessful()) {
                            Toast.makeText(PrDetailActivity.this, "PR #" + number + " Merged!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(PrDetailActivity.this, "Merge failed: " + res.code(), Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override public void onFailure(Call<ResponseBody> call, Throwable t) {}
                }));
    }
}
