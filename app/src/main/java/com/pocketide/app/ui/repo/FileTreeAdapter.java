package com.pocketide.app.ui.repo;

import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.pocketide.app.R;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ItemFileBinding;
import java.util.ArrayList;
import java.util.List;

public class FileTreeAdapter extends RecyclerView.Adapter<FileTreeAdapter.VH> {
    public interface OnItemClick { void onClick(GitHubModels.RepoContent item); }
    private final List<GitHubModels.RepoContent> items = new ArrayList<>();
    private final OnItemClick listener;

    public FileTreeAdapter(OnItemClick listener) { this.listener = listener; }

    public void submit(List<GitHubModels.RepoContent> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
        return new VH(ItemFileBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        GitHubModels.RepoContent c = items.get(pos);
        boolean isDir = "dir".equals(c.type);
        h.b.ivType.setImageResource(isDir ? R.drawable.ic_folder : R.drawable.ic_file);
        h.b.tvFileName.setText(isDir ? c.name + "/" : c.name);
        h.b.tvFilePath.setText(c.path);
        h.b.tvFileSize.setText(isDir ? "" : (c.size < 1024 ? c.size + " B" : String.format("%.1f KB", c.size / 1024f)));
        h.itemView.setOnClickListener(v -> listener.onClick(c));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemFileBinding b;
        VH(ItemFileBinding b) { super(b.getRoot()); this.b = b; }
    }
}
