package com.pocketide.app.ui.repo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityRepoDetailBinding;
import com.pocketide.app.ui.actions.ActionRunDetailActivity;
import com.pocketide.app.ui.editor.EditorActivity;
import com.pocketide.app.ui.issues.IssuesActivity;
import com.pocketide.app.ui.pr.PrListActivity;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RepoDetailActivity extends AppCompatActivity {
    private ActivityRepoDetailBinding b;
    private FileTreeAdapter adapter;
    private String owner, repo, branch, currentPath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityRepoDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        owner = getIntent().getStringExtra("owner");
        repo = getIntent().getStringExtra("repo");
        branch = getIntent().getStringExtra("branch");
        if (branch == null) branch = "main";

        b.tvRepoTitle.setText(repo);
        b.tvBranchChip.setText(branch + " ▾");
        b.btnBack.setOnClickListener(v -> finish());

        adapter = new FileTreeAdapter(item -> {
            if ("dir".equals(item.type)) {
                currentPath = item.path;
                loadDir();
            } else {
                Intent i = new Intent(this, EditorActivity.class);
                i.putExtra("owner", owner);
                i.putExtra("repo", repo);
                i.putExtra("branch", branch);
                i.putExtra("path", item.path);
                i.putExtra("sha", item.sha);
                startActivity(i);
            }
        });
        b.rvFiles.setLayoutManager(new LinearLayoutManager(this));
        b.rvFiles.setAdapter(adapter);

        b.btnUpDir.setOnClickListener(v -> {
            if (currentPath.contains("/")) {
                currentPath = currentPath.substring(0, currentPath.lastIndexOf("/"));
            } else {
                currentPath = "";
            }
            loadDir();
        });

        b.tvBranchChip.setOnClickListener(v -> showBranchPicker());
        b.btnNewFile.setOnClickListener(v -> showNewFileDialog());

        b.tabIssues.setOnClickListener(v -> {
            Intent i = new Intent(this, IssuesActivity.class);
            i.putExtra("owner", owner);
            i.putExtra("repo", repo);
            startActivity(i);
        });
        b.tabPrs.setOnClickListener(v -> {
            Intent i = new Intent(this, PrListActivity.class);
            i.putExtra("owner", owner);
            i.putExtra("repo", repo);
            startActivity(i);
        });
        b.tabActions.setOnClickListener(v -> {
            Intent i = new Intent(this, ActionRunDetailActivity.class);
            i.putExtra("owner", owner);
            i.putExtra("repo", repo);
            startActivity(i);
        });

        loadDir();
    }

    private void loadDir() {
        b.tvPath.setText(repo + "/" + currentPath);
        ApiClient.get(this).getDirContents(owner, repo, currentPath, branch)
                .enqueue(new Callback<List<GitHubModels.RepoContent>>() {
                    @Override
                    public void onResponse(Call<List<GitHubModels.RepoContent>> call, Response<List<GitHubModels.RepoContent>> res) {
                        if (res.isSuccessful() && res.body() != null) adapter.submit(res.body());
                    }
                    @Override
                    public void onFailure(Call<List<GitHubModels.RepoContent>> call, Throwable t) {
                        Toast.makeText(RepoDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showBranchPicker() {
        ApiClient.get(this).getBranches(owner, repo).enqueue(new Callback<List<GitHubModels.Branch>>() {
            @Override
            public void onResponse(Call<List<GitHubModels.Branch>> call, Response<List<GitHubModels.Branch>> res) {
                if (!res.isSuccessful() || res.body() == null) return;
                String[] names = new String[res.body().size()];
                for (int i = 0; i < res.body().size(); i++) names[i] = res.body().get(i).name;
                new AlertDialog.Builder(RepoDetailActivity.this)
                        .setTitle("Select Branch")
                        .setItems(names, (d, which) -> {
                            branch = names[which];
                            b.tvBranchChip.setText(branch + " ▾");
                            currentPath = "";
                            loadDir();
                        }).show();
            }
            @Override public void onFailure(Call<List<GitHubModels.Branch>> call, Throwable t) {}
        });
    }

    private void showNewFileDialog() {
        EditText et = new EditText(this);
        et.setHint("e.g. README.md or Main.java");
        et.setPadding(48, 32, 48, 32);
        new AlertDialog.Builder(this)
                .setTitle("Create New File")
                .setView(et)
                .setPositiveButton("Open Editor", (d, w) -> {
                    String fn = et.getText().toString().trim();
                    if (fn.isEmpty()) return;
                    String full = currentPath.isEmpty() ? fn : currentPath + "/" + fn;
                    Intent i = new Intent(this, EditorActivity.class);
                    i.putExtra("owner", owner);
                    i.putExtra("repo", repo);
                    i.putExtra("branch", branch);
                    i.putExtra("path", full);
                    i.putExtra("sha", "");
                    startActivity(i);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
