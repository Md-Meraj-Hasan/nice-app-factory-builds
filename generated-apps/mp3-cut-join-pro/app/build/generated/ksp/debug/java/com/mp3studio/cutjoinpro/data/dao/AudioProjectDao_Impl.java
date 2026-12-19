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
import com.mp3studio.cutjoinpro.data.entity.AudioProject;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class AudioProjectDao_Impl implements AudioProjectDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AudioProject> __insertionAdapterOfAudioProject;

  private final EntityDeletionOrUpdateAdapter<AudioProject> __deletionAdapterOfAudioProject;

  public AudioProjectDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAudioProject = new EntityInsertionAdapter<AudioProject>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `audio_projects` (`id`,`title`,`contentUri`,`externalPath`,`operationType`,`outputFormat`,`durationMs`,`fileSizeBytes`,`bitrateKbps`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AudioProject entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getContentUri());
        statement.bindString(4, entity.getExternalPath());
        statement.bindString(5, entity.getOperationType());
        statement.bindString(6, entity.getOutputFormat());
        statement.bindLong(7, entity.getDurationMs());
        statement.bindLong(8, entity.getFileSizeBytes());
        if (entity.getBitrateKbps() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getBitrateKbps());
        }
        statement.bindLong(10, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfAudioProject = new EntityDeletionOrUpdateAdapter<AudioProject>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `audio_projects` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AudioProject entity) {
        statement.bindLong(1, entity.getId());
      }
    };
  }

  @Override
  public Object upsert(final AudioProject item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAudioProject.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final AudioProject item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfAudioProject.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<AudioProject>> observeAll() {
    final String _sql = "SELECT * FROM audio_projects";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"audio_projects"}, new Callable<List<AudioProject>>() {
      @Override
      @NonNull
      public List<AudioProject> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfContentUri = CursorUtil.getColumnIndexOrThrow(_cursor, "contentUri");
          final int _cursorIndexOfExternalPath = CursorUtil.getColumnIndexOrThrow(_cursor, "externalPath");
          final int _cursorIndexOfOperationType = CursorUtil.getColumnIndexOrThrow(_cursor, "operationType");
          final int _cursorIndexOfOutputFormat = CursorUtil.getColumnIndexOrThrow(_cursor, "outputFormat");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfFileSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "fileSizeBytes");
          final int _cursorIndexOfBitrateKbps = CursorUtil.getColumnIndexOrThrow(_cursor, "bitrateKbps");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<AudioProject> _result = new ArrayList<AudioProject>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AudioProject _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpContentUri;
            _tmpContentUri = _cursor.getString(_cursorIndexOfContentUri);
            final String _tmpExternalPath;
            _tmpExternalPath = _cursor.getString(_cursorIndexOfExternalPath);
            final String _tmpOperationType;
            _tmpOperationType = _cursor.getString(_cursorIndexOfOperationType);
            final String _tmpOutputFormat;
            _tmpOutputFormat = _cursor.getString(_cursorIndexOfOutputFormat);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final long _tmpFileSizeBytes;
            _tmpFileSizeBytes = _cursor.getLong(_cursorIndexOfFileSizeBytes);
            final Integer _tmpBitrateKbps;
            if (_cursor.isNull(_cursorIndexOfBitrateKbps)) {
              _tmpBitrateKbps = null;
            } else {
              _tmpBitrateKbps = _cursor.getInt(_cursorIndexOfBitrateKbps);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new AudioProject(_tmpId,_tmpTitle,_tmpContentUri,_tmpExternalPath,_tmpOperationType,_tmpOutputFormat,_tmpDurationMs,_tmpFileSizeBytes,_tmpBitrateKbps,_tmpCreatedAt);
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
