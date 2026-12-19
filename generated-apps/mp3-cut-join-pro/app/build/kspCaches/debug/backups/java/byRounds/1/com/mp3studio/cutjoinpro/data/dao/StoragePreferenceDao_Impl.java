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
import com.mp3studio.cutjoinpro.data.entity.StoragePreference;
import java.lang.Class;
import java.lang.Exception;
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
public final class StoragePreferenceDao_Impl implements StoragePreferenceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<StoragePreference> __insertionAdapterOfStoragePreference;

  private final EntityDeletionOrUpdateAdapter<StoragePreference> __deletionAdapterOfStoragePreference;

  public StoragePreferenceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfStoragePreference = new EntityInsertionAdapter<StoragePreference>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `storage_preferences` (`id`,`outputRelativePath`,`mediaStoreCollection`,`bufferSizeBytes`,`persistSafPermissions`,`autoRenameDuplicates`,`autoCleanTempCache`,`lastScanTimestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StoragePreference entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getOutputRelativePath());
        statement.bindString(3, entity.getMediaStoreCollection());
        statement.bindLong(4, entity.getBufferSizeBytes());
        final int _tmp = entity.getPersistSafPermissions() ? 1 : 0;
        statement.bindLong(5, _tmp);
        final int _tmp_1 = entity.getAutoRenameDuplicates() ? 1 : 0;
        statement.bindLong(6, _tmp_1);
        final int _tmp_2 = entity.getAutoCleanTempCache() ? 1 : 0;
        statement.bindLong(7, _tmp_2);
        statement.bindLong(8, entity.getLastScanTimestamp());
      }
    };
    this.__deletionAdapterOfStoragePreference = new EntityDeletionOrUpdateAdapter<StoragePreference>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `storage_preferences` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StoragePreference entity) {
        statement.bindLong(1, entity.getId());
      }
    };
  }

  @Override
  public Object upsert(final StoragePreference item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfStoragePreference.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final StoragePreference item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfStoragePreference.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<StoragePreference>> observeAll() {
    final String _sql = "SELECT * FROM storage_preferences";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"storage_preferences"}, new Callable<List<StoragePreference>>() {
      @Override
      @NonNull
      public List<StoragePreference> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfOutputRelativePath = CursorUtil.getColumnIndexOrThrow(_cursor, "outputRelativePath");
          final int _cursorIndexOfMediaStoreCollection = CursorUtil.getColumnIndexOrThrow(_cursor, "mediaStoreCollection");
          final int _cursorIndexOfBufferSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "bufferSizeBytes");
          final int _cursorIndexOfPersistSafPermissions = CursorUtil.getColumnIndexOrThrow(_cursor, "persistSafPermissions");
          final int _cursorIndexOfAutoRenameDuplicates = CursorUtil.getColumnIndexOrThrow(_cursor, "autoRenameDuplicates");
          final int _cursorIndexOfAutoCleanTempCache = CursorUtil.getColumnIndexOrThrow(_cursor, "autoCleanTempCache");
          final int _cursorIndexOfLastScanTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "lastScanTimestamp");
          final List<StoragePreference> _result = new ArrayList<StoragePreference>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final StoragePreference _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpOutputRelativePath;
            _tmpOutputRelativePath = _cursor.getString(_cursorIndexOfOutputRelativePath);
            final String _tmpMediaStoreCollection;
            _tmpMediaStoreCollection = _cursor.getString(_cursorIndexOfMediaStoreCollection);
            final int _tmpBufferSizeBytes;
            _tmpBufferSizeBytes = _cursor.getInt(_cursorIndexOfBufferSizeBytes);
            final boolean _tmpPersistSafPermissions;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfPersistSafPermissions);
            _tmpPersistSafPermissions = _tmp != 0;
            final boolean _tmpAutoRenameDuplicates;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfAutoRenameDuplicates);
            _tmpAutoRenameDuplicates = _tmp_1 != 0;
            final boolean _tmpAutoCleanTempCache;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfAutoCleanTempCache);
            _tmpAutoCleanTempCache = _tmp_2 != 0;
            final long _tmpLastScanTimestamp;
            _tmpLastScanTimestamp = _cursor.getLong(_cursorIndexOfLastScanTimestamp);
            _item = new StoragePreference(_tmpId,_tmpOutputRelativePath,_tmpMediaStoreCollection,_tmpBufferSizeBytes,_tmpPersistSafPermissions,_tmpAutoRenameDuplicates,_tmpAutoCleanTempCache,_tmpLastScanTimestamp);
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
