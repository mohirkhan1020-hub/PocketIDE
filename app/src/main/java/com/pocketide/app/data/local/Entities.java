package com.pocketide.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

public class Entities {
    @Entity(tableName = "drafts")
    public static class DraftEntity {
        @PrimaryKey @NonNull public String key; // owner/repo/path
        public String content;
        public long updatedAt;
        public DraftEntity(@NonNull String key, String content, long updatedAt) {
            this.key = key; this.content = content; this.updatedAt = updatedAt;
        }
    }

    @Entity(tableName = "search_history")
    public static class SearchHistoryEntity {
        @PrimaryKey @NonNull public String query;
        public long timestamp;
        public SearchHistoryEntity(@NonNull String query, long timestamp) {
            this.query = query; this.timestamp = timestamp;
        }
    }

    @Entity(tableName = "notifications")
    public static class NotificationEntity {
        @PrimaryKey(autoGenerate = true) public long id;
        public String title;
        public String subtitle;
        public String type; // success, pr, issue, fail
        public boolean unread;
        public long timestamp;
        public NotificationEntity(String title, String subtitle, String type, boolean unread, long timestamp) {
            this.title = title; this.subtitle = subtitle; this.type = type; this.unread = unread; this.timestamp = timestamp;
        }
    }
}
