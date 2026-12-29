package com.ipv.pos.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Long;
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
public final class CashDao_Impl implements CashDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CashSessionEntity> __insertionAdapterOfCashSessionEntity;

  public CashDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCashSessionEntity = new EntityInsertionAdapter<CashSessionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `cash_register_sessions` (`id`,`user_id`,`opened_at`,`closed_at`,`opening_balance`,`expected_balance`,`counted_balance`,`difference`,`status`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CashSessionEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getUser_id());
        statement.bindLong(3, entity.getOpened_at());
        if (entity.getClosed_at() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getClosed_at());
        }
        statement.bindDouble(5, entity.getOpening_balance());
        if (entity.getExpected_balance() == null) {
          statement.bindNull(6);
        } else {
          statement.bindDouble(6, entity.getExpected_balance());
        }
        if (entity.getCounted_balance() == null) {
          statement.bindNull(7);
        } else {
          statement.bindDouble(7, entity.getCounted_balance());
        }
        if (entity.getDifference() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getDifference());
        }
        statement.bindString(9, entity.getStatus());
        statement.bindLong(10, entity.getCreated_at());
        statement.bindLong(11, entity.getUpdated_at());
        statement.bindLong(12, entity.getVersion());
        statement.bindLong(13, entity.getDeleted());
        statement.bindString(14, entity.getSync_state());
      }
    };
  }

  @Override
  public Object upsertSession(final CashSessionEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCashSessionEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getActiveSession(final Continuation<? super CashSessionEntity> $completion) {
    final String _sql = "SELECT * FROM cash_register_sessions WHERE status = 'OPEN' ORDER BY opened_at DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CashSessionEntity>() {
      @Override
      @Nullable
      public CashSessionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
          final int _cursorIndexOfOpenedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "opened_at");
          final int _cursorIndexOfClosedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "closed_at");
          final int _cursorIndexOfOpeningBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "opening_balance");
          final int _cursorIndexOfExpectedBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "expected_balance");
          final int _cursorIndexOfCountedBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "counted_balance");
          final int _cursorIndexOfDifference = CursorUtil.getColumnIndexOrThrow(_cursor, "difference");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final CashSessionEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpUser_id;
            _tmpUser_id = _cursor.getString(_cursorIndexOfUserId);
            final long _tmpOpened_at;
            _tmpOpened_at = _cursor.getLong(_cursorIndexOfOpenedAt);
            final Long _tmpClosed_at;
            if (_cursor.isNull(_cursorIndexOfClosedAt)) {
              _tmpClosed_at = null;
            } else {
              _tmpClosed_at = _cursor.getLong(_cursorIndexOfClosedAt);
            }
            final double _tmpOpening_balance;
            _tmpOpening_balance = _cursor.getDouble(_cursorIndexOfOpeningBalance);
            final Double _tmpExpected_balance;
            if (_cursor.isNull(_cursorIndexOfExpectedBalance)) {
              _tmpExpected_balance = null;
            } else {
              _tmpExpected_balance = _cursor.getDouble(_cursorIndexOfExpectedBalance);
            }
            final Double _tmpCounted_balance;
            if (_cursor.isNull(_cursorIndexOfCountedBalance)) {
              _tmpCounted_balance = null;
            } else {
              _tmpCounted_balance = _cursor.getDouble(_cursorIndexOfCountedBalance);
            }
            final Double _tmpDifference;
            if (_cursor.isNull(_cursorIndexOfDifference)) {
              _tmpDifference = null;
            } else {
              _tmpDifference = _cursor.getDouble(_cursorIndexOfDifference);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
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
            _result = new CashSessionEntity(_tmpId,_tmpUser_id,_tmpOpened_at,_tmpClosed_at,_tmpOpening_balance,_tmpExpected_balance,_tmpCounted_balance,_tmpDifference,_tmpStatus,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Flow<CashSessionEntity> observeActiveSession() {
    final String _sql = "SELECT * FROM cash_register_sessions WHERE status = 'OPEN' ORDER BY opened_at DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"cash_register_sessions"}, new Callable<CashSessionEntity>() {
      @Override
      @Nullable
      public CashSessionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
          final int _cursorIndexOfOpenedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "opened_at");
          final int _cursorIndexOfClosedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "closed_at");
          final int _cursorIndexOfOpeningBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "opening_balance");
          final int _cursorIndexOfExpectedBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "expected_balance");
          final int _cursorIndexOfCountedBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "counted_balance");
          final int _cursorIndexOfDifference = CursorUtil.getColumnIndexOrThrow(_cursor, "difference");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final CashSessionEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpUser_id;
            _tmpUser_id = _cursor.getString(_cursorIndexOfUserId);
            final long _tmpOpened_at;
            _tmpOpened_at = _cursor.getLong(_cursorIndexOfOpenedAt);
            final Long _tmpClosed_at;
            if (_cursor.isNull(_cursorIndexOfClosedAt)) {
              _tmpClosed_at = null;
            } else {
              _tmpClosed_at = _cursor.getLong(_cursorIndexOfClosedAt);
            }
            final double _tmpOpening_balance;
            _tmpOpening_balance = _cursor.getDouble(_cursorIndexOfOpeningBalance);
            final Double _tmpExpected_balance;
            if (_cursor.isNull(_cursorIndexOfExpectedBalance)) {
              _tmpExpected_balance = null;
            } else {
              _tmpExpected_balance = _cursor.getDouble(_cursorIndexOfExpectedBalance);
            }
            final Double _tmpCounted_balance;
            if (_cursor.isNull(_cursorIndexOfCountedBalance)) {
              _tmpCounted_balance = null;
            } else {
              _tmpCounted_balance = _cursor.getDouble(_cursorIndexOfCountedBalance);
            }
            final Double _tmpDifference;
            if (_cursor.isNull(_cursorIndexOfDifference)) {
              _tmpDifference = null;
            } else {
              _tmpDifference = _cursor.getDouble(_cursorIndexOfDifference);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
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
            _result = new CashSessionEntity(_tmpId,_tmpUser_id,_tmpOpened_at,_tmpClosed_at,_tmpOpening_balance,_tmpExpected_balance,_tmpCounted_balance,_tmpDifference,_tmpStatus,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
          } else {
            _result = null;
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

  @Override
  public Object sessionById(final String id,
      final Continuation<? super CashSessionEntity> $completion) {
    final String _sql = "SELECT * FROM cash_register_sessions WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CashSessionEntity>() {
      @Override
      @Nullable
      public CashSessionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
          final int _cursorIndexOfOpenedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "opened_at");
          final int _cursorIndexOfClosedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "closed_at");
          final int _cursorIndexOfOpeningBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "opening_balance");
          final int _cursorIndexOfExpectedBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "expected_balance");
          final int _cursorIndexOfCountedBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "counted_balance");
          final int _cursorIndexOfDifference = CursorUtil.getColumnIndexOrThrow(_cursor, "difference");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final CashSessionEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpUser_id;
            _tmpUser_id = _cursor.getString(_cursorIndexOfUserId);
            final long _tmpOpened_at;
            _tmpOpened_at = _cursor.getLong(_cursorIndexOfOpenedAt);
            final Long _tmpClosed_at;
            if (_cursor.isNull(_cursorIndexOfClosedAt)) {
              _tmpClosed_at = null;
            } else {
              _tmpClosed_at = _cursor.getLong(_cursorIndexOfClosedAt);
            }
            final double _tmpOpening_balance;
            _tmpOpening_balance = _cursor.getDouble(_cursorIndexOfOpeningBalance);
            final Double _tmpExpected_balance;
            if (_cursor.isNull(_cursorIndexOfExpectedBalance)) {
              _tmpExpected_balance = null;
            } else {
              _tmpExpected_balance = _cursor.getDouble(_cursorIndexOfExpectedBalance);
            }
            final Double _tmpCounted_balance;
            if (_cursor.isNull(_cursorIndexOfCountedBalance)) {
              _tmpCounted_balance = null;
            } else {
              _tmpCounted_balance = _cursor.getDouble(_cursorIndexOfCountedBalance);
            }
            final Double _tmpDifference;
            if (_cursor.isNull(_cursorIndexOfDifference)) {
              _tmpDifference = null;
            } else {
              _tmpDifference = _cursor.getDouble(_cursorIndexOfDifference);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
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
            _result = new CashSessionEntity(_tmpId,_tmpUser_id,_tmpOpened_at,_tmpClosed_at,_tmpOpening_balance,_tmpExpected_balance,_tmpCounted_balance,_tmpDifference,_tmpStatus,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
