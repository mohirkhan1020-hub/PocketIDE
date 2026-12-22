package com.pocketide.app.ui.actions;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketide.app.databinding.ActivityLogViewerBinding;
import com.pocketide.app.ui.artifacts.ArtifactsActivity;

public class LogViewerActivity extends AppCompatActivity {
    private ActivityLogViewerBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityLogViewerBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        String owner = getIntent().getStringExtra("owner");
        String repo = getIntent().getStringExtra("repo");
        long runId = getIntent().getLongExtra("run_id", 0);

        b.tvLogTitle.setText("Logs - Run #" + runId);
        b.btnBack.setOnClickListener(v -> finish());
        b.btnCopyLog.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("log", b.tvLogBody.getText()));
            Toast.makeText(this, "Log copied", Toast.LENGTH_SHORT).show();
        });
        b.btnDownloadApk.setOnClickListener(v -> {
            Intent i = new Intent(this, ArtifactsActivity.class);
            i.putExtra("owner", owner);
            i.putExtra("repo", repo);
            i.putExtra("run_id", runId);
            startActivity(i);
        });
    }
}
