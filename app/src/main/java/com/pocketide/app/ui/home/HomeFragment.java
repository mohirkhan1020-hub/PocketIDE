package com.pocketide.app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.pocketide.app.R;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.FragmentHomeBinding;
import com.pocketide.app.ui.notify.NotificationsActivity;
import com.pocketide.app.ui.repo.RepoAdapter;
import com.pocketide.app.ui.repo.RepoDetailActivity;
import com.pocketide.app.ui.search.SearchActivity;
import com.pocketide.app.ui.settings.SettingsActivity;
import com.pocketide.app.ui.templates.TemplatesActivity;
import com.pocketide.app.util.TokenStore;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding b;
    private RepoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentHomeBinding.inflate(inflater, container, false);
        TokenStore store = new TokenStore(requireContext());
        String user = store.getUsername();

        b.tvHeaderUser.setText(user);
        b.tvGreeting.setText(getString(R.string.good_morning, user));
        b.tvBnGreeting.setText(getString(R.string.home_bn_subtitle, user));

        adapter = new RepoAdapter(repo -> {
            Intent i = new Intent(requireContext(), RepoDetailActivity.class);
            i.putExtra("owner", repo.owner != null ? repo.owner.login : user);
            i.putExtra("repo", repo.name);
            i.putExtra("branch", repo.defaultBranch != null ? repo.defaultBranch : "main");
            startActivity(i);
        });
        b.rvRecentRepos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvRecentRepos.setAdapter(adapter);

        b.btnSearch.setOnClickListener(v -> startActivity(new Intent(requireContext(), SearchActivity.class)));
        b.btnNotif.setOnClickListener(v -> startActivity(new Intent(requireContext(), NotificationsActivity.class)));
        b.qaTemplates.setOnClickListener(v -> startActivity(new Intent(requireContext(), TemplatesActivity.class)));
        b.qaSettings.setOnClickListener(v -> startActivity(new Intent(requireContext(), SettingsActivity.class)));
        b.qaNewRepo.setOnClickListener(v -> startActivity(new Intent(requireContext(), TemplatesActivity.class)));

        b.swipeRefresh.setOnRefreshListener(this::loadRecentRepos);
        loadRecentRepos();
        return b.getRoot();
    }

    private void loadRecentRepos() {
        b.swipeRefresh.setRefreshing(true);
        ApiClient.get(requireContext()).getMyRepos().enqueue(new Callback<List<GitHubModels.Repo>>() {
            @Override
            public void onResponse(Call<List<GitHubModels.Repo>> call, Response<List<GitHubModels.Repo>> res) {
                if (b == null) return;
                b.swipeRefresh.setRefreshing(false);
                if (res.isSuccessful() && res.body() != null) {
                    List<GitHubModels.Repo> top = res.body().size() > 4
                            ? res.body().subList(0, 4) : res.body();
                    adapter.submit(new ArrayList<>(top));
                }
            }
            @Override
            public void onFailure(Call<List<GitHubModels.Repo>> call, Throwable t) {
                if (b != null) b.swipeRefresh.setRefreshing(false);
            }
        });
    }
}
