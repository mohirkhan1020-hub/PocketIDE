package com.pocketide.app.ui.pr;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityPrListBinding;
import com.pocketide.app.databinding.ItemPrBinding;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PrListActivity extends AppCompatActivity {
    private ActivityPrListBinding b;
    private String owner, repo;
    private final List<GitHubModels.PullRequest> items = new ArrayList<>();
    private PrAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityPrListBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        owner = getIntent().getStringExtra("owner");
        repo = getIntent().getStringExtra("repo");
        b.btnBack.setOnClickListener(v -> finish());

        adapter = new PrAdapter();
        b.rvPrs.setLayoutManager(new LinearLayoutManager(this));
        b.rvPrs.setAdapter(adapter);

        if (owner != null && repo != null) {
            ApiClient.get(this).getPulls(owner, repo, "open").enqueue(new Callback<List<GitHubModels.PullRequest>>() {
                @Override
                public void onResponse(Call<List<GitHubModels.PullRequest>> call, Response<List<GitHubModels.PullRequest>> res) {
                    if (res.isSuccessful() && res.body() != null) {
                        items.clear();
                        items.addAll(res.body());
                        adapter.notifyDataSetChanged();
                    }
                }
                @Override public void onFailure(Call<List<GitHubModels.PullRequest>> call, Throwable t) {}
            });
        }
    }

    class PrAdapter extends RecyclerView.Adapter<PrAdapter.VH> {
        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(ItemPrBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
        }
        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            GitHubModels.PullRequest pr = items.get(pos);
            h.vb.tvPrNum.setText("#" + pr.number + " • " + pr.state);
            h.vb.tvPrTitle.setText(pr.title);
            String head = pr.head != null ? pr.head.ref : "feature";
            String base = pr.base != null ? pr.base.ref : "main";
            h.vb.tvPrBranch.setText(head + " → " + base);
            h.itemView.setOnClickListener(v -> {
                Intent i = new Intent(PrListActivity.this, PrDetailActivity.class);
                i.putExtra("owner", owner);
                i.putExtra("repo", repo);
                i.putExtra("number", pr.number);
                i.putExtra("title", pr.title);
                startActivity(i);
            });
        }
        @Override public int getItemCount() { return items.size(); }
        class VH extends RecyclerView.ViewHolder {
            final ItemPrBinding vb;
            VH(ItemPrBinding vb) { super(vb.getRoot()); this.vb = vb; }
        }
    }
}
