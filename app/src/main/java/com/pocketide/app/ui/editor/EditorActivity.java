package com.pocketide.app.ui.editor;

import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketide.app.R;
import com.pocketide.app.data.api.ApiClient;
import com.pocketide.app.data.local.AppDatabase;
import com.pocketide.app.data.local.Entities;
import com.pocketide.app.data.model.GitHubModels;
import com.pocketide.app.databinding.ActivityEditorBinding;
import com.pocketide.app.util.ThemeManager;
import java.nio.charset.StandardCharsets;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditorActivity extends AppCompatActivity {
    private ActivityEditorBinding b;
    private String owner, repo, branch, path, sha;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityEditorBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        owner = getIntent().getStringExtra("owner");
        repo = getIntent().getStringExtra("repo");
        branch = getIntent().getStringExtra("branch");
        path = getIntent().getStringExtra("path");
        sha = getIntent().getStringExtra("sha");

        String name = path != null && path.contains("/") ? path.substring(path.lastIndexOf("/") + 1) : path;
        b.tvFileName.setText(name);
        b.tvBreadcrumb.setText(path);
        b.btnBack.setOnClickListener(v -> finish());

        b.codeEditor.setTextSize(ThemeManager.getEditorFontSize(this));
        b.codeEditor.setWordwrap(ThemeManager.isWordWrap(this));

        setupShortcutBar();
        loadFileContent();

        b.btnSave.setOnClickListener(v -> showCommitDialog());
    }

    private void setupShortcutBar() {
        String[] keys = {"Tab", "{", "}", "(", ")", ";", "\"", "'", "<", ">", "Undo", "Redo"};
        for (String k : keys) {
            Button btn = new Button(this);
            btn.setText(k);
            btn.setAllCaps(false);
            btn.setTextSize(12);
            btn.setTextColor(getColor(R.color.text_primary));
            btn.setBackgroundResource(R.drawable.bg_input);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, 96);
            lp.setMarginEnd(10);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                if ("Undo".equals(k)) b.codeEditor.undo();
                else if ("Redo".equals(k)) b.codeEditor.redo();
                else if ("Tab".equals(k)) b.codeEditor.insertText("    ", 4);
                else b.codeEditor.insertText(k, k.length());
                b.tvUnsavedDot.setVisibility(View.VISIBLE);
            });
            b.llShortcuts.addView(btn);
        }
    }

    private void loadFileContent() {
        String draftKey = owner + "/" + repo + "/" + path;
        Entities.DraftEntity draft = AppDatabase.get(this).dao().getDraft(draftKey);
        if (draft != null && draft.content != null) {
            b.codeEditor.setText(draft.content);
        }
        if (sha == null || sha.isEmpty()) return;

        ApiClient.get(this).getFileContent(owner, repo, path, branch)
                .enqueue(new Callback<GitHubModels.RepoContent>() {
                    @Override
                    public void onResponse(Call<GitHubModels.RepoContent> call, Response<GitHubModels.RepoContent> res) {
                        if (res.isSuccessful() && res.body() != null && res.body().content != null) {
                            sha = res.body().sha;
                            byte[] decoded = Base64.decode(res.body().content.replace("\n", ""), Base64.DEFAULT);
                            b.codeEditor.setText(new String(decoded, StandardCharsets.UTF_8));
                        }
                    }
                    @Override public void onFailure(Call<GitHubModels.RepoContent> call, Throwable t) {}
                });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (owner != null && repo != null && path != null) {
            AppDatabase.get(this).dao().saveDraft(new Entities.DraftEntity(
                    owner + "/" + repo + "/" + path,
                    b.codeEditor.getText().toString(),
                    System.currentTimeMillis()));
        }
    }

    private void showCommitDialog() {
        EditText et = new EditText(this);
        et.setText("Update " + b.tvFileName.getText());
        et.setPadding(48, 32, 48, 32);
        new AlertDialog.Builder(this)
                .setTitle("Commit & Push to " + branch)
                .setView(et)
                .setPositiveButton("Push", (d, w) -> pushChanges(et.getText().toString().trim()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void pushChanges(String message) {
        String code = b.codeEditor.getText().toString();
        String b64 = Base64.encodeToString(code.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        GitHubModels.FileUpdateRequest req = new GitHubModels.FileUpdateRequest(
                message.isEmpty() ? "Update file via PocketIDE" : message, b64,
                (sha == null || sha.isEmpty()) ? null : sha, branch);

        ApiClient.get(this).updateFile(owner, repo, path, req).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> res) {
                if (res.isSuccessful()) {
                    b.tvUnsavedDot.setVisibility(View.GONE);
                    Toast.makeText(EditorActivity.this, "Pushed to " + branch, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(EditorActivity.this, "Push failed: " + res.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(EditorActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
