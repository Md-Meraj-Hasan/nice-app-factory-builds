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
import com.mp3studio.cutjoinpro.data.entity.ExportHistory;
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
public final class ExportHistoryDao_Impl implements ExportHistoryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ExportHistory> __insertionAdapterOfExportHistory;

  private final EntityDeletionOrUpdateAdapter<ExportHistory> __deletionAdapterOfExportHistory;

  public ExportHistoryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfExportHistory = new EntityInsertionAdapter<ExportHistory>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `export_history` (`id`,`outputFileName`,`externalUri`,`mode`,`outputFormat`,`mediaStoreCollection`,`status`,`errorCode`,`errorMessage`,`diagnosticLog`,`sourceInfo`,`retryCount`,`durationMs`,`completedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExportHistory entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getOutputFileName());
        if (entity.getExternalUri() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getExternalUri());
        }
        statement.bindString(4, entity.getMode());
        if (entity.getOutputFormat() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getOutputFormat());
        }
        if (entity.getMediaStoreCollection() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getMediaStoreCollection());
        }
        statement.bindString(7, entity.getStatus());
        if (entity.getErrorCode() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getErrorCode());
        }
        if (entity.getErrorMessage() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getErrorMessage());
        }
        if (entity.getDiagnosticLog() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getDiagnosticLog());
        }
        if (entity.getSourceInfo() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getSourceInfo());
        }
        statement.bindLong(12, entity.getRetryCount());
        if (entity.getDurationMs() == null) {
          statement.bindNull(13);
        } else {
          statement.bindLong(13, entity.getDurationMs());
        }
        statement.bindLong(14, entity.getCompletedAt());
      }
    };
    this.__deletionAdapterOfExportHistory = new EntityDeletionOrUpdateAdapter<ExportHistory>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `export_history` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExportHistory entity) {
        statement.bindString(1, entity.getId());
      }
    };
  }

  @Override
  public Object upsert(final ExportHistory item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfExportHistory.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final ExportHistory item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfExportHistory.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ExportHistory>> observeAll() {
    final String _sql = "SELECT * FROM export_history";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"export_history"}, new Callable<List<ExportHistory>>() {
      @Override
      @NonNull
      public List<ExportHistory> call() throws Exception {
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
