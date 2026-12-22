package com.pocketide.app.ui.templates;

import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketide.app.R;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityTemplatesBinding;
import java.nio.charset.StandardCharsets;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TemplatesActivity extends AppCompatActivity {
    private ActivityTemplatesBinding b;
    private final String[][] templates = {
            {"Flutter App", "Dart template"},
            {"Android Java", "Native Android"},
            {"Node.js API", "Express / JS"},
            {"Python CI/CD", "FastAPI + Actions"},
            {"Web Next.js", "Next.js 14"},
            {"Custom Template", "Blank + APK Workflow"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityTemplatesBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        b.btnBack.setOnClickListener(v -> finish());

        for (String[] t : templates) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card);
            card.setPadding(28, 32, 28, 32);
            card.setGravity(Gravity.CENTER_HORIZONTAL);

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(10, 10, 10, 10);
            card.setLayoutParams(lp);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(t[0]);
            tvTitle.setTextColor(getColor(R.color.text_primary));
            tvTitle.setTextSize(15);
            tvTitle.setGravity(Gravity.CENTER);

            TextView tvSub = new TextView(this);
            tvSub.setText(t[1]);
            tvSub.setTextColor(getColor(R.color.text_secondary));
            tvSub.setTextSize(12);
            tvSub.setGravity(Gravity.CENTER);

            TextView tvUse = new TextView(this);
            tvUse.setText(R.string.use_template);
            tvUse.setTextColor(getColor(R.color.accent_primary));
            tvUse.setTextSize(12);
            tvUse.setPadding(0, 20, 0, 0);

            card.addView(tvTitle);
            card.addView(tvSub);
            card.addView(tvUse);
            card.setOnClickListener(v -> promptCreateFromTemplate(t[0]));
            b.gridTemplates.addView(card);
        }
    }

    private void promptCreateFromTemplate(String templateName) {
        EditText et = new EditText(this);
        et.setHint("my-new-repo");
        et.setPadding(48, 32, 48, 32);
        new AlertDialog.Builder(this)
                .setTitle("Create " + templateName)
                .setView(et)
                .setPositiveButton("Create", (d, w) -> {
                    String name = et.getText().toString().trim();
                    if (name.isEmpty()) return;
                    createRepoWithWorkflow(name, templateName);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void createRepoWithWorkflow(String repoName, String templateName) {
        ApiClient.get(this).createRepo(new GitHubModels.CreateRepoRequest(
                repoName, "Created from PocketIDE " + templateName, false, true))
                .enqueue(new Callback<GitHubModels.Repo>() {
                    @Override
                    public void onResponse(Call<GitHubModels.Repo> call, Response<GitHubModels.Repo> res) {
                        if (res.isSuccessful() && res.body() != null && res.body().owner != null) {
                            pushBuildWorkflow(res.body().owner.login, res.body().name,
                                    res.body().defaultBranch != null ? res.body().defaultBranch : "main");
                        } else {
                            Toast.makeText(TemplatesActivity.this, "Failed: " + res.code(), Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override public void onFailure(Call<GitHubModels.Repo> call, Throwable t) {}
                });
    }

    private void pushBuildWorkflow(String owner, String repo, String branch) {
        String yml = "name: Build APK\non: [push, workflow_dispatch]\njobs:\n  build:\n    runs-on: ubuntu-latest\n    steps:\n      - uses: actions/checkout@v4\n";
        String b64 = Base64.encodeToString(yml.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        ApiClient.get(this).updateFile(owner, repo, ".github/workflows/build-apk.yml",
                new GitHubModels.FileUpdateRequest("Add PocketIDE CI workflow", b64, null, branch))
                .enqueue(new Callback<ResponseBody>() {
                    @Override public void onResponse(Call<ResponseBody> c, Response<ResponseBody> r) {
                        Toast.makeText(TemplatesActivity.this, "Repo & CI workflow ready!", Toast.LENGTH_LONG).show();
                        finish();
                    }
                    @Override public void onFailure(Call<ResponseBody> c, Throwable t) {}
                });
    }
}
