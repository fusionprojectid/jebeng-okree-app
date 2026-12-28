package com.jebengokree.pos.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jebengokree.pos.data.local.entity.AppSettingEntity
import com.jebengokree.pos.data.local.entity.AuditLogEntity
import com.jebengokree.pos.data.local.entity.CashShiftEntity
import com.jebengokree.pos.data.local.entity.CategoryEntity
import com.jebengokree.pos.data.local.entity.CateringItemEntity
import com.jebengokree.pos.data.local.entity.CateringOrderEntity
import com.jebengokree.pos.data.local.entity.CustomerEntity
import com.jebengokree.pos.data.local.entity.ExpenseEntity
import com.jebengokree.pos.data.local.entity.OrderSessionEntity
import com.jebengokree.pos.data.local.entity.OrderSessionItemEntity
import com.jebengokree.pos.data.local.entity.PaymentEntity
import com.jebengokree.pos.data.local.entity.ProductEntity
import com.jebengokree.pos.data.local.entity.StockHistoryEntity
import com.jebengokree.pos.data.local.entity.TableEntity
import com.jebengokree.pos.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username AND isActive = 1 LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY id ASC")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)
}

@Dao
interface AuditLogDao {
    @Insert
    suspend fun insert(log: AuditLogEntity): Long

    @Query("SELECT * FROM audit_logs ORDER BY createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 100): Flow<List<AuditLogEntity>>
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE nameNormalized = :normalized LIMIT 1")
    suspend fun findByNormalizedName(normalized: String): CustomerEntity?

    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(customer: CustomerEntity): Long
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE isActive = 1 ORDER BY name ASC")
    fun observeActive(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): CategoryEntity?

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY name ASC")
    fun observeActive(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): ProductEntity?

    @Insert
    suspend fun insert(product: ProductEntity): Long

    @Update
    suspend fun update(product: ProductEntity)
}

@Dao
interface TableDao {
    @Query("SELECT * FROM dining_tables ORDER BY id ASC")
    fun observeAll(): Flow<List<TableEntity>>

    @Query("SELECT COUNT(*) FROM dining_tables")
    suspend fun countTables(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(tables: List<TableEntity>)

    @Update
    suspend fun update(table: TableEntity)

    @Delete
    suspend fun delete(table: TableEntity)
}

@Dao
interface OrderSessionDao {
    @Query("SELECT * FROM order_sessions WHERE status IN ('OPEN', 'WAITING_PAYMENT') ORDER BY createdAt DESC")
    fun observeActiveSessions(): Flow<List<OrderSessionEntity>>

    @Query("SELECT * FROM order_sessions ORDER BY createdAt DESC")
    fun observeAllSessions(): Flow<List<OrderSessionEntity>>

    @Query("SELECT * FROM order_session_items WHERE sessionId = :sessionId ORDER BY createdAt ASC")
    fun observeItemsBySession(sessionId: Long): Flow<List<OrderSessionItemEntity>>

    @Query("SELECT * FROM order_session_items WHERE sessionId = :sessionId ORDER BY createdAt ASC")
    suspend fun getItemsBySession(sessionId: Long): List<OrderSessionItemEntity>

    @Query("SELECT COALESCE(SUM(subtotal), 0) FROM order_session_items WHERE sessionId = :sessionId")
    suspend fun sumSubtotalBySession(sessionId: Long): Long

    @Query("SELECT * FROM order_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun findSessionById(sessionId: Long): OrderSessionEntity?

    @Query("SELECT * FROM order_session_items ORDER BY createdAt DESC")
    fun observeAllItems(): Flow<List<OrderSessionItemEntity>>

    @Insert
    suspend fun insertSession(session: OrderSessionEntity): Long

    @Update
    suspend fun updateSession(session: OrderSessionEntity)

    @Insert
    suspend fun insertItem(item: OrderSessionItemEntity): Long

    @Query("DELETE FROM order_session_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)
}

@Dao
interface PaymentDao {
    @Insert
    suspend fun insert(payment: PaymentEntity): Long

    @Query("SELECT * FROM payments WHERE sessionId = :sessionId ORDER BY paidAt ASC")
    fun observeBySession(sessionId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments ORDER BY paidAt DESC")
    fun observeAll(): Flow<List<PaymentEntity>>
}

@Dao
interface CateringDao {
    @Query("SELECT * FROM catering_orders ORDER BY scheduledAt ASC")
    fun observeAll(): Flow<List<CateringOrderEntity>>

    @Insert
    suspend fun insertOrder(order: CateringOrderEntity): Long

    @Update
    suspend fun updateOrder(order: CateringOrderEntity)

    @Insert
    suspend fun insertItems(items: List<CateringItemEntity>)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Insert
    suspend fun insert(expense: ExpenseEntity): Long
}

@Dao
interface CashShiftDao {
    @Query("SELECT * FROM cash_shifts WHERE status = 'OPEN' LIMIT 1")
    fun observeOpenShift(): Flow<CashShiftEntity?>

    @Insert
    suspend fun insert(shift: CashShiftEntity): Long

    @Update
    suspend fun update(shift: CashShiftEntity)
}

@Dao
interface StockHistoryDao {
    @Insert
    suspend fun insert(history: StockHistoryEntity): Long
}

@Dao
interface SettingsDao {
    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(setting: AppSettingEntity)
}
