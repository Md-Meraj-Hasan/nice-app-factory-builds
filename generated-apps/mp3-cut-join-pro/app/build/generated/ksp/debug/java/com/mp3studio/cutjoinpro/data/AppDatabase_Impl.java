package com.mp3studio.cutjoinpro.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.mp3studio.cutjoinpro.data.dao.AudioProjectDao;
import com.mp3studio.cutjoinpro.data.dao.AudioProjectDao_Impl;
import com.mp3studio.cutjoinpro.data.dao.ExportHistoryDao;
import com.mp3studio.cutjoinpro.data.dao.ExportHistoryDao_Impl;
import com.mp3studio.cutjoinpro.data.dao.JoinQueueItemDao;
import com.mp3studio.cutjoinpro.data.dao.JoinQueueItemDao_Impl;
import com.mp3studio.cutjoinpro.data.dao.LocalAudioSourceDao;
import com.mp3studio.cutjoinpro.data.dao.LocalAudioSourceDao_Impl;
import com.mp3studio.cutjoinpro.data.dao.StoragePreferenceDao;
import com.mp3studio.cutjoinpro.data.dao.StoragePreferenceDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile AudioProjectDao _audioProjectDao;

  private volatile JoinQueueItemDao _joinQueueItemDao;

  private volatile ExportHistoryDao _exportHistoryDao;

  private volatile LocalAudioSourceDao _localAudioSourceDao;

  private volatile StoragePreferenceDao _storagePreferenceDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `audio_projects` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `contentUri` TEXT NOT NULL, `externalPath` TEXT NOT NULL, `operationType` TEXT NOT NULL, `outputFormat` TEXT NOT NULL, `durationMs` INTEGER NOT NULL, `fileSizeBytes` INTEGER NOT NULL, `bitrateKbps` INTEGER, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `join_queue_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `projectId` TEXT, `sourceUri` TEXT NOT NULL, `displayName` TEXT NOT NULL, `durationMs` INTEGER NOT NULL, `fileSizeBytes` INTEGER NOT NULL, `sampleRateHz` INTEGER, `channelCount` INTEGER, `sortOrder` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `export_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `outputFileName` TEXT NOT NULL, `externalUri` TEXT, `mode` TEXT NOT NULL, `outputFormat` TEXT, `mediaStoreCollection` TEXT, `status` TEXT NOT NULL, `errorCode` TEXT, `errorMessage` TEXT, `diagnosticLog` TEXT, `sourceInfo` TEXT, `retryCount` INTEGER NOT NULL, `durationMs` INTEGER, `completedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `local_audio_sources` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `uriString` TEXT NOT NULL, `displayName` TEXT NOT NULL, `folderName` TEXT NOT NULL, `durationMs` INTEGER NOT NULL, `fileSizeBytes` INTEGER NOT NULL, `bitrateKbps` INTEGER, `sampleRateHz` INTEGER, `mimeType` TEXT NOT NULL, `dateModified` INTEGER NOT NULL, `hasPersistableRead` INTEGER NOT NULL, `sourceType` TEXT, `isAccessible` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `storage_preferences` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `outputRelativePath` TEXT NOT NULL, `mediaStoreCollection` TEXT NOT NULL, `bufferSizeBytes` INTEGER NOT NULL, `persistSafPermissions` INTEGER NOT NULL, `autoRenameDuplicates` INTEGER NOT NULL, `autoCleanTempCache` INTEGER NOT NULL, `lastScanTimestamp` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '95c2dd0de29e62be216640f01bf0c69d')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `audio_projects`");
        db.execSQL("DROP TABLE IF EXISTS `join_queue_items`");
        db.execSQL("DROP TABLE IF EXISTS `export_history`");
        db.execSQL("DROP TABLE IF EXISTS `local_audio_sources`");
        db.execSQL("DROP TABLE IF EXISTS `storage_preferences`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsAudioProjects = new HashMap<String, TableInfo.Column>(10);
        _columnsAudioProjects.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAudioProjects.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAudioProjects.put("contentUri", new TableInfo.Column("contentUri", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAudioProjects.put("externalPath", new TableInfo.Column("externalPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAudioProjects.put("operationType", new TableInfo.Column("operationType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAudioProjects.put("outputFormat", new TableInfo.Column("outputFormat", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAudioProjects.put("durationMs", new TableInfo.Column("durationMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAudioProjects.put("fileSizeBytes", new TableInfo.Column("fileSizeBytes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAudioProjects.put("bitrateKbps", new TableInfo.Column("bitrateKbps", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAudioProjects.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAudioProjects = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAudioProjects = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAudioProjects = new TableInfo("audio_projects", _columnsAudioProjects, _foreignKeysAudioProjects, _indicesAudioProjects);
        final TableInfo _existingAudioProjects = TableInfo.read(db, "audio_projects");
        if (!_infoAudioProjects.equals(_existingAudioProjects)) {
          return new RoomOpenHelper.ValidationResult(false, "audio_projects(com.mp3studio.cutjoinpro.data.entity.AudioProject).\n"
                  + " Expected:\n" + _infoAudioProjects + "\n"
                  + " Found:\n" + _existingAudioProjects);
        }
        final HashMap<String, TableInfo.Column> _columnsJoinQueueItems = new HashMap<String, TableInfo.Column>(9);
        _columnsJoinQueueItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJoinQueueItems.put("projectId", new TableInfo.Column("projectId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJoinQueueItems.put("sourceUri", new TableInfo.Column("sourceUri", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJoinQueueItems.put("displayName", new TableInfo.Column("displayName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJoinQueueItems.put("durationMs", new TableInfo.Column("durationMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJoinQueueItems.put("fileSizeBytes", new TableInfo.Column("fileSizeBytes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJoinQueueItems.put("sampleRateHz", new TableInfo.Column("sampleRateHz", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJoinQueueItems.put("channelCount", new TableInfo.Column("channelCount", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJoinQueueItems.put("sortOrder", new TableInfo.Column("sortOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysJoinQueueItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesJoinQueueItems = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoJoinQueueItems = new TableInfo("join_queue_items", _columnsJoinQueueItems, _foreignKeysJoinQueueItems, _indicesJoinQueueItems);
        final TableInfo _existingJoinQueueItems = TableInfo.read(db, "join_queue_items");
        if (!_infoJoinQueueItems.equals(_existingJoinQueueItems)) {
          return new RoomOpenHelper.ValidationResult(false, "join_queue_items(com.mp3studio.cutjoinpro.data.entity.JoinQueueItem).\n"
                  + " Expected:\n" + _infoJoinQueueItems + "\n"
                  + " Found:\n" + _existingJoinQueueItems);
        }
        final HashMap<String, TableInfo.Column> _columnsExportHistory = new HashMap<String, TableInfo.Column>(14);
        _columnsExportHistory.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("outputFileName", new TableInfo.Column("outputFileName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("externalUri", new TableInfo.Column("externalUri", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("mode", new TableInfo.Column("mode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("outputFormat", new TableInfo.Column("outputFormat", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("mediaStoreCollection", new TableInfo.Column("mediaStoreCollection", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("errorCode", new TableInfo.Column("errorCode", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("errorMessage", new TableInfo.Column("errorMessage", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("diagnosticLog", new TableInfo.Column("diagnosticLog", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("sourceInfo", new TableInfo.Column("sourceInfo", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("retryCount", new TableInfo.Column("retryCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("durationMs", new TableInfo.Column("durationMs", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportHistory.put("completedAt", new TableInfo.Column("completedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysExportHistory = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesExportHistory = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoExportHistory = new TableInfo("export_history", _columnsExportHistory, _foreignKeysExportHistory, _indicesExportHistory);
        final TableInfo _existingExportHistory = TableInfo.read(db, "export_history");
        if (!_infoExportHistory.equals(_existingExportHistory)) {
          return new RoomOpenHelper.ValidationResult(false, "export_history(com.mp3studio.cutjoinpro.data.entity.ExportHistory).\n"
                  + " Expected:\n" + _infoExportHistory + "\n"
                  + " Found:\n" + _existingExportHistory);
        }
        final HashMap<String, TableInfo.Column> _columnsLocalAudioSources = new HashMap<String, TableInfo.Column>(13);
        _columnsLocalAudioSources.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("uriString", new TableInfo.Column("uriString", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("displayName", new TableInfo.Column("displayName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("folderName", new TableInfo.Column("folderName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("durationMs", new TableInfo.Column("durationMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("fileSizeBytes", new TableInfo.Column("fileSizeBytes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("bitrateKbps", new TableInfo.Column("bitrateKbps", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("sampleRateHz", new TableInfo.Column("sampleRateHz", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("mimeType", new TableInfo.Column("mimeType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("dateModified", new TableInfo.Column("dateModified", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("hasPersistableRead", new TableInfo.Column("hasPersistableRead", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("sourceType", new TableInfo.Column("sourceType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocalAudioSources.put("isAccessible", new TableInfo.Column("isAccessible", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLocalAudioSources = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesLocalAudioSources = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoLocalAudioSources = new TableInfo("local_audio_sources", _columnsLocalAudioSources, _foreignKeysLocalAudioSources, _indicesLocalAudioSources);
        final TableInfo _existingLocalAudioSources = TableInfo.read(db, "local_audio_sources");
        if (!_infoLocalAudioSources.equals(_existingLocalAudioSources)) {
          return new RoomOpenHelper.ValidationResult(false, "local_audio_sources(com.mp3studio.cutjoinpro.data.entity.LocalAudioSource).\n"
                  + " Expected:\n" + _infoLocalAudioSources + "\n"
                  + " Found:\n" + _existingLocalAudioSources);
        }
        final HashMap<String, TableInfo.Column> _columnsStoragePreferences = new HashMap<String, TableInfo.Column>(8);
        _columnsStoragePreferences.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStoragePreferences.put("outputRelativePath", new TableInfo.Column("outputRelativePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStoragePreferences.put("mediaStoreCollection", new TableInfo.Column("mediaStoreCollection", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStoragePreferences.put("bufferSizeBytes", new TableInfo.Column("bufferSizeBytes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStoragePreferences.put("persistSafPermissions", new TableInfo.Column("persistSafPermissions", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStoragePreferences.put("autoRenameDuplicates", new TableInfo.Column("autoRenameDuplicates", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStoragePreferences.put("autoCleanTempCache", new TableInfo.Column("autoCleanTempCache", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStoragePreferences.put("lastScanTimestamp", new TableInfo.Column("lastScanTimestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStoragePreferences = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesStoragePreferences = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoStoragePreferences = new TableInfo("storage_preferences", _columnsStoragePreferences, _foreignKeysStoragePreferences, _indicesStoragePreferences);
        final TableInfo _existingStoragePreferences = TableInfo.read(db, "storage_preferences");
        if (!_infoStoragePreferences.equals(_existingStoragePreferences)) {
          return new RoomOpenHelper.ValidationResult(false, "storage_preferences(com.mp3studio.cutjoinpro.data.entity.StoragePreference).\n"
                  + " Expected:\n" + _infoStoragePreferences + "\n"
                  + " Found:\n" + _existingStoragePreferences);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "95c2dd0de29e62be216640f01bf0c69d", "86d853e98d0a7caf0216e7c02f605ddd");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "audio_projects","join_queue_items","export_history","local_audio_sources","storage_preferences");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `audio_projects`");
      _db.execSQL("DELETE FROM `join_queue_items`");
      _db.execSQL("DELETE FROM `export_history`");
      _db.execSQL("DELETE FROM `local_audio_sources`");
      _db.execSQL("DELETE FROM `storage_preferences`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(AudioProjectDao.class, AudioProjectDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(JoinQueueItemDao.class, JoinQueueItemDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ExportHistoryDao.class, ExportHistoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(LocalAudioSourceDao.class, LocalAudioSourceDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(StoragePreferenceDao.class, StoragePreferenceDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public AudioProjectDao audioProjectDao() {
    if (_audioProjectDao != null) {
      return _audioProjectDao;
    } else {
      synchronized(this) {
        if(_audioProjectDao == null) {
          _audioProjectDao = new AudioProjectDao_Impl(this);
        }
        return _audioProjectDao;
      }
    }
  }

  @Override
  public JoinQueueItemDao joinQueueItemDao() {
    if (_joinQueueItemDao != null) {
      return _joinQueueItemDao;
    } else {
      synchronized(this) {
        if(_joinQueueItemDao == null) {
          _joinQueueItemDao = new JoinQueueItemDao_Impl(this);
        }
        return _joinQueueItemDao;
      }
    }
  }

  @Override
  public ExportHistoryDao exportHistoryDao() {
    if (_exportHistoryDao != null) {
      return _exportHistoryDao;
    } else {
      synchronized(this) {
        if(_exportHistoryDao == null) {
          _exportHistoryDao = new ExportHistoryDao_Impl(this);
        }
        return _exportHistoryDao;
      }
    }
  }

  @Override
  public LocalAudioSourceDao localAudioSourceDao() {
    if (_localAudioSourceDao != null) {
      return _localAudioSourceDao;
    } else {
      synchronized(this) {
        if(_localAudioSourceDao == null) {
          _localAudioSourceDao = new LocalAudioSourceDao_Impl(this);
        }
        return _localAudioSourceDao;
      }
    }
  }

  @Override
  public StoragePreferenceDao storagePreferenceDao() {
    if (_storagePreferenceDao != null) {
      return _storagePreferenceDao;
    } else {
      synchronized(this) {
        if(_storagePreferenceDao == null) {
          _storagePreferenceDao = new StoragePreferenceDao_Impl(this);
        }
        return _storagePreferenceDao;
      }
    }
  }
}
