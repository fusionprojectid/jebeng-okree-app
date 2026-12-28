package com.jebengokree.pos.data.repository

import com.jebengokree.pos.data.local.dao.AuditLogDao
import com.jebengokree.pos.data.local.dao.CustomerDao
import com.jebengokree.pos.data.local.dao.OrderSessionDao
import com.jebengokree.pos.data.local.dao.TableDao
import com.jebengokree.pos.data.local.entity.AuditLogEntity
import com.jebengokree.pos.data.local.entity.CustomerEntity
import com.jebengokree.pos.data.local.entity.OrderSessionEntity
import com.jebengokree.pos.data.local.entity.OrderSessionItemEntity
import com.jebengokree.pos.data.local.entity.TableEntity
import com.jebengokree.pos.data.local.entity.UserEntity

class OrderRepository(
    private val tableDao: TableDao,
    private val customerDao: CustomerDao,
    private val orderSessionDao: OrderSessionDao,
    private val auditLogDao: AuditLogDao
) {
    suspend fun ensureDefaultTablesSeeded() {
        if (tableDao.countTables() == 0) {
            val tables = (1..15).map { num ->
                val label = "Meja %02d".format(num)
                TableEntity(tableNumber = label, status = "AVAILABLE")
            }
            tableDao.insertAll(tables)
        }
    }

    suspend fun resolveOrCreateCustomer(rawName: String): Long? {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return null
        val normalized = trimmed.lowercase()
        val existing = customerDao.findByNormalizedName(normalized)
        if (existing != null) return existing.id
        return customerDao.insert(CustomerEntity(name = trimmed, nameNormalized = normalized))
    }

    suspend fun createOrderSession(
        orderType: String, // DINE_IN atau TAKEAWAY
        table: TableEntity?,
        customerName: String,
        user: UserEntity
    ): Long {
        if (orderType == "DINE_IN") {
            require(table != null && table.status == "AVAILABLE" && table.activeSessionId == null) {
                "Meja tidak tersedia untuk sesi baru"
            }
        }
        val customerId = resolveOrCreateCustomer(customerName)
        val orderNumber = "JOS-${System.currentTimeMillis()}"
        val sessionId = orderSessionDao.insertSession(
            OrderSessionEntity(
                orderNumber = orderNumber,
                orderType = orderType,
                tableId = table?.id,
                customerId = customerId,
                customerName = customerName.trim(),
                status = "OPEN",
                createdByUserId = user.id
            )
        )
        if (table != null) {
            tableDao.update(table.copy(status = "OCCUPIED", activeSessionId = sessionId))
        }
        auditLogDao.insert(
            AuditLogEntity(
                userId = user.id,
                username = user.username,
                action = "CREATE_ORDER_SESSION",
                details = "Sesi $orderNumber ($orderType) dibuat"
            )
        )
        return sessionId
    }

    suspend fun addItemToSession(
        session: OrderSessionEntity,
        productId: Long,
        productName: String,
        unitPrice: Long,
        quantity: Int,
        batchNumber: Int,
        notes: String = ""
    ) {
        val subtotal = unitPrice * quantity
        orderSessionDao.insertItem(
            OrderSessionItemEntity(
                sessionId = session.id,
                productId = productId,
                productName = productName,
                unitPrice = unitPrice,
                quantity = quantity,
                subtotal = subtotal,
                kitchenStatus = "WAITING",
                batchNumber = batchNumber,
                notes = notes
            )
        )
        val freshSession = orderSessionDao.findSessionById(session.id) ?: session
        val newSubtotal = orderSessionDao.sumSubtotalBySession(session.id)
        val newTotal = (newSubtotal - freshSession.discount).coerceAtLeast(0L)
        orderSessionDao.updateSession(freshSession.copy(subtotal = newSubtotal, total = newTotal))
    }

    suspend fun moveTable(
        session: OrderSessionEntity,
        fromTable: TableEntity,
        toTable: TableEntity,
        user: UserEntity
    ) {
        require(toTable.status == "AVAILABLE" && toTable.activeSessionId == null) {
            "Meja tujuan tidak tersedia"
        }
        tableDao.update(fromTable.copy(status = "AVAILABLE", activeSessionId = null))
        tableDao.update(toTable.copy(status = "OCCUPIED", activeSessionId = session.id))
        orderSessionDao.updateSession(session.copy(tableId = toTable.id))
        auditLogDao.insert(
            AuditLogEntity(
                userId = user.id,
                username = user.username,
                action = "MOVE_TABLE",
                details = "Sesi ${session.orderNumber} dipindah dari ${fromTable.tableNumber} ke ${toTable.tableNumber}"
            )
        )
    }

    suspend fun closePaidSession(
        session: OrderSessionEntity,
        table: TableEntity?,
        user: UserEntity
    ) {
        orderSessionDao.updateSession(
            session.copy(status = "PAID", closedAt = System.currentTimeMillis())
        )
        if (table != null) {
            tableDao.update(table.copy(status = "AVAILABLE", activeSessionId = null))
        }
        auditLogDao.insert(
            AuditLogEntity(
                userId = user.id,
                username = user.username,
                action = "CLOSE_SESSION",
                details = "Sesi ${session.orderNumber} lunas dan ditutup"
            )
        )
    }

    suspend fun voidSession(
        session: OrderSessionEntity,
        table: TableEntity?,
        reason: String,
        user: UserEntity
    ) {
        orderSessionDao.updateSession(session.copy(status = "CANCELLED", closedAt = System.currentTimeMillis()))
        if (table != null) {
            tableDao.update(table.copy(status = "AVAILABLE", activeSessionId = null))
        }
        auditLogDao.insert(
            AuditLogEntity(
                userId = user.id,
                username = user.username,
                action = "VOID_ORDER_SESSION",
                details = "Batal ${session.orderNumber}: ${reason.ifBlank { "Tanpa keterangan" }}"
            )
        )
    }

    suspend fun recordPartialPayment(
        session: OrderSessionEntity,
        table: TableEntity?,
        paidDelta: Long,
        discount: Long,
        user: UserEntity
    ) {
        val safeDiscount = discount.coerceIn(0L, session.subtotal)
        val newTotal = (session.subtotal - safeDiscount).coerceAtLeast(0L)
        val newPaid = session.paidAmount + paidDelta
        orderSessionDao.updateSession(
            session.copy(
                discount = safeDiscount,
                total = newTotal,
                paidAmount = newPaid,
                status = "WAITING_PAYMENT"
            )
        )
        if (table != null) {
            tableDao.update(table.copy(status = "WAITING_PAYMENT"))
        }
        auditLogDao.insert(
            AuditLogEntity(
                userId = user.id,
                username = user.username,
                action = "PARTIAL_PAYMENT",
                details = "Bayar sebagian ${session.orderNumber}: +Rp$paidDelta (diskon Rp$safeDiscount)"
            )
        )
    }
}
