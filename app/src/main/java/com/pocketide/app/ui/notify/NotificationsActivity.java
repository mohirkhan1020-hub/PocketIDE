package com.pocketide.app.ui.notify;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.pocketide.app.data.local.AppDatabase;
import com.pocketide.app.data.local.Entities;
import com.pocketide.app.databinding.ActivityNotificationsBinding;
import com.pocketide.app.databinding.ItemNotificationBinding;
import java.util.*;

public class NotificationsActivity extends AppCompatActivity {
    private ActivityNotificationsBinding b;
    private final List<Entities.NotificationEntity> list = new ArrayList<>();
    private NotifAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityNotificationsBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.btnBack.setOnClickListener(v -> finish());
        b.btnMarkRead.setOnClickListener(v -> AppDatabase.get(this).dao().markAllRead());

        adapter = new NotifAdapter();
        b.rvNotifs.setLayoutManager(new LinearLayoutManager(this));
        b.rvNotifs.setAdapter(adapter);

        AppDatabase.get(this).dao().getNotifications().observe(this, items -> {
            list.clear();
            if (items != null) list.addAll(items);
            adapter.notifyDataSetChanged();
        });
    }

    class NotifAdapter extends RecyclerView.Adapter<NotifAdapter.VH> {
        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(ItemNotificationBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
        }
        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            Entities.NotificationEntity n = list.get(pos);
            h.vb.tvNotifTitle.setText((n.unread ? "● " : "") + n.title);
            h.vb.tvNotifSub.setText(n.subtitle);
        }
        @Override public int getItemCount() { return list.size(); }
        class VH extends RecyclerView.ViewHolder {
            final ItemNotificationBinding vb;
            VH(ItemNotificationBinding vb) { super(vb.getRoot()); this.vb = vb; }
        }
    }
}
