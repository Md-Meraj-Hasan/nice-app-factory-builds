package com.mp3studio.cutjoinpro.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.mp3studio.cutjoinpro.data.entity.ExportHistory;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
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
        statement.bindLong(1, entity.getId());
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
        statement.bindLong(1, entity.getId());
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
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfOutputFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "outputFileName");
          final int _cursorIndexOfExternalUri = CursorUtil.getColumnIndexOrThrow(_cursor, "externalUri");
          final int _cursorIndexOfMode = CursorUtil.getColumnIndexOrThrow(_cursor, "mode");
          final int _cursorIndexOfOutputFormat = CursorUtil.getColumnIndexOrThrow(_cursor, "outputFormat");
          final int _cursorIndexOfMediaStoreCollection = CursorUtil.getColumnIndexOrThrow(_cursor, "mediaStoreCollection");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfErrorCode = CursorUtil.getColumnIndexOrThrow(_cursor, "errorCode");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final int _cursorIndexOfDiagnosticLog = CursorUtil.getColumnIndexOrThrow(_cursor, "diagnosticLog");
          final int _cursorIndexOfSourceInfo = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceInfo");
          final int _cursorIndexOfRetryCount = CursorUtil.getColumnIndexOrThrow(_cursor, "retryCount");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<ExportHistory> _result = new ArrayList<ExportHistory>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ExportHistory _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpOutputFileName;
            _tmpOutputFileName = _cursor.getString(_cursorIndexOfOutputFileName);
            final String _tmpExternalUri;
            if (_cursor.isNull(_cursorIndexOfExternalUri)) {
              _tmpExternalUri = null;
            } else {
              _tmpExternalUri = _cursor.getString(_cursorIndexOfExternalUri);
            }
            final String _tmpMode;
            _tmpMode = _cursor.getString(_cursorIndexOfMode);
            final String _tmpOutputFormat;
            if (_cursor.isNull(_cursorIndexOfOutputFormat)) {
              _tmpOutputFormat = null;
            } else {
              _tmpOutputFormat = _cursor.getString(_cursorIndexOfOutputFormat);
            }
            final String _tmpMediaStoreCollection;
            if (_cursor.isNull(_cursorIndexOfMediaStoreCollection)) {
              _tmpMediaStoreCollection = null;
            } else {
              _tmpMediaStoreCollection = _cursor.getString(_cursorIndexOfMediaStoreCollection);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpErrorCode;
            if (_cursor.isNull(_cursorIndexOfErrorCode)) {
              _tmpErrorCode = null;
            } else {
              _tmpErrorCode = _cursor.getString(_cursorIndexOfErrorCode);
            }
            final String _tmpErrorMessage;
            if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
              _tmpErrorMessage = null;
            } else {
              _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            }
            final String _tmpDiagnosticLog;
            if (_cursor.isNull(_cursorIndexOfDiagnosticLog)) {
              _tmpDiagnosticLog = null;
            } else {
              _tmpDiagnosticLog = _cursor.getString(_cursorIndexOfDiagnosticLog);
            }
            final String _tmpSourceInfo;
            if (_cursor.isNull(_cursorIndexOfSourceInfo)) {
              _tmpSourceInfo = null;
            } else {
              _tmpSourceInfo = _cursor.getString(_cursorIndexOfSourceInfo);
            }
            final int _tmpRetryCount;
            _tmpRetryCount = _cursor.getInt(_cursorIndexOfRetryCount);
            final Long _tmpDurationMs;
            if (_cursor.isNull(_cursorIndexOfDurationMs)) {
              _tmpDurationMs = null;
            } else {
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            }
            final long _tmpCompletedAt;
            _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            _item = new ExportHistory(_tmpId,_tmpOutputFileName,_tmpExternalUri,_tmpMode,_tmpOutputFormat,_tmpMediaStoreCollection,_tmpStatus,_tmpErrorCode,_tmpErrorMessage,_tmpDiagnosticLog,_tmpSourceInfo,_tmpRetryCount,_tmpDurationMs,_tmpCompletedAt);
            _result.add(_item);
          }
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
