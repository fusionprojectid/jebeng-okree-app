package com.jebengokree.pos.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users", indices = [Index(value = ["username"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val pinHash: String,
    val role: String, // "OWNER" atau "CASHIER"
    val displayName: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "customers", indices = [Index(value = ["nameNormalized"], unique = true)])
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nameNormalized: String,
    val phone: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isActive: Boolean = true
)

@Entity(
    tableName = "products",
    indices = [Index("categoryId"), Index("sku")]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val name: String,
    val price: Long, // Rupiah
    val stock: Int = 0,
    val minStock: Int = 5,
    val sku: String? = null,
    val photoPath: String? = null,
    val isActive: Boolean = true
)

@Entity(tableName = "dining_tables", indices = [Index(value = ["tableNumber"], unique = true)])
data class TableEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tableNumber: String, // Contoh: "Meja 01" .. "Meja 15"
    val status: String = "AVAILABLE", // AVAILABLE, OCCUPIED, WAITING_PAYMENT, INACTIVE
    val activeSessionId: Long? = null
)

@Entity(
    tableName = "order_sessions",
    indices = [Index("tableId"), Index("customerId"), Index("status")]
)
data class OrderSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val orderType: String, // DINE_IN, TAKEAWAY
    val tableId: Long? = null,
    val customerId: Long? = null,
    val customerName: String = "",
    val status: String = "OPEN", // OPEN, WAITING_PAYMENT, PAID, CANCELLED
    val subtotal: Long = 0,
    val discount: Long = 0,
    val total: Long = 0,
    val paidAmount: Long = 0,
    val createdByUserId: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val closedAt: Long? = null
)

@Entity(
    tableName = "order_session_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("productId")]
)
data class OrderSessionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val productId: Long,
    val productName: String,
    val unitPrice: Long,
    val quantity: Int,
    val subtotal: Long,
    val kitchenStatus: String = "WAITING", // WAITING, IN_PROGRESS, DONE, SERVED, CANCELLED
    val batchNumber: Int = 1, // Untuk membedakan pesanan tambahan saat dikirim ke dapur
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "payments",
    indices = [Index("sessionId"), Index("cateringOrderId"), Index("paidAt")]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long? = null,
    val cateringOrderId: Long? = null,
    val method: String, // TUNAI, TRANSFER, QRIS, atau metode custom
    val isCash: Boolean,
    val amount: Long, // Jumlah yang dibayarkan
    val cashReceived: Long = 0,
    val changeAmount: Long = 0,
    val isCorrection: Boolean = false,
    val correctionReason: String? = null,
    val recordedByUserId: Long,
    val paidAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "catering_orders", indices = [Index("status"), Index("scheduledAt")])
data class CateringOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val customerName: String,
    val customerPhone: String,
    val orderDate: Long = System.currentTimeMillis(),
    val scheduledAt: Long,
    val serviceType: String, // PICKUP ("Ambil sendiri"), DELIVERY ("Diantar")
    val deliveryAddress: String = "",
    val recipientName: String = "",
    val recipientPhone: String = "",
    val subtotal: Long = 0,
    val discount: Long = 0,
    val shippingFee: Long = 0,
    val totalAmount: Long = 0,
    val downPayment: Long = 0,
    val paidAmount: Long = 0,
    val remainingAmount: Long = 0,
    val status: String = "DRAFT", // DRAFT, PENDING_CONFIRMATION, CONFIRMED, PREPARING, READY, COMPLETED, CANCELLED
    val notes: String = "",
    val createdByUserId: Long
)

@Entity(
    tableName = "catering_items",
    foreignKeys = [
        ForeignKey(
            entity = CateringOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["cateringOrderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("cateringOrderId")]
)
data class CateringItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cateringOrderId: Long,
    val productId: Long? = null,
    val itemName: String,
    val unitPrice: Long,
    val quantity: Int,
    val subtotal: Long
)

@Entity(tableName = "expenses", indices = [Index("createdAt")])
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Misalnya "Kurir Katering", "Operasional", dll.
    val amount: Long,
    val notes: String = "",
    val relatedCateringId: Long? = null,
    val recordedByUserId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cash_shifts", indices = [Index("openedAt")])
data class CashShiftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val openedByUserId: Long,
    val openedAt: Long = System.currentTimeMillis(),
    val openingCash: Long,
    val expectedCash: Long = 0,
    val actualCash: Long? = null,
    val cashDifference: Long? = null,
    val closedByUserId: Long? = null,
    val closedAt: Long? = null,
    val status: String = "OPEN" // OPEN, CLOSED
)

@Entity(tableName = "stock_history", indices = [Index("productId"), Index("createdAt")])
data class StockHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val changeAmount: Int, // Positif = masuk, Negatif = keluar
    val reason: String, // SALE, RESTOCK, ADJUSTMENT, CANCEL_REFUND
    val referenceId: Long? = null,
    val recordedByUserId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs", indices = [Index("createdAt"), Index("userId")])
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long?,
    val username: String,
    val action: String,
    val details: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String
)
