package com.jebengokree.pos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.data.local.entity.ExpenseEntity
import com.jebengokree.pos.data.local.entity.OrderSessionEntity
import com.jebengokree.pos.data.local.entity.OrderSessionItemEntity
import com.jebengokree.pos.data.local.entity.PaymentEntity
import com.jebengokree.pos.data.local.entity.TableEntity
import com.jebengokree.pos.ui.components.EmptyState
import com.jebengokree.pos.ui.components.JopBottomSheetPopup
import com.jebengokree.pos.ui.components.ReceiptPreviewDialog
import com.jebengokree.pos.ui.theme.JopOutline
import com.jebengokree.pos.ui.theme.JopStatusAvailableText
import com.jebengokree.pos.ui.theme.JopStatusWaitingPaymentText
import com.jebengokree.pos.util.Formatters
import com.jebengokree.pos.util.ReceiptData
import com.jebengokree.pos.util.ReceiptItemLine
import com.jebengokree.pos.util.ThousandSeparatorTransformation

@Composable
fun HistoryAndCashflowScreen(
    sessions: List<OrderSessionEntity>,
    tables: List<TableEntity>,
    payments: List<PaymentEntity>,
    expenses: List<ExpenseEntity>,
    cashierName: String,
    onLoadSessionItems: suspend (Long) -> List<OrderSessionItemEntity>,
    onAddExpense: (title: String, category: String, amount: Long) -> Unit,
    onOpenKasbonSession: (Long) -> Unit,
    onReprintThermal: (OrderSessionEntity) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Transaksi, 1 = Buku Kas, 2 = Kasbon
    var selectedSession by remember { mutableStateOf<OrderSessionEntity?>(null) }
    var selectedSessionItems by remember { mutableStateOf<List<OrderSessionItemEntity>>(emptyList()) }
    var showAddExpensePopup by remember { mutableStateOf(false) }
    var expTitle by remember { mutableStateOf("") }
    var expCategory by remember { mutableStateOf("Belanja Bahan") }
    var expAmountText by remember { mutableStateOf("") }

    LaunchedEffect(selectedSession?.id) {
        selectedSessionItems = selectedSession?.let { onLoadSessionItems(it.id) } ?: emptyList()
    }

    val totalCash = payments.filter { it.isCash }.sumOf { it.amount }
    val totalQris = payments.filter { it.method.equals("QRIS", true) }.sumOf { it.amount }
    val totalTransfer = payments.filter { it.method.equals("TRANSFER", true) }.sumOf { it.amount }
    val totalIn = payments.sumOf { it.amount }
    val totalOut = expenses.sumOf { it.amount }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Riwayat & Buku Kas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (subTab == 0) {
                Button(onClick = { subTab = 0 }, modifier = Modifier.weight(1f)) { Text("Transaksi", maxLines = 1) }
            } else {
                OutlinedButton(onClick = { subTab = 0 }, modifier = Modifier.weight(1f)) { Text("Transaksi", maxLines = 1) }
            }
            if (subTab == 1) {
                Button(onClick = { subTab = 1 }, modifier = Modifier.weight(1f)) { Text("Buku Kas", maxLines = 1) }
            } else {
                OutlinedButton(onClick = { subTab = 1 }, modifier = Modifier.weight(1f)) { Text("Buku Kas", maxLines = 1) }
            }
            if (subTab == 2) {
                Button(onClick = { subTab = 2 }, modifier = Modifier.weight(1f)) { Text("Kasbon", maxLines = 1) }
            } else {
                OutlinedButton(onClick = { subTab = 2 }, modifier = Modifier.weight(1f)) { Text("Kasbon", maxLines = 1) }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (subTab == 0) {
            if (sessions.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.ReceiptLong,
                    title = "Belum Ada Transaksi",
                    subtitle = "Transaksi makan di tempat dan takeaway akan muncul di sini."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sessions, key = { it.id }) { s ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedSession = s },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, JopOutline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(s.orderNumber, fontWeight = FontWeight.Bold)
                                    Text(
                                        if (s.status == "PAID") "Lunas" else "Aktif",
                                        color = if (s.status == "PAID") JopStatusAvailableText else MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    "${if (s.orderType == "DINE_IN") "Makan di Tempat" else "Takeaway"}${if (s.customerName.isNotBlank()) " • ${s.customerName}" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text("Total: ${Formatters.formatRupiah(s.total)}", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        } else if (subTab == 1) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JopOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ringkasan Buku Kas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Tunai: ${Formatters.formatRupiah(totalCash)} | QRIS: ${Formatters.formatRupiah(totalQris)} | Transfer: ${Formatters.formatRupiah(totalTransfer)}")
                    Text("Total Masuk: ${Formatters.formatRupiah(totalIn)}", color = JopStatusAvailableText, fontWeight = FontWeight.SemiBold)
                    Text("Total Pengeluaran: ${Formatters.formatRupiah(totalOut)}", color = JopStatusWaitingPaymentText)
                    Text("Saldo Bersih: ${Formatters.formatRupiah(totalIn - totalOut)}", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { showAddExpensePopup = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Catat Pengeluaran Harian (Belanja / Gas / Es)")
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(expenses, key = { "exp-${it.id}" }) { exp ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, JopOutline)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(exp.title, fontWeight = FontWeight.SemiBold)
                                Text(exp.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("-${Formatters.formatRupiah(exp.amount)}", color = JopStatusWaitingPaymentText, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else {
            val kasbonSessions = sessions.filter { it.status != "PAID" && it.status != "CANCELLED" && it.total > it.paidAmount }
            val totalPiutang = kasbonSessions.sumOf { (it.total - it.paidAmount).coerceAtLeast(0L) }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JopOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Buku Kasbon / Piutang Pelanggan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Total Belum Lunas: ${Formatters.formatRupiah(totalPiutang)} (${kasbonSessions.size} nota)", color = JopStatusWaitingPaymentText, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (kasbonSessions.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.ReceiptLong,
                    title = "Tidak Ada Kasbon",
                    subtitle = "Semua pesanan sudah lunas."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(kasbonSessions, key = { "kasbon-${it.id}" }) { s ->
                        val sisa = (s.total - s.paidAmount).coerceAtLeast(0L)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, JopOutline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.customerName.ifBlank { s.orderNumber }, fontWeight = FontWeight.Bold)
                                    Text("Total: ${Formatters.formatRupiah(s.total)} • Dibayar: ${Formatters.formatRupiah(s.paidAmount)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Sisa: ${Formatters.formatRupiah(sisa)}", color = JopStatusWaitingPaymentText, fontWeight = FontWeight.Bold)
                                }
                                Button(onClick = { onOpenKasbonSession(s.id) }) {
                                    Text("Lunasi")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddExpensePopup) {
        JopBottomSheetPopup(onDismiss = { showAddExpensePopup = false }) {
            Text("Catat Pengeluaran Harian", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = expTitle,
                onValueChange = { expTitle = it },
                label = { Text("Keterangan Pengeluaran *") },
                placeholder = { Text("Mis. Beli Es Batu / Gas 3kg") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Belanja Bahan", "Operasional", "Kurir").forEach { cat ->
                    if (expCategory == cat) {
                        Button(onClick = { expCategory = cat }, modifier = Modifier.weight(1f)) { Text(cat, maxLines = 1) }
                    } else {
                        OutlinedButton(onClick = { expCategory = cat }, modifier = Modifier.weight(1f)) { Text(cat, maxLines = 1) }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = expAmountText,
                onValueChange = { expAmountText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Nominal (Rp) *") },
                prefix = { Text("Rp ") },
                visualTransformation = ThousandSeparatorTransformation,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showAddExpensePopup = false }, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        val amt = expAmountText.toLongOrNull() ?: 0L
                        if (expTitle.isNotBlank() && amt > 0L) {
                            onAddExpense(expTitle.trim(), expCategory, amt)
                            expTitle = ""
                            expAmountText = ""
                            showAddExpensePopup = false
                        }
                    },
                    enabled = expTitle.isNotBlank() && (expAmountText.toLongOrNull() ?: 0L) > 0L,
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan") }
            }
        }
    }

    if (selectedSession != null) {
        val s = selectedSession!!
        val groupedItems = selectedSessionItems
            .groupBy { it.productName to it.unitPrice }
            .map { (key, list) ->
                ReceiptItemLine(
                    name = key.first,
                    qty = list.sumOf { it.quantity },
                    unitPrice = key.second,
                    subtotal = list.sumOf { it.subtotal }
                )
            }
        val tableNumber = if (s.orderType == "DINE_IN") tables.firstOrNull { it.id == s.tableId }?.tableNumber else null
        val sessionPayment = payments.firstOrNull { it.sessionId == s.id }
        val paidAmount = if (s.status == "PAID") (sessionPayment?.cashReceived?.takeIf { it > 0L } ?: s.total) else s.paidAmount
        val changeAmount = if (s.status == "PAID") (paidAmount - s.total).coerceAtLeast(0L) else (s.total - s.paidAmount).coerceAtLeast(0L)

        ReceiptPreviewDialog(
            data = ReceiptData(
                orderNumber = s.orderNumber,
                title = "Cetak Ulang\n(${if (s.orderType == "DINE_IN") "Makan di Tempat" else "Dibungkus"})",
                itemLines = groupedItems,
                lines = if (groupedItems.isEmpty()) listOf("Total Pesanan" to Formatters.formatRupiah(s.total)) else emptyList(),
                total = s.total,
                paid = paidAmount,
                changeOrRemainingLabel = if (s.status == "PAID") "Kembalian" else "Sisa",
                changeOrRemainingAmount = changeAmount,
                cashierName = cashierName,
                paymentMethod = sessionPayment?.method ?: "TUNAI",
                tableNumber = tableNumber,
                customerName = s.customerName.ifBlank { null }
            ),
            onPrintThermal = { onReprintThermal(s) },
            onDismiss = { selectedSession = null }
        )
    }
}
