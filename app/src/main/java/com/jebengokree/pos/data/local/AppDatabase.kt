package com.jebengokree.pos.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jebengokree.pos.data.local.dao.AuditLogDao
import com.jebengokree.pos.data.local.dao.CashShiftDao
import com.jebengokree.pos.data.local.dao.CategoryDao
import com.jebengokree.pos.data.local.dao.CateringDao
import com.jebengokree.pos.data.local.dao.CustomerDao
import com.jebengokree.pos.data.local.dao.ExpenseDao
import com.jebengokree.pos.data.local.dao.OrderSessionDao
import com.jebengokree.pos.data.local.dao.PaymentDao
import com.jebengokree.pos.data.local.dao.ProductDao
import com.jebengokree.pos.data.local.dao.SettingsDao
import com.jebengokree.pos.data.local.dao.StockHistoryDao
import com.jebengokree.pos.data.local.dao.TableDao
import com.jebengokree.pos.data.local.dao.UserDao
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

@Database(
    entities = [
        UserEntity::class,
        CustomerEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        TableEntity::class,
        OrderSessionEntity::class,
        OrderSessionItemEntity::class,
        PaymentEntity::class,
        CateringOrderEntity::class,
        CateringItemEntity::class,
        ExpenseEntity::class,
        CashShiftEntity::class,
        StockHistoryEntity::class,
        AuditLogEntity::class,
        AppSettingEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun customerDao(): CustomerDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun tableDao(): TableDao
    abstract fun orderSessionDao(): OrderSessionDao
    abstract fun paymentDao(): PaymentDao
    abstract fun cateringDao(): CateringDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun cashShiftDao(): CashShiftDao
    abstract fun stockHistoryDao(): StockHistoryDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        const val DATABASE_NAME = "jebeng_okree_pos.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Tabel baru tanpa menghapus data lama
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `customers` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `nameNormalized` TEXT NOT NULL,
                        `phone` TEXT NOT NULL DEFAULT '',
                        `notes` TEXT NOT NULL DEFAULT '',
                        `createdAt` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_customers_nameNormalized` ON `customers` (`nameNormalized`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `dining_tables` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `tableNumber` TEXT NOT NULL,
                        `status` TEXT NOT NULL DEFAULT 'AVAILABLE',
                        `activeSessionId` INTEGER
                    )
                """.trimIndent())
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_dining_tables_tableNumber` ON `dining_tables` (`tableNumber`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `audit_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `userId` INTEGER,
                        `username` TEXT NOT NULL,
                        `action` TEXT NOT NULL,
                        `details` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_createdAt` ON `audit_logs` (`createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_userId` ON `audit_logs` (`userId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `app_settings` (
                        `key` TEXT NOT NULL,
                        `value` TEXT NOT NULL,
                        PRIMARY KEY(`key`)
                    )
                """.trimIndent())
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
