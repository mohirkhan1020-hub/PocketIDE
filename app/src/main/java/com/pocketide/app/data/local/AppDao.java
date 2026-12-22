package com.pocketide.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.pocketide.app.data.local.Entities.*;
import java.util.List;

@Dao
public interface AppDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void saveDraft(DraftEntity draft);

    @Query("SELECT * FROM drafts WHERE `key` = :key LIMIT 1")
    DraftEntity getDraft(String key);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void addSearch(SearchHistoryEntity item);

    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 10")
    LiveData<List<SearchHistoryEntity>> getRecentSearches();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertNotification(NotificationEntity n);

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    LiveData<List<NotificationEntity>> getNotifications();

    @Query("UPDATE notifications SET unread = 0")
    void markAllRead();
}
