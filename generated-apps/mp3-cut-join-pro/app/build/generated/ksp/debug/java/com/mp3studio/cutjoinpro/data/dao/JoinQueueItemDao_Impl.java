package com.mp3studio.cutjoinpro.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.mp3studio.cutjoinpro.data.entity.JoinQueueItem;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class JoinQueueItemDao_Impl implements JoinQueueItemDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<JoinQueueItem> __insertionAdapterOfJoinQueueItem;

  private final EntityDeletionOrUpdateAdapter<JoinQueueItem> __deletionAdapterOfJoinQueueItem;

  public JoinQueueItemDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfJoinQueueItem = new EntityInsertionAdapter<JoinQueueItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `join_queue_items` (`id`,`projectId`,`sourceUri`,`displayName`,`durationMs`,`fileSizeBytes`,`sampleRateHz`,`channelCount`,`sortOrder`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final JoinQueueItem entity) {
        statement.bindString(1, entity.getId());
        if (entity.getProjectId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getProjectId());
        }
        statement.bindString(3, entity.getSourceUri());
        statement.bindString(4, entity.getDisplayName());
        statement.bindLong(5, entity.getDurationMs());
        statement.bindLong(6, entity.getFileSizeBytes());
        if (entity.getSampleRateHz() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getSampleRateHz());
        }
        if (entity.getChannelCount() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getChannelCount());
        }
        statement.bindLong(9, entity.getSortOrder());
      }
    };
    this.__deletionAdapterOfJoinQueueItem = new EntityDeletionOrUpdateAdapter<JoinQueueItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `join_queue_items` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final JoinQueueItem entity) {
        statement.bindString(1, entity.getId());
      }
    };
  }

  @Override
  public Object upsert(final JoinQueueItem item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfJoinQueueItem.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final JoinQueueItem item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfJoinQueueItem.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<JoinQueueItem>> observeAll() {
    final String _sql = "SELECT * FROM join_queue_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"join_queue_items"}, new Callable<List<JoinQueueItem>>() {
      @Override
      @NonNull
      public List<JoinQueueItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
