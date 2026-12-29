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
public final class SalesDao_Impl implements SalesDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SaleEntity> __insertionAdapterOfSaleEntity;

  private final EntityInsertionAdapter<SaleItemEntity> __insertionAdapterOfSaleItemEntity;

  private final EntityInsertionAdapter<PaymentEntity> __insertionAdapterOfPaymentEntity;

  public SalesDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSaleEntity = new EntityInsertionAdapter<SaleEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `sales` (`id`,`invoice_id`,`customer_id`,`user_id`,`subtotal`,`discount`,`tax_total`,`total`,`payment_method`,`status`,`sold_at`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SaleEntity entity) {
        statement.bindString(1, entity.getId());
        if (entity.getInvoice_id() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getInvoice_id());
        }
        if (entity.getCustomer_id() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getCustomer_id());
        }
        statement.bindString(4, entity.getUser_id());
        statement.bindDouble(5, entity.getSubtotal());
        statement.bindDouble(6, entity.getDiscount());
        statement.bindDouble(7, entity.getTax_total());
        statement.bindDouble(8, entity.getTotal());
        if (entity.getPayment_method() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getPayment_method());
        }
        statement.bindString(10, entity.getStatus());
        statement.bindLong(11, entity.getSold_at());
        statement.bindLong(12, entity.getCreated_at());
        statement.bindLong(13, entity.getUpdated_at());
        statement.bindLong(14, entity.getVersion());
        statement.bindLong(15, entity.getDeleted());
        statement.bindString(16, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfSaleItemEntity = new EntityInsertionAdapter<SaleItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `sale_items` (`id`,`sale_id`,`product_id`,`quantity`,`unit_price`,`discount`,`tax`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SaleItemEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getSale_id());
        statement.bindString(3, entity.getProduct_id());
        statement.bindDouble(4, entity.getQuantity());
        statement.bindDouble(5, entity.getUnit_price());
        statement.bindDouble(6, entity.getDiscount());
        statement.bindDouble(7, entity.getTax());
        statement.bindLong(8, entity.getCreated_at());
        statement.bindLong(9, entity.getUpdated_at());
        statement.bindLong(10, entity.getVersion());
        statement.bindLong(11, entity.getDeleted());
        statement.bindString(12, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfPaymentEntity = new EntityInsertionAdapter<PaymentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `payments` (`id`,`sale_id`,`method`,`amount`,`currency`,`exchange_rate`,`reference`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PaymentEntity entity) {
        statement.bindString(1, entity.getId());
        if (entity.getSale_id() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getSale_id());
        }
        statement.bindString(3, entity.getMethod());
        statement.bindDouble(4, entity.getAmount());
        statement.bindString(5, entity.getCurrency());
        if (entity.getExchange_rate() == null) {
          statement.bindNull(6);
        } else {
          statement.bindDouble(6, entity.getExchange_rate());
        }
        if (entity.getReference() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getReference());
        }
        statement.bindLong(8, entity.getCreated_at());
        statement.bindLong(9, entity.getUpdated_at());
        statement.bindLong(10, entity.getVersion());
        statement.bindLong(11, entity.getDeleted());
        statement.bindString(12, entity.getSync_state());
      }
    };
  }

  @Override
  public Object insertSale(final SaleEntity e, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSaleEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSaleItem(final SaleItemEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSaleItemEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertPayment(final PaymentEntity e, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPaymentEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object saleById(final String id, final Continuation<? super SaleEntity> $completion) {
    final String _sql = "SELECT * FROM sales WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SaleEntity>() {
      @Override
      @Nullable
      public SaleEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "invoice_id");
          final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscount = CursorUtil.getColumnIndexOrThrow(_cursor, "discount");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_total");
          final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "payment_method");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSoldAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sold_at");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final SaleEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpInvoice_id;
            if (_cursor.isNull(_cursorIndexOfInvoiceId)) {
              _tmpInvoice_id = null;
            } else {
              _tmpInvoice_id = _cursor.getString(_cursorIndexOfInvoiceId);
            }
            final String _tmpCustomer_id;
            if (_cursor.isNull(_cursorIndexOfCustomerId)) {
              _tmpCustomer_id = null;
            } else {
              _tmpCustomer_id = _cursor.getString(_cursorIndexOfCustomerId);
            }
            final String _tmpUser_id;
            _tmpUser_id = _cursor.getString(_cursorIndexOfUserId);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscount;
            _tmpDiscount = _cursor.getDouble(_cursorIndexOfDiscount);
            final double _tmpTax_total;
            _tmpTax_total = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpTotal;
            _tmpTotal = _cursor.getDouble(_cursorIndexOfTotal);
            final String _tmpPayment_method;
            if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
              _tmpPayment_method = null;
            } else {
              _tmpPayment_method = _cursor.getString(_cursorIndexOfPaymentMethod);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final long _tmpSold_at;
            _tmpSold_at = _cursor.getLong(_cursorIndexOfSoldAt);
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
            _result = new SaleEntity(_tmpId,_tmpInvoice_id,_tmpCustomer_id,_tmpUser_id,_tmpSubtotal,_tmpDiscount,_tmpTax_total,_tmpTotal,_tmpPayment_method,_tmpStatus,_tmpSold_at,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object itemsOf(final String saleId,
      final Continuation<? super List<SaleItemEntity>> $completion) {
    final String _sql = "SELECT * FROM sale_items WHERE sale_id = ? AND deleted = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, saleId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SaleItemEntity>>() {
      @Override
      @NonNull
      public List<SaleItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSaleId = CursorUtil.getColumnIndexOrThrow(_cursor, "sale_id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "product_id");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unit_price");
          final int _cursorIndexOfDiscount = CursorUtil.getColumnIndexOrThrow(_cursor, "discount");
          final int _cursorIndexOfTax = CursorUtil.getColumnIndexOrThrow(_cursor, "tax");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<SaleItemEntity> _result = new ArrayList<SaleItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SaleItemEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpSale_id;
            _tmpSale_id = _cursor.getString(_cursorIndexOfSaleId);
            final String _tmpProduct_id;
            _tmpProduct_id = _cursor.getString(_cursorIndexOfProductId);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final double _tmpUnit_price;
            _tmpUnit_price = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final double _tmpDiscount;
            _tmpDiscount = _cursor.getDouble(_cursorIndexOfDiscount);
            final double _tmpTax;
            _tmpTax = _cursor.getDouble(_cursorIndexOfTax);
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
            _item = new SaleItemEntity(_tmpId,_tmpSale_id,_tmpProduct_id,_tmpQuantity,_tmpUnit_price,_tmpDiscount,_tmpTax,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
            _result.add(_item);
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
  public Object paymentsOf(final String saleId,
      final Continuation<? super List<PaymentEntity>> $completion) {
    final String _sql = "SELECT * FROM payments WHERE sale_id = ? AND deleted = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, saleId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSaleId = CursorUtil.getColumnIndexOrThrow(_cursor, "sale_id");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfExchangeRate = CursorUtil.getColumnIndexOrThrow(_cursor, "exchange_rate");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpSale_id;
            if (_cursor.isNull(_cursorIndexOfSaleId)) {
              _tmpSale_id = null;
            } else {
              _tmpSale_id = _cursor.getString(_cursorIndexOfSaleId);
            }
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final Double _tmpExchange_rate;
            if (_cursor.isNull(_cursorIndexOfExchangeRate)) {
              _tmpExchange_rate = null;
            } else {
              _tmpExchange_rate = _cursor.getDouble(_cursorIndexOfExchangeRate);
            }
            final String _tmpReference;
            if (_cursor.isNull(_cursorIndexOfReference)) {
              _tmpReference = null;
            } else {
              _tmpReference = _cursor.getString(_cursorIndexOfReference);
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
            _item = new PaymentEntity(_tmpId,_tmpSale_id,_tmpMethod,_tmpAmount,_tmpCurrency,_tmpExchange_rate,_tmpReference,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
            _result.add(_item);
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
  public Flow<List<SaleEntity>> observeSales() {
    final String _sql = "SELECT * FROM sales WHERE deleted = 0 ORDER BY sold_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"sales"}, new Callable<List<SaleEntity>>() {
      @Override
      @NonNull
      public List<SaleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "invoice_id");
          final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscount = CursorUtil.getColumnIndexOrThrow(_cursor, "discount");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_total");
          final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "payment_method");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSoldAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sold_at");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<SaleEntity> _result = new ArrayList<SaleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SaleEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpInvoice_id;
            if (_cursor.isNull(_cursorIndexOfInvoiceId)) {
              _tmpInvoice_id = null;
            } else {
              _tmpInvoice_id = _cursor.getString(_cursorIndexOfInvoiceId);
            }
            final String _tmpCustomer_id;
            if (_cursor.isNull(_cursorIndexOfCustomerId)) {
              _tmpCustomer_id = null;
            } else {
              _tmpCustomer_id = _cursor.getString(_cursorIndexOfCustomerId);
            }
            final String _tmpUser_id;
            _tmpUser_id = _cursor.getString(_cursorIndexOfUserId);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscount;
            _tmpDiscount = _cursor.getDouble(_cursorIndexOfDiscount);
            final double _tmpTax_total;
            _tmpTax_total = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpTotal;
            _tmpTotal = _cursor.getDouble(_cursorIndexOfTotal);
            final String _tmpPayment_method;
            if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
              _tmpPayment_method = null;
            } else {
              _tmpPayment_method = _cursor.getString(_cursorIndexOfPaymentMethod);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final long _tmpSold_at;
            _tmpSold_at = _cursor.getLong(_cursorIndexOfSoldAt);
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
            _item = new SaleEntity(_tmpId,_tmpInvoice_id,_tmpCustomer_id,_tmpUser_id,_tmpSubtotal,_tmpDiscount,_tmpTax_total,_tmpTotal,_tmpPayment_method,_tmpStatus,_tmpSold_at,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object getAllSales(final Continuation<? super List<SaleEntity>> $completion) {
    final String _sql = "SELECT * FROM sales WHERE deleted = 0 ORDER BY sold_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SaleEntity>>() {
      @Override
      @NonNull
      public List<SaleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "invoice_id");
          final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscount = CursorUtil.getColumnIndexOrThrow(_cursor, "discount");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_total");
          final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "payment_method");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSoldAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sold_at");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<SaleEntity> _result = new ArrayList<SaleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SaleEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpInvoice_id;
            if (_cursor.isNull(_cursorIndexOfInvoiceId)) {
              _tmpInvoice_id = null;
            } else {
              _tmpInvoice_id = _cursor.getString(_cursorIndexOfInvoiceId);
            }
            final String _tmpCustomer_id;
            if (_cursor.isNull(_cursorIndexOfCustomerId)) {
              _tmpCustomer_id = null;
            } else {
              _tmpCustomer_id = _cursor.getString(_cursorIndexOfCustomerId);
            }
            final String _tmpUser_id;
            _tmpUser_id = _cursor.getString(_cursorIndexOfUserId);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscount;
            _tmpDiscount = _cursor.getDouble(_cursorIndexOfDiscount);
            final double _tmpTax_total;
            _tmpTax_total = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpTotal;
            _tmpTotal = _cursor.getDouble(_cursorIndexOfTotal);
            final String _tmpPayment_method;
            if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
              _tmpPayment_method = null;
            } else {
              _tmpPayment_method = _cursor.getString(_cursorIndexOfPaymentMethod);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final long _tmpSold_at;
            _tmpSold_at = _cursor.getLong(_cursorIndexOfSoldAt);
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
            _item = new SaleEntity(_tmpId,_tmpInvoice_id,_tmpCustomer_id,_tmpUser_id,_tmpSubtotal,_tmpDiscount,_tmpTax_total,_tmpTotal,_tmpPayment_method,_tmpStatus,_tmpSold_at,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
            _result.add(_item);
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
