package com.pocketide.app.ui.repo;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.pocketide.app.R;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.FragmentReposBinding;
import com.pocketide.app.util.TokenStore;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReposFragment extends Fragment {
    private FragmentReposBinding b;
    private RepoAdapter adapter;
    private final List<GitHubModels.Repo> allRepos = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentReposBinding.inflate(inflater, container, false);
        String user = new TokenStore(requireContext()).getUsername();

        adapter = new RepoAdapter(repo -> {
            Intent i = new Intent(requireContext(), RepoDetailActivity.class);
            i.putExtra("owner", repo.owner != null ? repo.owner.login : user);
            i.putExtra("repo", repo.name);
            i.putExtra("branch", repo.defaultBranch != null ? repo.defaultBranch : "main");
            startActivity(i);
        });
        b.rvRepos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvRepos.setAdapter(adapter);

        b.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int c, int d) { filter(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        b.chipGroup.setOnCheckedStateChangeListener((g, ids) -> filter());
        b.fabNewRepo.setOnClickListener(v -> showCreateRepoDialog());

        loadRepos();
        return b.getRoot();
    }

    private void loadRepos() {
        ApiClient.get(requireContext()).getMyRepos().enqueue(new Callback<List<GitHubModels.Repo>>() {
            @Override
            public void onResponse(Call<List<GitHubModels.Repo>> call, Response<List<GitHubModels.Repo>> res) {
                if (res.isSuccessful() && res.body() != null) {
                    allRepos.clear();
                    allRepos.addAll(res.body());
                    filter();
                }
            }
            @Override
            public void onFailure(Call<List<GitHubModels.Repo>> call, Throwable t) {}
        });
    }

    private void filter() {
        if (b == null) return;
        String q = b.etSearch.getText().toString().toLowerCase().trim();
        int checked = b.chipGroup.getCheckedChipId();
        List<GitHubModels.Repo> out = new ArrayList<>();
        for (GitHubModels.Repo r : allRepos) {
            if (checked == R.id.chipPublic && r.isPrivate) continue;
            if (checked == R.id.chipPrivate && !r.isPrivate) continue;
            if (checked == R.id.chipStarred && r.stars <= 0) continue;
            if (q.isEmpty() || (r.name != null && r.name.toLowerCase().contains(q))) out.add(r);
        }
        adapter.submit(out);
    }

    private void showCreateRepoDialog() {
        LinearLayout ll = new LinearLayout(requireContext());
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(48, 32, 48, 16);
        EditText etName = new EditText(requireContext());
        etName.setHint("Repository name");
        EditText etDesc = new EditText(requireContext());
        etDesc.setHint("Description (optional)");
        ll.addView(etName);
        ll.addView(etDesc);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.new_repo)
                .setView(ll)
                .setPositiveButton("Create", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) return;
                    ApiClient.get(requireContext())
                            .createRepo(new GitHubModels.CreateRepoRequest(name, etDesc.getText().toString(), false, true))
                            .enqueue(new Callback<GitHubModels.Repo>() {
                                @Override
                                public void onResponse(Call<GitHubModels.Repo> call, Response<GitHubModels.Repo> res) {
                                    if (res.isSuccessful()) {
                                        Toast.makeText(requireContext(), "Created: " + name, Toast.LENGTH_SHORT).show();
                                        loadRepos();
                                    }
                                }
                                @Override public void onFailure(Call<GitHubModels.Repo> call, Throwable t) {}
                            });
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
