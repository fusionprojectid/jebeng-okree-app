package com.jebengokree.pos.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import java.util.Calendar
import com.jebengokree.pos.data.local.entity.CateringOrderEntity
import com.jebengokree.pos.domain.CateringCalculator
import com.jebengokree.pos.domain.CateringServiceType
import com.jebengokree.pos.ui.components.JopBottomSheetPopup
import com.jebengokree.pos.ui.components.ReceiptPreviewDialog
import com.jebengokree.pos.ui.theme.JopOnPrimaryContainer
import com.jebengokree.pos.ui.theme.JopOutline
import com.jebengokree.pos.ui.theme.JopPrimaryContainer
import com.jebengokree.pos.ui.theme.JopStatusAvailable
import com.jebengokree.pos.ui.theme.JopStatusAvailableText
import com.jebengokree.pos.util.Formatters
import com.jebengokree.pos.util.ReceiptData
import com.jebengokree.pos.util.ReceiptItemLine
import com.jebengokree.pos.util.ThousandSeparatorTransformation

private data class CateringDraftItem(
    val name: String,
    val qty: Int,
    val unitPrice: Long,
    val contents: String = ""
) {
    val subtotal: Long get() = qty * unitPrice
}

private fun encodeCateringNotes(items: List<CateringDraftItem>, scheduleText: String, extraNotes: String): String {
    val lines = mutableListOf<String>()
    if (scheduleText.isNotBlank()) lines.add("JADWAL:${scheduleText.trim()}")
    items.forEach { item ->
        val safeContents = item.contents.trim().replace("|", ",")
        lines.add("ITEM:${item.name}|${item.qty}|${item.unitPrice}|$safeContents")
    }
    if (extraNotes.isNotBlank()) lines.add("CATATAN:${extraNotes.trim()}")
    return lines.joinToString("\n")
}

private fun parseCateringItems(notes: String): List<ReceiptItemLine> {
    return notes.lines()
        .filter { it.startsWith("ITEM:") }
        .mapNotNull { line ->
            val parts = line.removePrefix("ITEM:").split("|")
            if (parts.size >= 3) {
                val baseName = parts[0]
                val qty = parts[1].toIntOrNull() ?: 1
                val price = parts[2].toLongOrNull() ?: 0L
                val contents = parts.getOrNull(3)?.trim().orEmpty()
                val fullName = if (contents.isNotBlank()) "$baseName (Isi: $contents)" else baseName
                ReceiptItemLine(name = fullName, qty = qty, unitPrice = price, subtotal = qty * price)
            } else null
        }
}

private fun parseCateringSchedule(notes: String): String? =
    notes.lines().firstOrNull { it.startsWith("JADWAL:") }?.removePrefix("JADWAL:")?.takeIf { it.isNotBlank() }

private fun parseCateringExtraNotes(notes: String): String? =
    notes.lines().firstOrNull { it.startsWith("CATATAN:") }?.removePrefix("CATATAN:")?.takeIf { it.isNotBlank() }

private fun cateringStatusLabel(status: String): String = when (status) {
    "DRAFT" -> "Draft"
    "PENDING_CONFIRMATION" -> "Menunggu Konfirmasi"
    "CONFIRMED" -> "Dikonfirmasi"
    "PREPARING" -> "Dalam Persiapan"
    "READY" -> "Siap Diambil/Dikirim"
    "COMPLETED" -> "Selesai"
    "CANCELLED" -> "Dibatalkan"
    else -> status
}

@Composable
fun CateringScreen(
    orders: List<CateringOrderEntity>,
    onCreateOrder: (CateringOrderEntity) -> Unit,
    onUpdateOrder: (CateringOrderEntity) -> Unit,
    createdByUserId: Long
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedOrder by remember { mutableStateOf<CateringOrderEntity?>(null) }
    var receiptOrder by remember { mutableStateOf<CateringOrderEntity?>(null) }
    var payAmountText by remember { mutableStateOf("") }

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    val initCal = remember { Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0) } }
    var schedYear by remember { mutableStateOf(initCal.get(Calendar.YEAR)) }
    var schedMonth by remember { mutableStateOf(initCal.get(Calendar.MONTH)) }
    var schedDay by remember { mutableStateOf(initCal.get(Calendar.DAY_OF_MONTH)) }
    var schedHour by remember { mutableStateOf(initCal.get(Calendar.HOUR_OF_DAY)) }
    var schedMinute by remember { mutableStateOf(initCal.get(Calendar.MINUTE)) }
    var hasPickedSchedule by remember { mutableStateOf(false) }
    var extraNotes by remember { mutableStateOf("") }
    val context = LocalContext.current
    var draftItems by remember { mutableStateOf<List<CateringDraftItem>>(emptyList()) }
    var itemNameInput by remember { mutableStateOf("") }
    var itemContentsInput by remember { mutableStateOf("") }
    var itemQtyInput by remember { mutableStateOf("10") }
    var itemPriceInput by remember { mutableStateOf("") }

    var discountText by remember { mutableStateOf("0") }
    var shippingText by remember { mutableStateOf("0") }
    var dpText by remember { mutableStateOf("0") }
    var address by remember { mutableStateOf("") }
    var isDelivery by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pesanan Katering", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Button(onClick = {
                customerName = ""
                customerPhone = ""
                val nextDay = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0) }
                schedYear = nextDay.get(Calendar.YEAR)
                schedMonth = nextDay.get(Calendar.MONTH)
                schedDay = nextDay.get(Calendar.DAY_OF_MONTH)
                schedHour = nextDay.get(Calendar.HOUR_OF_DAY)
                schedMinute = nextDay.get(Calendar.MINUTE)
                hasPickedSchedule = false
                extraNotes = ""
                draftItems = emptyList()
                itemNameInput = ""
                itemContentsInput = ""
                itemQtyInput = "10"
                itemPriceInput = ""
                discountText = "0"
                shippingText = "0"
                dpText = "0"
                address = ""
                isDelivery = false
                errorMsg = null
                showCreateDialog = true
            }) {
                Text("+ Katering")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(orders, key = { it.id }) { order ->
                val isPaid = order.remainingAmount <= 0L
                val parsedItems = remember(order.notes) { parseCateringItems(order.notes) }
                val schedule = remember(order.notes) { parseCateringSchedule(order.notes) }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedOrder = order
                        payAmountText = order.remainingAmount.toString()
                    },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, JopOutline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(order.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(
                                color = if (isPaid) JopStatusAvailable else JopPrimaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = cateringStatusLabel(order.status),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isPaid) JopStatusAvailableText else JopOnPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${order.orderNumber} • ${if (order.serviceType == "DELIVERY") "Diantar" else "Ambil Sendiri"}${if (schedule != null) " • $schedule" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (parsedItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = parsedItems.joinToString(", ") { "${it.qty}x ${it.name}" },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Total: ${Formatters.formatRupiah(order.totalAmount)}  •  Dibayar: ${Formatters.formatRupiah(order.paidAmount)}")
                        Text(
                            "Sisa: ${Formatters.formatRupiah(order.remainingAmount)}",
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPaid) JopStatusAvailableText else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (selectedOrder != null) {
        val order = selectedOrder!!
        val parsedItems = parseCateringItems(order.notes)
        val schedule = parseCateringSchedule(order.notes)
        val noteDetail = parseCateringExtraNotes(order.notes)
        JopBottomSheetPopup(onDismiss = { selectedOrder = null }) {
            Text("Kelola Katering • ${order.customerName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (schedule != null) {
                Text("Jadwal: $schedule", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (parsedItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                parsedItems.forEach { item ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${item.qty}x ${item.name}", style = MaterialTheme.typography.bodySmall)
                        Text(Formatters.formatRupiah(item.subtotal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (noteDetail != null) {
                Text("Catatan: $noteDetail", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Total: ${Formatters.formatRupiah(order.totalAmount)} | Sisa: ${Formatters.formatRupiah(order.remainingAmount)}", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = payAmountText,
                onValueChange = { payAmountText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Tambah Pembayaran / Pelunasan (Rp)") },
                prefix = { Text("Rp ") },
                visualTransformation = ThousandSeparatorTransformation,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onUpdateOrder(order.copy(status = "PREPARING")); selectedOrder = null }, modifier = Modifier.weight(1f)) { Text("Proses", maxLines = 1) }
                OutlinedButton(onClick = { onUpdateOrder(order.copy(status = "READY")); selectedOrder = null }, modifier = Modifier.weight(1f)) { Text("Siap", maxLines = 1) }
                OutlinedButton(onClick = { onUpdateOrder(order.copy(status = "COMPLETED")); selectedOrder = null }, modifier = Modifier.weight(1f)) { Text("Selesai", maxLines = 1) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    receiptOrder = order
                    selectedOrder = null
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Cetak Struk / PDF / WhatsApp") }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { selectedOrder = null }, modifier = Modifier.weight(1f)) { Text("Tutup") }
                Button(
                    onClick = {
                        val addPay = payAmountText.toLongOrNull() ?: 0L
                        if (addPay > 0L) {
                            val newPaid = order.paidAmount + addPay
                            val newRem = (order.totalAmount - newPaid).coerceAtLeast(0L)
                            onUpdateOrder(order.copy(paidAmount = newPaid, remainingAmount = newRem))
                        }
                        selectedOrder = null
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan Bayar") }
            }
        }
    }

    if (receiptOrder != null) {
        val o = receiptOrder!!
        val isDeliveryOrder = o.serviceType == "DELIVERY"
        val parsedItems = parseCateringItems(o.notes)
        val schedule = parseCateringSchedule(o.notes)
        ReceiptPreviewDialog(
            data = ReceiptData(
                orderNumber = o.orderNumber,
                title = (if (isDeliveryOrder) "Katering (Diantar)" else "Katering (Ambil Sendiri)") +
                    (if (schedule != null) "\nJadwal: $schedule" else ""),
                itemLines = parsedItems,
                lines = if (parsedItems.isEmpty()) listOf("Subtotal Pesanan" to Formatters.formatRupiah(o.subtotal)) else emptyList(),
                total = o.totalAmount,
                paid = o.paidAmount,
                changeOrRemainingLabel = "Sisa Pembayaran",
                changeOrRemainingAmount = o.remainingAmount,
                customerName = o.customerName,
                customerPhone = o.customerPhone.ifBlank { null },
                deliveryAddress = if (isDeliveryOrder) o.deliveryAddress.ifBlank { null } else null,
                shippingFee = if (isDeliveryOrder) o.shippingFee else null
            ),
            onPrintThermal = { /* Cetak ke printer thermal Bluetooth */ },
            onDismiss = { receiptOrder = null }
        )
    }

    if (showCreateDialog) {
        val computedSubtotal = draftItems.sumOf { it.subtotal }
        JopBottomSheetPopup(onDismiss = { showCreateDialog = false }) {
            Text("Buat Pesanan Katering", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Nama Pemesan *") }, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words), singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = customerPhone, onValueChange = { customerPhone = it }, label = { Text("Nomor WhatsApp / Telepon") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            val formattedDate = "%02d/%02d/%04d".format(schedDay, schedMonth + 1, schedYear)
            val formattedTime = "%02d:%02d".format(schedHour, schedMinute)
            val scheduleDisplay = "$formattedDate $formattedTime"
            Text("Jadwal Ambil / Antar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                schedYear = y
                                schedMonth = m
                                schedDay = d
                                hasPickedSchedule = true
                            },
                            schedYear,
                            schedMonth,
                            schedDay
                        ).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (hasPickedSchedule) "📅 $formattedDate" else "📅 Pilih Tanggal", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, min ->
                                schedHour = h
                                schedMinute = min
                                hasPickedSchedule = true
                            },
                            schedHour,
                            schedMinute,
                            true
                        ).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (hasPickedSchedule) "⏰ $formattedTime" else "⏰ Pilih Jam", maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            Text("Daftar Pesanan Menu & Jumlah", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = itemNameInput,
                onValueChange = { itemNameInput = it },
                label = { Text("Nama Menu / Paket Katering") },
                placeholder = { Text("Mis. Nasi Kotak Ayam Betutu") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = itemContentsInput,
                onValueChange = { itemContentsInput = it },
                label = { Text("Isi Nasi Kotak / Rincian Lauk (Opsional)") },
                placeholder = { Text("Mis. Nasi putih, ayam betutu, urap, sambal, kerupuk") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = itemQtyInput,
                    onValueChange = { itemQtyInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Jumlah") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
                OutlinedTextField(
                    value = itemPriceInput,
                    onValueChange = { itemPriceInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga Satuan") },
                    prefix = { Text("Rp ") },
                    visualTransformation = ThousandSeparatorTransformation,
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = {
                    val qty = itemQtyInput.toIntOrNull() ?: 0
                    val price = itemPriceInput.toLongOrNull() ?: 0L
                    if (itemNameInput.isNotBlank() && qty > 0 && price > 0L) {
                        draftItems = draftItems + CateringDraftItem(itemNameInput.trim(), qty, price, itemContentsInput.trim())
                        itemNameInput = ""
                        itemContentsInput = ""
                        itemQtyInput = "10"
                        itemPriceInput = ""
                        errorMsg = null
                    } else {
                        errorMsg = "Isi nama menu, jumlah (>0), dan harga satuan."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Tambah ke Daftar Pesanan") }

            if (draftItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                draftItems.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.qty}x ${item.name} (@${Formatters.formatRupiah(item.unitPrice)})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            if (item.contents.isNotBlank()) {
                                Text("Isi: ${item.contents}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(Formatters.formatRupiah(item.subtotal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { draftItems = draftItems.filterIndexed { i, _ -> i != idx } }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus item", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Text("Subtotal Otomatis: ${Formatters.formatRupiah(computedSubtotal)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { isDelivery = false; shippingText = "0" }, modifier = Modifier.weight(1f)) {
                    Text(if (!isDelivery) "✓ Ambil Sendiri" else "Ambil Sendiri", maxLines = 1)
                }
                OutlinedButton(onClick = { isDelivery = true }, modifier = Modifier.weight(1f)) {
                    Text(if (isDelivery) "✓ Diantar" else "Diantar", maxLines = 1)
                }
            }
            if (isDelivery) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat Pengiriman (wajib)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = shippingText, onValueChange = { shippingText = it.filter { ch -> ch.isDigit() } }, label = { Text("Ongkos Kirim (Rp)") }, prefix = { Text("Rp ") }, visualTransformation = ThousandSeparatorTransformation, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = discountText, onValueChange = { discountText = it.filter { ch -> ch.isDigit() } }, label = { Text("Diskon (Rp)") }, visualTransformation = ThousandSeparatorTransformation, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = dpText, onValueChange = { dpText = it.filter { ch -> ch.isDigit() } }, label = { Text("DP (Rp)") }, visualTransformation = ThousandSeparatorTransformation, singleLine = true, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = extraNotes, onValueChange = { extraNotes = it }, label = { Text("Catatan Khusus Acara (Opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showCreateDialog = false }, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        if (draftItems.isEmpty()) {
                            errorMsg = "Tambahkan minimal 1 item pesanan katering."
                            return@Button
                        }
                        try {
                            val calc = CateringCalculator.calculate(
                                subtotal = computedSubtotal,
                                discount = discountText.toLongOrNull() ?: 0L,
                                serviceType = if (isDelivery) CateringServiceType.DELIVERY else CateringServiceType.PICKUP,
                                manualShippingFee = shippingText.toLongOrNull() ?: 0L,
                                deliveryAddress = address,
                                downPayment = dpText.toLongOrNull() ?: 0L
                            )
                            val cal = Calendar.getInstance().apply {
                                set(schedYear, schedMonth, schedDay, schedHour, schedMinute, 0)
                            }
                            onCreateOrder(
                                CateringOrderEntity(
                                    orderNumber = "CAT-${System.currentTimeMillis()}",
                                    customerName = customerName.ifBlank { "Pelanggan Katering" },
                                    customerPhone = customerPhone,
                                    scheduledAt = cal.timeInMillis,
                                    serviceType = if (isDelivery) "DELIVERY" else "PICKUP",
                                    deliveryAddress = address,
                                    subtotal = calc.subtotal,
                                    discount = calc.discount,
                                    shippingFee = calc.shippingFee,
                                    totalAmount = calc.totalAmount,
                                    downPayment = calc.downPayment,
                                    paidAmount = calc.downPayment,
                                    remainingAmount = calc.remainingAmount,
                                    status = "CONFIRMED",
                                    notes = encodeCateringNotes(draftItems, scheduleDisplay, extraNotes),
                                    createdByUserId = createdByUserId
                                )
                            )
                            showCreateDialog = false
                        } catch (e: IllegalArgumentException) {
                            errorMsg = e.message
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan Katering") }
            }
        }
    }
}
