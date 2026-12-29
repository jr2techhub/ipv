package com.ipv.pos.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class UsersDao_Impl implements UsersDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UserEntity> __insertionAdapterOfUserEntity;

  private final EntityInsertionAdapter<UserEntity> __insertionAdapterOfUserEntity_1;

  private final EntityDeletionOrUpdateAdapter<UserEntity> __updateAdapterOfUserEntity;

  public UsersDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserEntity = new EntityInsertionAdapter<UserEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `users` (`id`,`name`,`role`,`pin_hash`,`pin_salt`,`failed_attempts`,`locked_until`,`active`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getRole());
        statement.bindString(4, entity.getPin_hash());
        statement.bindString(5, entity.getPin_salt());
        statement.bindLong(6, entity.getFailed_attempts());
        if (entity.getLocked_until() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getLocked_until());
        }
        statement.bindLong(8, entity.getActive());
        statement.bindLong(9, entity.getCreated_at());
        statement.bindLong(10, entity.getUpdated_at());
        statement.bindLong(11, entity.getVersion());
        statement.bindLong(12, entity.getDeleted());
        statement.bindString(13, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfUserEntity_1 = new EntityInsertionAdapter<UserEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `users` (`id`,`name`,`role`,`pin_hash`,`pin_salt`,`failed_attempts`,`locked_until`,`active`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getRole());
        statement.bindString(4, entity.getPin_hash());
        statement.bindString(5, entity.getPin_salt());
        statement.bindLong(6, entity.getFailed_attempts());
        if (entity.getLocked_until() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getLocked_until());
        }
        statement.bindLong(8, entity.getActive());
        statement.bindLong(9, entity.getCreated_at());
        statement.bindLong(10, entity.getUpdated_at());
        statement.bindLong(11, entity.getVersion());
        statement.bindLong(12, entity.getDeleted());
        statement.bindString(13, entity.getSync_state());
      }
    };
    this.__updateAdapterOfUserEntity = new EntityDeletionOrUpdateAdapter<UserEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `users` SET `id` = ?,`name` = ?,`role` = ?,`pin_hash` = ?,`pin_salt` = ?,`failed_attempts` = ?,`locked_until` = ?,`active` = ?,`created_at` = ?,`updated_at` = ?,`version` = ?,`deleted` = ?,`sync_state` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getRole());
        statement.bindString(4, entity.getPin_hash());
        statement.bindString(5, entity.getPin_salt());
        statement.bindLong(6, entity.getFailed_attempts());
        if (entity.getLocked_until() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getLocked_until());
        }
        statement.bindLong(8, entity.getActive());
        statement.bindLong(9, entity.getCreated_at());
        statement.bindLong(10, entity.getUpdated_at());
        statement.bindLong(11, entity.getVersion());
        statement.bindLong(12, entity.getDeleted());
        statement.bindString(13, entity.getSync_state());
        statement.bindString(14, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final UserEntity e, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUserEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsert(final UserEntity e, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUserEntity_1.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final UserEntity e, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfUserEntity.handle(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object byId(final String id, final Continuation<? super UserEntity> $completion) {
    final String _sql = "SELECT * FROM users WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<UserEntity>() {
      @Override
      @Nullable
      public UserEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfPinHash = CursorUtil.getColumnIndexOrThrow(_cursor, "pin_hash");
          final int _cursorIndexOfPinSalt = CursorUtil.getColumnIndexOrThrow(_cursor, "pin_salt");
          final int _cursorIndexOfFailedAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "failed_attempts");
          final int _cursorIndexOfLockedUntil = CursorUtil.getColumnIndexOrThrow(_cursor, "locked_until");
          final int _cursorIndexOfActive = CursorUtil.getColumnIndexOrThrow(_cursor, "active");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final UserEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpRole;
            _tmpRole = _cursor.getString(_cursorIndexOfRole);
            final String _tmpPin_hash;
            _tmpPin_hash = _cursor.getString(_cursorIndexOfPinHash);
            final String _tmpPin_salt;
            _tmpPin_salt = _cursor.getString(_cursorIndexOfPinSalt);
            final int _tmpFailed_attempts;
            _tmpFailed_attempts = _cursor.getInt(_cursorIndexOfFailedAttempts);
            final Long _tmpLocked_until;
            if (_cursor.isNull(_cursorIndexOfLockedUntil)) {
              _tmpLocked_until = null;
            } else {
              _tmpLocked_until = _cursor.getLong(_cursorIndexOfLockedUntil);
            }
            final int _tmpActive;
            _tmpActive = _cursor.getInt(_cursorIndexOfActive);
            final long _tmpCreated_at;
            _tmpCreated_at = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdated_at;
            _tmpUpdated_at = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmpVersion;
            _tmpVersion = _cursor.getInt(_cursorIndexOfVersion);
            final int _tmpDeleted;
            _tmpDeleted = _cursor.getInt(_cursorIndexOfDeleted);
            final String _tmpSync_state;
            _tmpSync_state = _cursor.getString(_cursorIndexOfSyncState);
            _result = new UserEntity(_tmpId,_tmpName,_tmpRole,_tmpPin_hash,_tmpPin_salt,_tmpFailed_attempts,_tmpLocked_until,_tmpActive,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object countActive(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM users WHERE deleted = 0 AND active = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<UserEntity>> observeActiveUsers() {
    final String _sql = "SELECT * FROM users WHERE deleted = 0 AND active = 1 ORDER BY name";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"users"}, new Callable<List<UserEntity>>() {
      @Override
      @NonNull
      public List<UserEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfPinHash = CursorUtil.getColumnIndexOrThrow(_cursor, "pin_hash");
          final int _cursorIndexOfPinSalt = CursorUtil.getColumnIndexOrThrow(_cursor, "pin_salt");
          final int _cursorIndexOfFailedAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "failed_attempts");
          final int _cursorIndexOfLockedUntil = CursorUtil.getColumnIndexOrThrow(_cursor, "locked_until");
          final int _cursorIndexOfActive = CursorUtil.getColumnIndexOrThrow(_cursor, "active");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<UserEntity> _result = new ArrayList<UserEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpRole;
            _tmpRole = _cursor.getString(_cursorIndexOfRole);
            final String _tmpPin_hash;
            _tmpPin_hash = _cursor.getString(_cursorIndexOfPinHash);
            final String _tmpPin_salt;
            _tmpPin_salt = _cursor.getString(_cursorIndexOfPinSalt);
            final int _tmpFailed_attempts;
            _tmpFailed_attempts = _cursor.getInt(_cursorIndexOfFailedAttempts);
            final Long _tmpLocked_until;
            if (_cursor.isNull(_cursorIndexOfLockedUntil)) {
              _tmpLocked_until = null;
            } else {
              _tmpLocked_until = _cursor.getLong(_cursorIndexOfLockedUntil);
            }
            final int _tmpActive;
            _tmpActive = _cursor.getInt(_cursorIndexOfActive);
            final long _tmpCreated_at;
            _tmpCreated_at = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdated_at;
            _tmpUpdated_at = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmpVersion;
            _tmpVersion = _cursor.getInt(_cursorIndexOfVersion);
            final int _tmpDeleted;
            _tmpDeleted = _cursor.getInt(_cursorIndexOfDeleted);
            final String _tmpSync_state;
            _tmpSync_state = _cursor.getString(_cursorIndexOfSyncState);
            _item = new UserEntity(_tmpId,_tmpName,_tmpRole,_tmpPin_hash,_tmpPin_salt,_tmpFailed_attempts,_tmpLocked_until,_tmpActive,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
