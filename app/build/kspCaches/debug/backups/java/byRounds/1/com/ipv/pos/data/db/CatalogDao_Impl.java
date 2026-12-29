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
public final class CatalogDao_Impl implements CatalogDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CategoryEntity> __insertionAdapterOfCategoryEntity;

  private final EntityInsertionAdapter<ProductEntity> __insertionAdapterOfProductEntity;

  private final EntityInsertionAdapter<StockMovementEntity> __insertionAdapterOfStockMovementEntity;

  private final EntityInsertionAdapter<CustomerEntity> __insertionAdapterOfCustomerEntity;

  private final EntityInsertionAdapter<SupplierEntity> __insertionAdapterOfSupplierEntity;

  private final EntityInsertionAdapter<SupplierEntity> __insertionAdapterOfSupplierEntity_1;

  private final EntityInsertionAdapter<ProductEntity> __insertionAdapterOfProductEntity_1;

  private final EntityInsertionAdapter<CategoryEntity> __insertionAdapterOfCategoryEntity_1;

  private final EntityInsertionAdapter<CustomerEntity> __insertionAdapterOfCustomerEntity_1;

  public CatalogDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCategoryEntity = new EntityInsertionAdapter<CategoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `categories` (`id`,`name`,`parent_id`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CategoryEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getParent_id() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getParent_id());
        }
        statement.bindLong(4, entity.getCreated_at());
        statement.bindLong(5, entity.getUpdated_at());
        statement.bindLong(6, entity.getVersion());
        statement.bindLong(7, entity.getDeleted());
        statement.bindString(8, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfProductEntity = new EntityInsertionAdapter<ProductEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `products` (`id`,`sku`,`barcode`,`name`,`category_id`,`unit`,`cost_price`,`sale_price`,`tax_rate`,`min_stock`,`max_stock`,`is_service`,`parent_id`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getSku());
        if (entity.getBarcode() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getBarcode());
        }
        statement.bindString(4, entity.getName());
        if (entity.getCategory_id() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getCategory_id());
        }
        statement.bindString(6, entity.getUnit());
        statement.bindDouble(7, entity.getCost_price());
        statement.bindDouble(8, entity.getSale_price());
        statement.bindDouble(9, entity.getTax_rate());
        statement.bindDouble(10, entity.getMin_stock());
        statement.bindDouble(11, entity.getMax_stock());
        statement.bindLong(12, entity.is_service());
        if (entity.getParent_id() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getParent_id());
        }
        statement.bindLong(14, entity.getCreated_at());
        statement.bindLong(15, entity.getUpdated_at());
        statement.bindLong(16, entity.getVersion());
        statement.bindLong(17, entity.getDeleted());
        statement.bindString(18, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfStockMovementEntity = new EntityInsertionAdapter<StockMovementEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `stock_movements` (`id`,`product_id`,`type`,`quantity`,`unit_cost`,`reference_id`,`reason`,`user_id`,`occurred_at`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StockMovementEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getProduct_id());
        statement.bindString(3, entity.getType());
        statement.bindDouble(4, entity.getQuantity());
        if (entity.getUnit_cost() == null) {
          statement.bindNull(5);
        } else {
          statement.bindDouble(5, entity.getUnit_cost());
        }
        if (entity.getReference_id() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getReference_id());
        }
        if (entity.getReason() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getReason());
        }
        if (entity.getUser_id() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getUser_id());
        }
        statement.bindLong(9, entity.getOccurred_at());
        statement.bindLong(10, entity.getCreated_at());
        statement.bindLong(11, entity.getUpdated_at());
        statement.bindLong(12, entity.getVersion());
        statement.bindLong(13, entity.getDeleted());
        statement.bindString(14, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfCustomerEntity = new EntityInsertionAdapter<CustomerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `customers` (`id`,`name`,`tax_id`,`contact`,`credit_limit`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CustomerEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getTax_id() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getTax_id());
        }
        if (entity.getContact() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getContact());
        }
        if (entity.getCredit_limit() == null) {
          statement.bindNull(5);
        } else {
          statement.bindDouble(5, entity.getCredit_limit());
        }
        statement.bindLong(6, entity.getCreated_at());
        statement.bindLong(7, entity.getUpdated_at());
        statement.bindLong(8, entity.getVersion());
        statement.bindLong(9, entity.getDeleted());
        statement.bindString(10, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfSupplierEntity = new EntityInsertionAdapter<SupplierEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `suppliers` (`id`,`name`,`tax_id`,`contact`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SupplierEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getTax_id() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getTax_id());
        }
        if (entity.getContact() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getContact());
        }
        statement.bindLong(5, entity.getCreated_at());
        statement.bindLong(6, entity.getUpdated_at());
        statement.bindLong(7, entity.getVersion());
        statement.bindLong(8, entity.getDeleted());
        statement.bindString(9, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfSupplierEntity_1 = new EntityInsertionAdapter<SupplierEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `suppliers` (`id`,`name`,`tax_id`,`contact`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SupplierEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getTax_id() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getTax_id());
        }
        if (entity.getContact() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getContact());
        }
        statement.bindLong(5, entity.getCreated_at());
        statement.bindLong(6, entity.getUpdated_at());
        statement.bindLong(7, entity.getVersion());
        statement.bindLong(8, entity.getDeleted());
        statement.bindString(9, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfProductEntity_1 = new EntityInsertionAdapter<ProductEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `products` (`id`,`sku`,`barcode`,`name`,`category_id`,`unit`,`cost_price`,`sale_price`,`tax_rate`,`min_stock`,`max_stock`,`is_service`,`parent_id`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getSku());
        if (entity.getBarcode() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getBarcode());
        }
        statement.bindString(4, entity.getName());
        if (entity.getCategory_id() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getCategory_id());
        }
        statement.bindString(6, entity.getUnit());
        statement.bindDouble(7, entity.getCost_price());
        statement.bindDouble(8, entity.getSale_price());
        statement.bindDouble(9, entity.getTax_rate());
        statement.bindDouble(10, entity.getMin_stock());
        statement.bindDouble(11, entity.getMax_stock());
        statement.bindLong(12, entity.is_service());
        if (entity.getParent_id() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getParent_id());
        }
        statement.bindLong(14, entity.getCreated_at());
        statement.bindLong(15, entity.getUpdated_at());
        statement.bindLong(16, entity.getVersion());
        statement.bindLong(17, entity.getDeleted());
        statement.bindString(18, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfCategoryEntity_1 = new EntityInsertionAdapter<CategoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `categories` (`id`,`name`,`parent_id`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CategoryEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getParent_id() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getParent_id());
        }
        statement.bindLong(4, entity.getCreated_at());
        statement.bindLong(5, entity.getUpdated_at());
        statement.bindLong(6, entity.getVersion());
        statement.bindLong(7, entity.getDeleted());
        statement.bindString(8, entity.getSync_state());
      }
    };
    this.__insertionAdapterOfCustomerEntity_1 = new EntityInsertionAdapter<CustomerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `customers` (`id`,`name`,`tax_id`,`contact`,`credit_limit`,`created_at`,`updated_at`,`version`,`deleted`,`sync_state`) VALUES (?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CustomerEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getTax_id() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getTax_id());
        }
        if (entity.getContact() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getContact());
        }
        if (entity.getCredit_limit() == null) {
          statement.bindNull(5);
        } else {
          statement.bindDouble(5, entity.getCredit_limit());
        }
        statement.bindLong(6, entity.getCreated_at());
        statement.bindLong(7, entity.getUpdated_at());
        statement.bindLong(8, entity.getVersion());
        statement.bindLong(9, entity.getDeleted());
        statement.bindString(10, entity.getSync_state());
      }
    };
  }

  @Override
  public Object insertCategory(final CategoryEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCategoryEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertProduct(final ProductEntity e, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProductEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertStockMovement(final StockMovementEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfStockMovementEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertCustomer(final CustomerEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCustomerEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSupplier(final SupplierEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSupplierEntity.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertSupplier(final SupplierEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSupplierEntity_1.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertProduct(final ProductEntity e, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProductEntity_1.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertCategory(final CategoryEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCategoryEntity_1.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertCustomer(final CustomerEntity e,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCustomerEntity_1.insert(e);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object categoryByName(final String name,
      final Continuation<? super CategoryEntity> $completion) {
    final String _sql = "SELECT * FROM categories WHERE name LIKE ? AND deleted = 0 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CategoryEntity>() {
      @Override
      @Nullable
      public CategoryEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parent_id");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final CategoryEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpParent_id;
            if (_cursor.isNull(_cursorIndexOfParentId)) {
              _tmpParent_id = null;
            } else {
              _tmpParent_id = _cursor.getString(_cursorIndexOfParentId);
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
            _result = new CategoryEntity(_tmpId,_tmpName,_tmpParent_id,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Flow<List<CategoryEntity>> observeCategories() {
    final String _sql = "SELECT * FROM categories WHERE deleted = 0 ORDER BY name";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"categories"}, new Callable<List<CategoryEntity>>() {
      @Override
      @NonNull
      public List<CategoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parent_id");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<CategoryEntity> _result = new ArrayList<CategoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CategoryEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpParent_id;
            if (_cursor.isNull(_cursorIndexOfParentId)) {
              _tmpParent_id = null;
            } else {
              _tmpParent_id = _cursor.getString(_cursorIndexOfParentId);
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
            _item = new CategoryEntity(_tmpId,_tmpName,_tmpParent_id,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object productBySku(final String sku,
      final Continuation<? super ProductEntity> $completion) {
    final String _sql = "SELECT * FROM products WHERE sku = ? AND deleted = 0 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, sku);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductEntity>() {
      @Override
      @Nullable
      public ProductEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfCostPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "cost_price");
          final int _cursorIndexOfSalePrice = CursorUtil.getColumnIndexOrThrow(_cursor, "sale_price");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_rate");
          final int _cursorIndexOfMinStock = CursorUtil.getColumnIndexOrThrow(_cursor, "min_stock");
          final int _cursorIndexOfMaxStock = CursorUtil.getColumnIndexOrThrow(_cursor, "max_stock");
          final int _cursorIndexOfIsService = CursorUtil.getColumnIndexOrThrow(_cursor, "is_service");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parent_id");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final ProductEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpSku;
            _tmpSku = _cursor.getString(_cursorIndexOfSku);
            final String _tmpBarcode;
            if (_cursor.isNull(_cursorIndexOfBarcode)) {
              _tmpBarcode = null;
            } else {
              _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
            }
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory_id;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategory_id = null;
            } else {
              _tmpCategory_id = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final double _tmpCost_price;
            _tmpCost_price = _cursor.getDouble(_cursorIndexOfCostPrice);
            final double _tmpSale_price;
            _tmpSale_price = _cursor.getDouble(_cursorIndexOfSalePrice);
            final double _tmpTax_rate;
            _tmpTax_rate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpMin_stock;
            _tmpMin_stock = _cursor.getDouble(_cursorIndexOfMinStock);
            final double _tmpMax_stock;
            _tmpMax_stock = _cursor.getDouble(_cursorIndexOfMaxStock);
            final int _tmpIs_service;
            _tmpIs_service = _cursor.getInt(_cursorIndexOfIsService);
            final String _tmpParent_id;
            if (_cursor.isNull(_cursorIndexOfParentId)) {
              _tmpParent_id = null;
            } else {
              _tmpParent_id = _cursor.getString(_cursorIndexOfParentId);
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
            _result = new ProductEntity(_tmpId,_tmpSku,_tmpBarcode,_tmpName,_tmpCategory_id,_tmpUnit,_tmpCost_price,_tmpSale_price,_tmpTax_rate,_tmpMin_stock,_tmpMax_stock,_tmpIs_service,_tmpParent_id,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object productByBarcode(final String barcode,
      final Continuation<? super ProductEntity> $completion) {
    final String _sql = "SELECT * FROM products WHERE barcode = ? AND deleted = 0 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, barcode);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductEntity>() {
      @Override
      @Nullable
      public ProductEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfCostPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "cost_price");
          final int _cursorIndexOfSalePrice = CursorUtil.getColumnIndexOrThrow(_cursor, "sale_price");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_rate");
          final int _cursorIndexOfMinStock = CursorUtil.getColumnIndexOrThrow(_cursor, "min_stock");
          final int _cursorIndexOfMaxStock = CursorUtil.getColumnIndexOrThrow(_cursor, "max_stock");
          final int _cursorIndexOfIsService = CursorUtil.getColumnIndexOrThrow(_cursor, "is_service");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parent_id");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final ProductEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpSku;
            _tmpSku = _cursor.getString(_cursorIndexOfSku);
            final String _tmpBarcode;
            if (_cursor.isNull(_cursorIndexOfBarcode)) {
              _tmpBarcode = null;
            } else {
              _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
            }
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory_id;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategory_id = null;
            } else {
              _tmpCategory_id = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final double _tmpCost_price;
            _tmpCost_price = _cursor.getDouble(_cursorIndexOfCostPrice);
            final double _tmpSale_price;
            _tmpSale_price = _cursor.getDouble(_cursorIndexOfSalePrice);
            final double _tmpTax_rate;
            _tmpTax_rate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpMin_stock;
            _tmpMin_stock = _cursor.getDouble(_cursorIndexOfMinStock);
            final double _tmpMax_stock;
            _tmpMax_stock = _cursor.getDouble(_cursorIndexOfMaxStock);
            final int _tmpIs_service;
            _tmpIs_service = _cursor.getInt(_cursorIndexOfIsService);
            final String _tmpParent_id;
            if (_cursor.isNull(_cursorIndexOfParentId)) {
              _tmpParent_id = null;
            } else {
              _tmpParent_id = _cursor.getString(_cursorIndexOfParentId);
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
            _result = new ProductEntity(_tmpId,_tmpSku,_tmpBarcode,_tmpName,_tmpCategory_id,_tmpUnit,_tmpCost_price,_tmpSale_price,_tmpTax_rate,_tmpMin_stock,_tmpMax_stock,_tmpIs_service,_tmpParent_id,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object countProducts(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM products WHERE deleted = 0";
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
  public Flow<List<ProductEntity>> observeProducts() {
    final String _sql = "SELECT * FROM products WHERE deleted = 0 ORDER BY name";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"products"}, new Callable<List<ProductEntity>>() {
      @Override
      @NonNull
      public List<ProductEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfCostPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "cost_price");
          final int _cursorIndexOfSalePrice = CursorUtil.getColumnIndexOrThrow(_cursor, "sale_price");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_rate");
          final int _cursorIndexOfMinStock = CursorUtil.getColumnIndexOrThrow(_cursor, "min_stock");
          final int _cursorIndexOfMaxStock = CursorUtil.getColumnIndexOrThrow(_cursor, "max_stock");
          final int _cursorIndexOfIsService = CursorUtil.getColumnIndexOrThrow(_cursor, "is_service");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parent_id");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpSku;
            _tmpSku = _cursor.getString(_cursorIndexOfSku);
            final String _tmpBarcode;
            if (_cursor.isNull(_cursorIndexOfBarcode)) {
              _tmpBarcode = null;
            } else {
              _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
            }
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory_id;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategory_id = null;
            } else {
              _tmpCategory_id = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final double _tmpCost_price;
            _tmpCost_price = _cursor.getDouble(_cursorIndexOfCostPrice);
            final double _tmpSale_price;
            _tmpSale_price = _cursor.getDouble(_cursorIndexOfSalePrice);
            final double _tmpTax_rate;
            _tmpTax_rate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpMin_stock;
            _tmpMin_stock = _cursor.getDouble(_cursorIndexOfMinStock);
            final double _tmpMax_stock;
            _tmpMax_stock = _cursor.getDouble(_cursorIndexOfMaxStock);
            final int _tmpIs_service;
            _tmpIs_service = _cursor.getInt(_cursorIndexOfIsService);
            final String _tmpParent_id;
            if (_cursor.isNull(_cursorIndexOfParentId)) {
              _tmpParent_id = null;
            } else {
              _tmpParent_id = _cursor.getString(_cursorIndexOfParentId);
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
            _item = new ProductEntity(_tmpId,_tmpSku,_tmpBarcode,_tmpName,_tmpCategory_id,_tmpUnit,_tmpCost_price,_tmpSale_price,_tmpTax_rate,_tmpMin_stock,_tmpMax_stock,_tmpIs_service,_tmpParent_id,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object stockOf(final String productId, final Continuation<? super Double> $completion) {
    final String _sql = "SELECT COALESCE(SUM(quantity), 0) FROM stock_movements WHERE product_id = ? AND deleted = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, productId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
  public Flow<List<StockMovementEntity>> observeStockMovements(final String productId) {
    final String _sql = "SELECT * FROM stock_movements WHERE product_id = ? AND deleted = 0 ORDER BY occurred_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, productId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"stock_movements"}, new Callable<List<StockMovementEntity>>() {
      @Override
      @NonNull
      public List<StockMovementEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "product_id");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnitCost = CursorUtil.getColumnIndexOrThrow(_cursor, "unit_cost");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "reference_id");
          final int _cursorIndexOfReason = CursorUtil.getColumnIndexOrThrow(_cursor, "reason");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
          final int _cursorIndexOfOccurredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "occurred_at");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<StockMovementEntity> _result = new ArrayList<StockMovementEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final StockMovementEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpProduct_id;
            _tmpProduct_id = _cursor.getString(_cursorIndexOfProductId);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final Double _tmpUnit_cost;
            if (_cursor.isNull(_cursorIndexOfUnitCost)) {
              _tmpUnit_cost = null;
            } else {
              _tmpUnit_cost = _cursor.getDouble(_cursorIndexOfUnitCost);
            }
            final String _tmpReference_id;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReference_id = null;
            } else {
              _tmpReference_id = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final String _tmpReason;
            if (_cursor.isNull(_cursorIndexOfReason)) {
              _tmpReason = null;
            } else {
              _tmpReason = _cursor.getString(_cursorIndexOfReason);
            }
            final String _tmpUser_id;
            if (_cursor.isNull(_cursorIndexOfUserId)) {
              _tmpUser_id = null;
            } else {
              _tmpUser_id = _cursor.getString(_cursorIndexOfUserId);
            }
            final long _tmpOccurred_at;
            _tmpOccurred_at = _cursor.getLong(_cursorIndexOfOccurredAt);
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
            _item = new StockMovementEntity(_tmpId,_tmpProduct_id,_tmpType,_tmpQuantity,_tmpUnit_cost,_tmpReference_id,_tmpReason,_tmpUser_id,_tmpOccurred_at,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object customerByName(final String name,
      final Continuation<? super CustomerEntity> $completion) {
    final String _sql = "SELECT * FROM customers WHERE name LIKE ? AND deleted = 0 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CustomerEntity>() {
      @Override
      @Nullable
      public CustomerEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfTaxId = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_id");
          final int _cursorIndexOfContact = CursorUtil.getColumnIndexOrThrow(_cursor, "contact");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "credit_limit");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final CustomerEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpTax_id;
            if (_cursor.isNull(_cursorIndexOfTaxId)) {
              _tmpTax_id = null;
            } else {
              _tmpTax_id = _cursor.getString(_cursorIndexOfTaxId);
            }
            final String _tmpContact;
            if (_cursor.isNull(_cursorIndexOfContact)) {
              _tmpContact = null;
            } else {
              _tmpContact = _cursor.getString(_cursorIndexOfContact);
            }
            final Double _tmpCredit_limit;
            if (_cursor.isNull(_cursorIndexOfCreditLimit)) {
              _tmpCredit_limit = null;
            } else {
              _tmpCredit_limit = _cursor.getDouble(_cursorIndexOfCreditLimit);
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
            _result = new CustomerEntity(_tmpId,_tmpName,_tmpTax_id,_tmpContact,_tmpCredit_limit,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Flow<List<CustomerEntity>> observeCustomers() {
    final String _sql = "SELECT * FROM customers WHERE deleted = 0 ORDER BY name";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"customers"}, new Callable<List<CustomerEntity>>() {
      @Override
      @NonNull
      public List<CustomerEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfTaxId = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_id");
          final int _cursorIndexOfContact = CursorUtil.getColumnIndexOrThrow(_cursor, "contact");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "credit_limit");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<CustomerEntity> _result = new ArrayList<CustomerEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CustomerEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpTax_id;
            if (_cursor.isNull(_cursorIndexOfTaxId)) {
              _tmpTax_id = null;
            } else {
              _tmpTax_id = _cursor.getString(_cursorIndexOfTaxId);
            }
            final String _tmpContact;
            if (_cursor.isNull(_cursorIndexOfContact)) {
              _tmpContact = null;
            } else {
              _tmpContact = _cursor.getString(_cursorIndexOfContact);
            }
            final Double _tmpCredit_limit;
            if (_cursor.isNull(_cursorIndexOfCreditLimit)) {
              _tmpCredit_limit = null;
            } else {
              _tmpCredit_limit = _cursor.getDouble(_cursorIndexOfCreditLimit);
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
            _item = new CustomerEntity(_tmpId,_tmpName,_tmpTax_id,_tmpContact,_tmpCredit_limit,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object supplierByName(final String name,
      final Continuation<? super SupplierEntity> $completion) {
    final String _sql = "SELECT * FROM suppliers WHERE name LIKE ? AND deleted = 0 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SupplierEntity>() {
      @Override
      @Nullable
      public SupplierEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfTaxId = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_id");
          final int _cursorIndexOfContact = CursorUtil.getColumnIndexOrThrow(_cursor, "contact");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final SupplierEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpTax_id;
            if (_cursor.isNull(_cursorIndexOfTaxId)) {
              _tmpTax_id = null;
            } else {
              _tmpTax_id = _cursor.getString(_cursorIndexOfTaxId);
            }
            final String _tmpContact;
            if (_cursor.isNull(_cursorIndexOfContact)) {
              _tmpContact = null;
            } else {
              _tmpContact = _cursor.getString(_cursorIndexOfContact);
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
            _result = new SupplierEntity(_tmpId,_tmpName,_tmpTax_id,_tmpContact,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Flow<List<SupplierEntity>> observeSuppliers() {
    final String _sql = "SELECT * FROM suppliers WHERE deleted = 0 ORDER BY name";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"suppliers"}, new Callable<List<SupplierEntity>>() {
      @Override
      @NonNull
      public List<SupplierEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfTaxId = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_id");
          final int _cursorIndexOfContact = CursorUtil.getColumnIndexOrThrow(_cursor, "contact");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final List<SupplierEntity> _result = new ArrayList<SupplierEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SupplierEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpTax_id;
            if (_cursor.isNull(_cursorIndexOfTaxId)) {
              _tmpTax_id = null;
            } else {
              _tmpTax_id = _cursor.getString(_cursorIndexOfTaxId);
            }
            final String _tmpContact;
            if (_cursor.isNull(_cursorIndexOfContact)) {
              _tmpContact = null;
            } else {
              _tmpContact = _cursor.getString(_cursorIndexOfContact);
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
            _item = new SupplierEntity(_tmpId,_tmpName,_tmpTax_id,_tmpContact,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object supplierById(final String id,
      final Continuation<? super SupplierEntity> $completion) {
    final String _sql = "SELECT * FROM suppliers WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SupplierEntity>() {
      @Override
      @Nullable
      public SupplierEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfTaxId = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_id");
          final int _cursorIndexOfContact = CursorUtil.getColumnIndexOrThrow(_cursor, "contact");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final SupplierEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpTax_id;
            if (_cursor.isNull(_cursorIndexOfTaxId)) {
              _tmpTax_id = null;
            } else {
              _tmpTax_id = _cursor.getString(_cursorIndexOfTaxId);
            }
            final String _tmpContact;
            if (_cursor.isNull(_cursorIndexOfContact)) {
              _tmpContact = null;
            } else {
              _tmpContact = _cursor.getString(_cursorIndexOfContact);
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
            _result = new SupplierEntity(_tmpId,_tmpName,_tmpTax_id,_tmpContact,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object productById(final String id,
      final Continuation<? super ProductEntity> $completion) {
    final String _sql = "SELECT * FROM products WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductEntity>() {
      @Override
      @Nullable
      public ProductEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfCostPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "cost_price");
          final int _cursorIndexOfSalePrice = CursorUtil.getColumnIndexOrThrow(_cursor, "sale_price");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_rate");
          final int _cursorIndexOfMinStock = CursorUtil.getColumnIndexOrThrow(_cursor, "min_stock");
          final int _cursorIndexOfMaxStock = CursorUtil.getColumnIndexOrThrow(_cursor, "max_stock");
          final int _cursorIndexOfIsService = CursorUtil.getColumnIndexOrThrow(_cursor, "is_service");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parent_id");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final ProductEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpSku;
            _tmpSku = _cursor.getString(_cursorIndexOfSku);
            final String _tmpBarcode;
            if (_cursor.isNull(_cursorIndexOfBarcode)) {
              _tmpBarcode = null;
            } else {
              _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
            }
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory_id;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategory_id = null;
            } else {
              _tmpCategory_id = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final double _tmpCost_price;
            _tmpCost_price = _cursor.getDouble(_cursorIndexOfCostPrice);
            final double _tmpSale_price;
            _tmpSale_price = _cursor.getDouble(_cursorIndexOfSalePrice);
            final double _tmpTax_rate;
            _tmpTax_rate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpMin_stock;
            _tmpMin_stock = _cursor.getDouble(_cursorIndexOfMinStock);
            final double _tmpMax_stock;
            _tmpMax_stock = _cursor.getDouble(_cursorIndexOfMaxStock);
            final int _tmpIs_service;
            _tmpIs_service = _cursor.getInt(_cursorIndexOfIsService);
            final String _tmpParent_id;
            if (_cursor.isNull(_cursorIndexOfParentId)) {
              _tmpParent_id = null;
            } else {
              _tmpParent_id = _cursor.getString(_cursorIndexOfParentId);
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
            _result = new ProductEntity(_tmpId,_tmpSku,_tmpBarcode,_tmpName,_tmpCategory_id,_tmpUnit,_tmpCost_price,_tmpSale_price,_tmpTax_rate,_tmpMin_stock,_tmpMax_stock,_tmpIs_service,_tmpParent_id,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object categoryById(final String id,
      final Continuation<? super CategoryEntity> $completion) {
    final String _sql = "SELECT * FROM categories WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CategoryEntity>() {
      @Override
      @Nullable
      public CategoryEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parent_id");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final CategoryEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpParent_id;
            if (_cursor.isNull(_cursorIndexOfParentId)) {
              _tmpParent_id = null;
            } else {
              _tmpParent_id = _cursor.getString(_cursorIndexOfParentId);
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
            _result = new CategoryEntity(_tmpId,_tmpName,_tmpParent_id,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object customerById(final String id,
      final Continuation<? super CustomerEntity> $completion) {
    final String _sql = "SELECT * FROM customers WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CustomerEntity>() {
      @Override
      @Nullable
      public CustomerEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfTaxId = CursorUtil.getColumnIndexOrThrow(_cursor, "tax_id");
          final int _cursorIndexOfContact = CursorUtil.getColumnIndexOrThrow(_cursor, "contact");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "credit_limit");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final CustomerEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpTax_id;
            if (_cursor.isNull(_cursorIndexOfTaxId)) {
              _tmpTax_id = null;
            } else {
              _tmpTax_id = _cursor.getString(_cursorIndexOfTaxId);
            }
            final String _tmpContact;
            if (_cursor.isNull(_cursorIndexOfContact)) {
              _tmpContact = null;
            } else {
              _tmpContact = _cursor.getString(_cursorIndexOfContact);
            }
            final Double _tmpCredit_limit;
            if (_cursor.isNull(_cursorIndexOfCreditLimit)) {
              _tmpCredit_limit = null;
            } else {
              _tmpCredit_limit = _cursor.getDouble(_cursorIndexOfCreditLimit);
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
            _result = new CustomerEntity(_tmpId,_tmpName,_tmpTax_id,_tmpContact,_tmpCredit_limit,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
  public Object movementById(final String id,
      final Continuation<? super StockMovementEntity> $completion) {
    final String _sql = "SELECT * FROM stock_movements WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<StockMovementEntity>() {
      @Override
      @Nullable
      public StockMovementEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "product_id");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnitCost = CursorUtil.getColumnIndexOrThrow(_cursor, "unit_cost");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "reference_id");
          final int _cursorIndexOfReason = CursorUtil.getColumnIndexOrThrow(_cursor, "reason");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
          final int _cursorIndexOfOccurredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "occurred_at");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted");
          final int _cursorIndexOfSyncState = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_state");
          final StockMovementEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpProduct_id;
            _tmpProduct_id = _cursor.getString(_cursorIndexOfProductId);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final Double _tmpUnit_cost;
            if (_cursor.isNull(_cursorIndexOfUnitCost)) {
              _tmpUnit_cost = null;
            } else {
              _tmpUnit_cost = _cursor.getDouble(_cursorIndexOfUnitCost);
            }
            final String _tmpReference_id;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReference_id = null;
            } else {
              _tmpReference_id = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final String _tmpReason;
            if (_cursor.isNull(_cursorIndexOfReason)) {
              _tmpReason = null;
            } else {
              _tmpReason = _cursor.getString(_cursorIndexOfReason);
            }
            final String _tmpUser_id;
            if (_cursor.isNull(_cursorIndexOfUserId)) {
              _tmpUser_id = null;
            } else {
              _tmpUser_id = _cursor.getString(_cursorIndexOfUserId);
            }
            final long _tmpOccurred_at;
            _tmpOccurred_at = _cursor.getLong(_cursorIndexOfOccurredAt);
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
            _result = new StockMovementEntity(_tmpId,_tmpProduct_id,_tmpType,_tmpQuantity,_tmpUnit_cost,_tmpReference_id,_tmpReason,_tmpUser_id,_tmpOccurred_at,_tmpCreated_at,_tmpUpdated_at,_tmpVersion,_tmpDeleted,_tmpSync_state);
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
