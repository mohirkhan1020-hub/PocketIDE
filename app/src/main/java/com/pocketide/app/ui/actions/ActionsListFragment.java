package com.pocketide.app.ui.actions;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.pocketide.app.R;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.FragmentActionsBinding;
import com.pocketide.app.databinding.ItemWorkflowRunBinding;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActionsListFragment extends Fragment {
    private FragmentActionsBinding b;
    private final List<GitHubModels.WorkflowRun> runs = new ArrayList<>();
    private RunAdapter adapter;
    private String activeOwner = "", activeRepo = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentActionsBinding.inflate(inflater, container, false);
        adapter = new RunAdapter();
        b.rvRuns.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvRuns.setAdapter(adapter);

        b.btnRunWorkflow.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Select a repo workflow to dispatch", Toast.LENGTH_SHORT).show());

        loadLatestRepoRuns();
        return b.getRoot();
    }

    private void loadLatestRepoRuns() {
        ApiClient.get(requireContext()).getMyRepos().enqueue(new Callback<List<GitHubModels.Repo>>() {
            @Override
            public void onResponse(Call<List<GitHubModels.Repo>> call, Response<List<GitHubModels.Repo>> res) {
                if (res.isSuccessful() && res.body() != null && !res.body().isEmpty()) {
                    GitHubModels.Repo r = res.body().get(0);
                    activeOwner = r.owner != null ? r.owner.login : "";
                    activeRepo = r.name;
                    fetchRuns(activeOwner, activeRepo);
                }
            }
            @Override public void onFailure(Call<List<GitHubModels.Repo>> call, Throwable t) {}
        });
    }

    private void fetchRuns(String owner, String repo) {
        ApiClient.get(requireContext()).getWorkflowRuns(owner, repo)
                .enqueue(new Callback<GitHubModels.WorkflowRunsResponse>() {
                    @Override
                    public void onResponse(Call<GitHubModels.WorkflowRunsResponse> call, Response<GitHubModels.WorkflowRunsResponse> res) {
                        if (res.isSuccessful() && res.body() != null && res.body().workflowRuns != null) {
                            runs.clear();
                            runs.addAll(res.body().workflowRuns);
                            adapter.notifyDataSetChanged();
                        }
                    }
                    @Override public void onFailure(Call<GitHubModels.WorkflowRunsResponse> call, Throwable t) {}
                });
    }

    class RunAdapter extends RecyclerView.Adapter<RunAdapter.VH> {
        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(ItemWorkflowRunBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
        }
        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            GitHubModels.WorkflowRun r = runs.get(pos);
            h.vb.tvRunName.setText(r.name != null ? r.name : "Workflow Run");
            h.vb.tvRunMeta.setText("#" + r.runNumber + " • " + r.headBranch);
            boolean failed = "failure".equals(r.conclusion);
            boolean running = !"completed".equals(r.status);
            h.vb.tvStatusPill.setText(running ? getString(R.string.status_running) : (failed ? getString(R.string.status_failed) : getString(R.string.status_success)));
            h.vb.tvStatusPill.setBackgroundResource(running ? R.drawable.bg_pill_running : (failed ? R.drawable.bg_pill_failed : R.drawable.bg_pill_success));
            h.itemView.setOnClickListener(v -> {
                Intent i = new Intent(requireContext(), ActionRunDetailActivity.class);
                i.putExtra("owner", activeOwner);
                i.putExtra("repo", activeRepo);
                i.putExtra("run_id", r.id);
                i.putExtra("run_name", r.name);
                i.putExtra("branch", r.headBranch);
                startActivity(i);
            });
        }
        @Override public int getItemCount() { return runs.size(); }
        class VH extends RecyclerView.ViewHolder {
            final ItemWorkflowRunBinding vb;
            VH(ItemWorkflowRunBinding vb) { super(vb.getRoot()); this.vb = vb; }
        }
    }
}
