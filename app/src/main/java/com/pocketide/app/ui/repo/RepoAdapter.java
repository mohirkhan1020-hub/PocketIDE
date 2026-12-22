package com.pocketide.app.ui.repo;

import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ItemRepoBinding;
import java.util.ArrayList;
import java.util.List;

public class RepoAdapter extends RecyclerView.Adapter<RepoAdapter.VH> {
    public interface OnRepoClick { void onClick(GitHubModels.Repo repo); }
    private final List<GitHubModels.Repo> list = new ArrayList<>();
    private final OnRepoClick listener;

    public RepoAdapter(OnRepoClick listener) { this.listener = listener; }

    public void submit(List<GitHubModels.Repo> items) {
        list.clear();
        if (items != null) list.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemRepoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        GitHubModels.Repo r = list.get(pos);
        h.b.tvRepoName.setText(r.name);
        h.b.tvRepoDesc.setText(r.description != null ? r.description : "No description");
        h.b.tvVisibility.setText(r.isPrivate ? "Private" : "Public");
        h.b.tvLang.setText("● " + (r.language != null ? r.language : "Code"));
        h.b.tvStars.setText("★ " + r.stars);
        h.b.tvUpdated.setText(r.defaultBranch != null ? r.defaultBranch : "main");
        h.itemView.setOnClickListener(v -> listener.onClick(r));
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemRepoBinding b;
        VH(ItemRepoBinding b) { super(b.getRoot()); this.b = b; }
    }
}
