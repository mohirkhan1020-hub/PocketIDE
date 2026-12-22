package com.pocketide.app.ui.issues;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.pocketide.app.R;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityIssuesBinding;
import com.pocketide.app.databinding.ItemIssueBinding;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class IssuesActivity extends AppCompatActivity {
    private ActivityIssuesBinding b;
    private String owner, repo, state = "open";
    private final List<GitHubModels.Issue> items = new ArrayList<>();
    private IssueAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityIssuesBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        owner = getIntent().getStringExtra("owner");
        repo = getIntent().getStringExtra("repo");

        b.btnBack.setOnClickListener(v -> finish());
        adapter = new IssueAdapter();
        b.rvIssues.setLayoutManager(new LinearLayoutManager(this));
        b.rvIssues.setAdapter(adapter);

        b.chipGroup.setOnCheckedStateChangeListener((g, ids) -> {
            state = b.chipClosed.isChecked() ? "closed" : "open";
            loadIssues();
        });

        b.fabNewIssue.setOnClickListener(v -> {
            Intent i = new Intent(this, NewIssueActivity.class);
            i.putExtra("owner", owner);
            i.putExtra("repo", repo);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadIssues();
    }

    private void loadIssues() {
        if (owner == null || repo == null) return;
        ApiClient.get(this).getIssues(owner, repo, state).enqueue(new Callback<List<GitHubModels.Issue>>() {
            @Override
            public void onResponse(Call<List<GitHubModels.Issue>> call, Response<List<GitHubModels.Issue>> res) {
                if (res.isSuccessful() && res.body() != null) {
                    items.clear();
                    items.addAll(res.body());
                    adapter.notifyDataSetChanged();
                }
            }
            @Override public void onFailure(Call<List<GitHubModels.Issue>> call, Throwable t) {}
        });
    }

    class IssueAdapter extends RecyclerView.Adapter<IssueAdapter.VH> {
        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(ItemIssueBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
        }
        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            GitHubModels.Issue it = items.get(pos);
            h.vb.tvIssueNum.setText("#" + it.number + " • " + it.state);
            h.vb.tvIssueTitle.setText(it.title);
            String author = it.user != null ? it.user.login : "user";
            h.vb.tvIssueMeta.setText(author + " • " + it.comments + " comments");
        }
        @Override public int getItemCount() { return items.size(); }
        class VH extends RecyclerView.ViewHolder {
            final ItemIssueBinding vb;
            VH(ItemIssueBinding vb) { super(vb.getRoot()); this.vb = vb; }
        }
    }
}
