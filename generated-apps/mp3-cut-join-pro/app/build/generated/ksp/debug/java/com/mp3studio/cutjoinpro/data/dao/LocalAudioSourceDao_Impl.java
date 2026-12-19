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
import com.mp3studio.cutjoinpro.data.entity.LocalAudioSource;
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
public final class LocalAudioSourceDao_Impl implements LocalAudioSourceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<LocalAudioSource> __insertionAdapterOfLocalAudioSource;

  private final EntityDeletionOrUpdateAdapter<LocalAudioSource> __deletionAdapterOfLocalAudioSource;

  public LocalAudioSourceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfLocalAudioSource = new EntityInsertionAdapter<LocalAudioSource>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `local_audio_sources` (`id`,`uriString`,`displayName`,`folderName`,`durationMs`,`fileSizeBytes`,`bitrateKbps`,`sampleRateHz`,`mimeType`,`dateModified`,`hasPersistableRead`,`sourceType`,`isAccessible`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LocalAudioSource entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getUriString());
        statement.bindString(3, entity.getDisplayName());
        statement.bindString(4, entity.getFolderName());
        statement.bindLong(5, entity.getDurationMs());
        statement.bindLong(6, entity.getFileSizeBytes());
        if (entity.getBitrateKbps() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getBitrateKbps());
        }
        if (entity.getSampleRateHz() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getSampleRateHz());
        }
        statement.bindString(9, entity.getMimeType());
        statement.bindLong(10, entity.getDateModified());
        final int _tmp = entity.getHasPersistableRead() ? 1 : 0;
        statement.bindLong(11, _tmp);
        if (entity.getSourceType() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getSourceType());
        }
        final int _tmp_1 = entity.isAccessible() ? 1 : 0;
        statement.bindLong(13, _tmp_1);
      }
    };
    this.__deletionAdapterOfLocalAudioSource = new EntityDeletionOrUpdateAdapter<LocalAudioSource>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `local_audio_sources` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LocalAudioSource entity) {
        statement.bindLong(1, entity.getId());
      }
    };
  }

  @Override
  public Object upsert(final LocalAudioSource item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfLocalAudioSource.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final LocalAudioSource item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfLocalAudioSource.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<LocalAudioSource>> observeAll() {
    final String _sql = "SELECT * FROM local_audio_sources";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"local_audio_sources"}, new Callable<List<LocalAudioSource>>() {
      @Override
      @NonNull
      public List<LocalAudioSource> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUriString = CursorUtil.getColumnIndexOrThrow(_cursor, "uriString");
          final int _cursorIndexOfDisplayName = CursorUtil.getColumnIndexOrThrow(_cursor, "displayName");
          final int _cursorIndexOfFolderName = CursorUtil.getColumnIndexOrThrow(_cursor, "folderName");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfFileSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "fileSizeBytes");
          final int _cursorIndexOfBitrateKbps = CursorUtil.getColumnIndexOrThrow(_cursor, "bitrateKbps");
          final int _cursorIndexOfSampleRateHz = CursorUtil.getColumnIndexOrThrow(_cursor, "sampleRateHz");
          final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mimeType");
          final int _cursorIndexOfDateModified = CursorUtil.getColumnIndexOrThrow(_cursor, "dateModified");
          final int _cursorIndexOfHasPersistableRead = CursorUtil.getColumnIndexOrThrow(_cursor, "hasPersistableRead");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsAccessible = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccessible");
          final List<LocalAudioSource> _result = new ArrayList<LocalAudioSource>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LocalAudioSource _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpUriString;
            _tmpUriString = _cursor.getString(_cursorIndexOfUriString);
            final String _tmpDisplayName;
            _tmpDisplayName = _cursor.getString(_cursorIndexOfDisplayName);
            final String _tmpFolderName;
            _tmpFolderName = _cursor.getString(_cursorIndexOfFolderName);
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
            final Integer _tmpSampleRateHz;
            if (_cursor.isNull(_cursorIndexOfSampleRateHz)) {
              _tmpSampleRateHz = null;
            } else {
              _tmpSampleRateHz = _cursor.getInt(_cursorIndexOfSampleRateHz);
            }
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final long _tmpDateModified;
            _tmpDateModified = _cursor.getLong(_cursorIndexOfDateModified);
            final boolean _tmpHasPersistableRead;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfHasPersistableRead);
            _tmpHasPersistableRead = _tmp != 0;
            final String _tmpSourceType;
            if (_cursor.isNull(_cursorIndexOfSourceType)) {
              _tmpSourceType = null;
            } else {
              _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            }
            final boolean _tmpIsAccessible;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccessible);
            _tmpIsAccessible = _tmp_1 != 0;
            _item = new LocalAudioSource(_tmpId,_tmpUriString,_tmpDisplayName,_tmpFolderName,_tmpDurationMs,_tmpFileSizeBytes,_tmpBitrateKbps,_tmpSampleRateHz,_tmpMimeType,_tmpDateModified,_tmpHasPersistableRead,_tmpSourceType,_tmpIsAccessible);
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
