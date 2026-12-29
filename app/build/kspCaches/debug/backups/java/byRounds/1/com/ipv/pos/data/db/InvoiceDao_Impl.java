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
public final class InvoiceDao_Impl implements InvoiceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<InvoiceEntity> __insertionAdapterOfInvoiceEntity;

  private final EntityInsertionAdapter<InvoiceItemEntity> __insertionAdapterOfInvoiceItemEntity;

  public InvoiceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfInvoiceEntity = new EntityInsertionAdapter<InvoiceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `invoices` (`id`,`folio`,`customer_id`,`sale_id`,`issue_date`,`status`,`pdf_path`,`qr_payload`,`authority_ack`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InvoiceEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getFolio());
        if (entity.getCustomer_id() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getCustomer_id());
        }
        if (entity.getSale_id() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getSale_id());
        }
        statement.bindLong(5, entity.getIssue_date());
        statement.bindString(6, entity.getStatus());
        if (entity.getPdf_path() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getPdf_path());
        }
        if (entity.getQr_payload() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getQr_payload());
        }
        if (entity.getAuthority_ack() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getAuthority_ack());
        }
        statement.bindLong(10, entity.getCreated_at());
        statement.bindLong(11, entity.getUpdated_at());
        statement.bindLong(12, entity.getVersion());
        statement.bindLong(13, entity.getDeleted());
        statement.bindString(14, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfInvoiceItemEntity = new EntityInsertionAdapter<InvoiceItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `invoice_items` (`id`,`invoice_id`,`product_id`,`description`,`quantity`,`unit_price`,`tax_rate`,`tax_amount`,`total`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InvoiceItemEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getInvoice_id());
        if (entity.getProduct_id() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getProduct_id());
        }
        statement.bindString(4, entity.getDescription());
        statement.bindDouble(5, entity.getQuantity());
        statement.bindDouble(6, entity.getUnit_price());
        statement.bindDouble(7, entity.getTax_rate());
        statement.bindDouble(8, entity.getTax_amount());
        statement.bindDouble(9, entity.getTotal());
        statement.bindLong(10, entity.getCreated_at());
        statement.bindLong(11, entity.getUpdated_at());
        statement.bindLong(12, entity.getVersion());
        statement.bindLong(13, entity.getDeleted());
        statement.bindString(14, entity.getSync_state());
      }
    };
  }

  @Override
  public Object insertInvoice(final InvoiceEntity e, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfInvoiceEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertInvoiceItem(final InvoiceItemEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfInvoiceItemEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<InvoiceEntity>> observeInvoices() {
    final String _sql = "SELECT * FROM invoices WHERE deleted = 0 ORDER BY issue_date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"invoices"}, new Callable<List<InvoiceEntity>>() {
      @Override
      @NonNull
      public List<InvoiceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFolio = CursorUtil.getColumnIndexOrThrow(_cursor, "folio");
          final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_id");
          final int _cursorIndexOfSaleId = CursorUtil.getColumnIndexOrThrow(_cursor, "sale_id");
          final int _cursorIndexOfIssueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "issue_date");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPdfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "pdf_path");
          final int _cursorIndexOfQrPayload = CursorUtil.getColumnIndexOrThrow(_cursor, "qr_payload");
          final int _cursorIndexOfAuthorityAck = CursorUtil.getColumnIndexOrThrow(_cursor, "authority_ack");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<InvoiceEntity> _result = new ArrayList<InvoiceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InvoiceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpFolio;
            _tmpFolio = _cursor.getString(_cursorIndexOfFolio);
            final String _tmpCustomer_id;
            if (_cursor.isNull(_cursorIndexOfCustomerId)) {
              _tmpCustomer_id = null;
            } else {
              _tmpCustomer_id = _cursor.getString(_cursorIndexOfCustomerId);
            }
            final String _tmpSale_id;
            if (_cursor.isNull(_cursorIndexOfSaleId)) {
              _tmpSale_id = null;
            } else {
              _tmpSale_id = _cursor.getString(_cursorIndexOfSaleId);
            }
            final long _tmpIssue_date;
            _tmpIssue_date = _cursor.getLong(_cursorIndexOfIssueDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPdf_path;
            if (_cursor.isNull(_cursorIndexOfPdfPath)) {
              _tmpPdf_path = null;
            } else {
              _tmpPdf_path = _cursor.getString(_cursorIndexOfPdfPath);
            }
            final String _tmpQr_payload;
            if (_cursor.isNull(_cursorIndexOfQrPayload)) {
              _tmpQr_payload = null;
            } else {
              _tmpQr_payload = _cursor.getString(_cursorIndexOfQrPayload);
            }
            final String _tmpAuthority_ack;
            if (_cursor.isNull(_cursorIndexOfAuthorityAck)) {
              _tmpAuthority_ack = null;
            } else {
              _tmpAuthority_ack = _cursor.getString(_cursorIndexOfAuthorityAck);
            }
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
            _item = new InvoiceEntity(_tmpId,_tmpFolio,_tmpCustomer_id,_tmpSale_id,_tmpIssue_date,_tmpStatus,_tmpPdf_path,_tmpQr_payload,_tmpAuthority_ack,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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

  @Override
  public Object invoiceById(final String id,
      final Continuation<? super InvoiceEntity> $completion) {
    final String _sql = "SELECT * FROM invoices WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<InvoiceEntity>() {
      @Override
      @Nullable
      public InvoiceEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFolio = CursorUtil.getColumnIndexOrThrow(_cursor, "folio");
          final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_id");
          final int _cursorIndexOfSaleId = CursorUtil.getColumnIndexOrThrow(_cursor, "sale_id");
          final int _cursorIndexOfIssueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "issue_date");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPdfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "pdf_path");
          final int _cursorIndexOfQrPayload = CursorUtil.getColumnIndexOrThrow(_cursor, "qr_payload");
          final int _cursorIndexOfAuthorityAck = CursorUtil.getColumnIndexOrThrow(_cursor, "authority_ack");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final InvoiceEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpFolio;
            _tmpFolio = _cursor.getString(_cursorIndexOfFolio);
            final String _tmpCustomer_id;
            if (_cursor.isNull(_cursorIndexOfCustomerId)) {
              _tmpCustomer_id = null;
            } else {
              _tmpCustomer_id = _cursor.getString(_cursorIndexOfCustomerId);
            }
            final String _tmpSale_id;
            if (_cursor.isNull(_cursorIndexOfSaleId)) {
              _tmpSale_id = null;
            } else {
              _tmpSale_id = _cursor.getString(_cursorIndexOfSaleId);
            }
            final long _tmpIssue_date;
            _tmpIssue_date = _cursor.getLong(_cursorIndexOfIssueDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPdf_path;
            if (_cursor.isNull(_cursorIndexOfPdfPath)) {
              _tmpPdf_path = null;
            } else {
              _tmpPdf_path = _cursor.getString(_cursorIndexOfPdfPath);
            }
            final String _tmpQr_payload;
            if (_cursor.isNull(_cursorIndexOfQrPayload)) {
              _tmpQr_payload = null;
            } else {
              _tmpQr_payload = _cursor.getString(_cursorIndexOfQrPayload);
            }
            final String _tmpAuthority_ack;
            if (_cursor.isNull(_cursorIndexOfAuthorityAck)) {
              _tmpAuthority_ack = null;
            } else {
              _tmpAuthority_ack = _cursor.getString(_cursorIndexOfAuthorityAck);
            }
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
            _result = new InvoiceEntity(_tmpId,_tmpFolio,_tmpCustomer_id,_tmpSale_id,_tmpIssue_date,_tmpStatus,_tmpPdf_path,_tmpQr_payload,_tmpAuthority_ack,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
