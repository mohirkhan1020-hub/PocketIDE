package com.pocketide.app.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.local.AppDatabase;
import com.pocketide.app.data.local.Entities;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivitySearchBinding;
import com.pocketide.app.ui.repo.RepoAdapter;
import com.pocketide.app.ui.repo.RepoDetailActivity;
import com.pocketide.app.util.TokenStore;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {
    private ActivitySearchBinding b;
    private RepoAdapter adapter;
    private final List<GitHubModels.Repo> all = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.btnBack.setOnClickListener(v -> finish());
        String user = new TokenStore(this).getUsername();

        adapter = new RepoAdapter(repo -> {
            Intent i = new Intent(this, RepoDetailActivity.class);
            i.putExtra("owner", repo.owner != null ? repo.owner.login : user);
            i.putExtra("repo", repo.name);
            i.putExtra("branch", repo.defaultBranch != null ? repo.defaultBranch : "main");
            startActivity(i);
        });
        b.rvResults.setLayoutManager(new LinearLayoutManager(this));
        b.rvResults.setAdapter(adapter);

        ApiClient.get(this).getMyRepos().enqueue(new Callback<List<GitHubModels.Repo>>() {
            @Override
            public void onResponse(Call<List<GitHubModels.Repo>> call, Response<List<GitHubModels.Repo>> res) {
                if (res.isSuccessful() && res.body() != null) {
                    all.clear();
                    all.addAll(res.body());
                    adapter.submit(all);
                }
            }
            @Override public void onFailure(Call<List<GitHubModels.Repo>> call, Throwable t) {}
        });

        b.etGlobalSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int c, int d) {
                String q = s.toString().trim().toLowerCase();
                if (!q.isEmpty()) {
                    AppDatabase.get(SearchActivity.this).dao()
                            .addSearch(new Entities.SearchHistoryEntity(q, System.currentTimeMillis()));
                }
                List<GitHubModels.Repo> filtered = new ArrayList<>();
                for (GitHubModels.Repo r : all) {
                    if (q.isEmpty() || (r.name != null && r.name.toLowerCase().contains(q))) filtered.add(r);
                }
                adapter.submit(filtered);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }
}
