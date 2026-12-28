package com.jebengokree.pos.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.jebengokree.pos.R
import com.jebengokree.pos.printer.CashDrawerConfig
import com.jebengokree.pos.printer.CashDrawerPolicy
import com.jebengokree.pos.printer.EscPosBluetoothPrinter
import com.jebengokree.pos.printer.EscPosReceiptBuilder
import com.jebengokree.pos.printer.PaperWidth
import com.jebengokree.pos.util.Formatters
import com.jebengokree.pos.util.ReceiptData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BluetoothPrinterPickerPopup(
    receiptData: ReceiptData,
    isReprint: Boolean = false,
    isKitchenTicket: Boolean = false,
    isDrawerKickOnly: Boolean = false,
    onPrintSuccess: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val printerService = remember { EscPosBluetoothPrinter() }
    val prefs = remember { context.getSharedPreferences("jop_printer", Context.MODE_PRIVATE) }

    var devices by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var selectedMac by remember { mutableStateOf(prefs.getString("last_printer_mac", null)) }
    var isPrinting by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var needsPermission by remember { mutableStateOf(false) }

    fun loadDevices() {
        val hasPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        needsPermission = !hasPerm
        if (hasPerm) {
            devices = printerService.getPairedPrinters(context)
            if (selectedMac == null && devices.isNotEmpty()) {
                selectedMac = devices.first().second
            }
        } else {
            devices = emptyList()
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            loadDevices()
        } else {
            statusText = "Izin Bluetooth ditolak. Aktifkan izin Perangkat Sekitar di pengaturan HP."
        }
    }

    LaunchedEffect(Unit) {
        loadDevices()
    }

    JopBottomSheetPopup(onDismiss = { if (!isPrinting) onDismiss() }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pilih Perangkat Printer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            IconButton(onClick = { loadDevices() }, enabled = !isPrinting) {
                Icon(Icons.Default.Refresh, contentDescription = "Muat ulang perangkat")
            }
        }
        Text(
            "Perangkat Bluetooth yang terhubung/terpasang di HP ini:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (needsPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Text(
                "Aplikasi membutuhkan izin Bluetooth untuk membaca daftar printer.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { permLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Izinkan Akses Bluetooth")
            }
        } else if (devices.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Belum ada perangkat Bluetooth ditemukan", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Pastikan Bluetooth HP aktif dan printer sudah dipasangkan (paired) lewat Pengaturan Bluetooth Android, lalu tekan tombol Muat Ulang.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                devices.forEach { (name, mac) ->
                    val isSelected = mac == selectedMac
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isPrinting) { selectedMac = mac },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Bluetooth,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, fontWeight = FontWeight.SemiBold)
                                Text(mac, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isSelected) {
                                Text("Dipilih", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (!statusText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                statusText!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isPrinting,
                modifier = Modifier.weight(1f)
            ) {
                Text("Batal")
            }
            Button(
                onClick = {
                    val targetMac = selectedMac ?: return@Button
                    val targetName = devices.firstOrNull { it.second == targetMac }?.first ?: targetMac
                    prefs.edit().putString("last_printer_mac", targetMac).apply()
                    isPrinting = true
                    statusText = null
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            val payload = if (isDrawerKickOnly) {
                                CashDrawerConfig(pin = 0).toEscPosCommand() + CashDrawerConfig(pin = 1).toEscPosCommand()
                            } else {
                                val lines = if (isKitchenTicket) buildKitchenTicketLines(receiptData) else buildReceiptTextLines(receiptData)
                                val logoBmp = if (isKitchenTicket) null else BitmapFactory.decodeResource(context.resources, R.drawable.jop_receipt_logo)
                                val dateStr = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault()).format(Date())
                                val shouldOpenDrawer = !isKitchenTicket && CashDrawerPolicy.shouldAutoOpenDrawer(
                                    isCashPayment = receiptData.paymentMethod.equals("TUNAI", ignoreCase = true),
                                    isNewPaymentRecorded = !isReprint,
                                    isReprint = isReprint
                                )
                                val socialEntries = if (isKitchenTicket) emptyList() else StoreInfo.getSocialEntries(context)
                                val waBmp = if (isKitchenTicket) null else renderWaLineBitmap(context, StoreInfo.getWhatsApp(context))
                                val socialBmp = if (isKitchenTicket || socialEntries.isEmpty()) null else renderSocialFooterBitmap(context, socialEntries)
                                EscPosReceiptBuilder.buildInitAndText(
                                    lines = lines,
                                    logoBitmap = logoBmp,
                                    drawerConfig = if (shouldOpenDrawer) CashDrawerConfig() else null,
                                    footerMeta = null,
                                    storeName = StoreInfo.getName(context),
                                    storeAddress = StoreInfo.getAddress(context),
                                    storeWhatsApp = StoreInfo.getWhatsApp(context),
                                    socialLines = StoreInfo.getSocialLines(context),
                                    waLineBitmap = waBmp,
                                    socialFooterBitmap = socialBmp,
                                    isKitchenTicket = isKitchenTicket
                                )
                            }
                            printerService.printBytes(context, targetMac, payload)
                        }
                        isPrinting = false
                        result.onSuccess {
                            onPrintSuccess(if (isDrawerKickOnly) "Perintah buka laci dikirim ke $targetName" else "Struk dicetak ke $targetName")
                            onDismiss()
                        }.onFailure { err ->
                            statusText = "Gagal mencetak ke $targetName: ${err.message ?: "Pastikan printer menyala"}"
                        }
                    }
                },
                enabled = !isPrinting && !selectedMac.isNullOrBlank() && devices.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                if (isPrinting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Cetak")
                }
            }
        }
    }
}

internal fun buildReceiptTextLines(data: ReceiptData): List<String> {
    val lines = mutableListOf<String>()
    val dateStr = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault()).format(Date())
    if (!data.tableNumber.isNullOrBlank()) {
        val cleanTable = data.tableNumber.removePrefix("Meja ").trim()
        lines.add("Meja: $cleanTable")
    }
    if (!data.customerName.isNullOrBlank()) lines.add("Pelanggan: ${data.customerName}")
    if (!data.customerPhone.isNullOrBlank()) lines.add("Telp: ${data.customerPhone}")
    if (!data.deliveryAddress.isNullOrBlank()) lines.add("Alamat: ${data.deliveryAddress}")
    lines.add("--------------------------------")
    lines.add("Tanggal/Jam: $dateStr")
    lines.add("Nomor Struk: #${data.orderNumber.takeLast(8)}")
    lines.add("Order ID: ${data.orderNumber}")
    lines.add("Kasir: ${data.cashierName}")
    val titleParts = data.title.split("\n")
    lines.add("Jenis: ${titleParts.first()}")
    titleParts.drop(1).forEach { lines.add(it) }
    lines.add("--------------------------------")
    if (data.itemLines.isNotEmpty()) {
        data.itemLines.forEach { item ->
            lines.add(item.name)
            lines.add(
                EscPosReceiptBuilder.formatColumns(
                    "${item.qty} x ${Formatters.formatRupiah(item.unitPrice)}",
                    Formatters.formatRupiah(item.subtotal),
                    PaperWidth.MM_58
                )
            )
        }
    } else {
        data.lines.forEach { (left, right) ->
            lines.add(EscPosReceiptBuilder.formatColumns(left, right, PaperWidth.MM_58))
        }
    }
    if (data.shippingFee != null && data.shippingFee > 0L) {
        lines.add(EscPosReceiptBuilder.formatColumns("Ongkos Kirim", Formatters.formatRupiah(data.shippingFee), PaperWidth.MM_58))
    }
    lines.add("--------------------------------")
    lines.add(EscPosReceiptBuilder.formatColumns("Total", Formatters.formatRupiah(data.total), PaperWidth.MM_58))
    lines.add(EscPosReceiptBuilder.formatColumns(data.paymentMethod, Formatters.formatRupiah(data.paid), PaperWidth.MM_58))
    lines.add(EscPosReceiptBuilder.formatColumns(data.changeOrRemainingLabel, Formatters.formatRupiah(data.changeOrRemainingAmount), PaperWidth.MM_58))
    return lines
}

private fun buildKitchenTicketLines(data: ReceiptData): List<String> {
    val lines = mutableListOf<String>()
    lines.add("*** TIKET DAPUR ***")
    lines.add("Jenis: ${data.title.replace("\n", " ")}")
    if (!data.tableNumber.isNullOrBlank()) lines.add("MEJA: ${data.tableNumber}")
    if (!data.customerName.isNullOrBlank()) lines.add("Pelanggan: ${data.customerName}")
    lines.add("Kasir: ${data.cashierName}")
    lines.add("--------------------------------")
    if (data.itemLines.isNotEmpty()) {
        data.itemLines.forEach { item ->
            lines.add("[ ${item.qty}x ] ${item.name}")
        }
    } else {
        data.lines.forEach { (left, _) ->
            lines.add("- $left")
        }
    }
    lines.add("--------------------------------")
    return lines
}

internal fun renderWaLineBitmap(context: android.content.Context, waText: String): android.graphics.Bitmap {
    val width = 384
    val height = 28
    val bmp = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    canvas.drawColor(android.graphics.Color.WHITE)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        textSize = 18f
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL)
    }
    val iconSz = 18
    val iconRaw = BitmapFactory.decodeResource(context.resources, R.drawable.ic_social_wa)
    val textW = paint.measureText(waText)
    val totalW = (if (iconRaw != null) iconSz + 6f else 0f) + textW
    var x = (width - totalW) / 2f
    if (iconRaw != null) {
        val scaled = android.graphics.Bitmap.createScaledBitmap(iconRaw, iconSz, iconSz, true)
        canvas.drawBitmap(scaled, x, (height - iconSz) / 2f, null)
        x += iconSz + 6f
    }
    val fm = paint.fontMetrics
    val baseline = (height - (fm.ascent + fm.descent)) / 2f
    canvas.drawText(waText, x, baseline, paint)
    return bmp
}

internal fun renderSocialFooterBitmap(
    context: android.content.Context,
    entries: List<Pair<String, String>>
): android.graphics.Bitmap {
    val width = 384
    val maxRowW = width - 16f
    val rowH = 26
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        textSize = 14f
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL)
    }
    val iconSz = 15
    val sep = "  |  "
    val sepW = paint.measureText(sep)

    fun iconFor(key: String): android.graphics.Bitmap? {
        val resId = when (key) {
            "IG" -> R.drawable.ic_social_ig
            "FB" -> R.drawable.ic_social_fb
            "TT" -> R.drawable.ic_social_tt
            "YT" -> R.drawable.ic_social_yt
            else -> null
        } ?: return null
        return BitmapFactory.decodeResource(context.resources, resId)
            ?.let { android.graphics.Bitmap.createScaledBitmap(it, iconSz, iconSz, true) }
    }

    // Maksimal 3 kolom per baris; otomatis turun ke baris baru jika lebar melebihi kertas 58mm
    val measured = entries.map { (key, value) ->
        val label = if (key == "X") "X: $value" else value
        val ic = iconFor(key)
        val w = (if (ic != null) iconSz + 4f else 0f) + paint.measureText(label)
        Triple(ic, label, w)
    }
    val rows = mutableListOf<List<Triple<android.graphics.Bitmap?, String, Float>>>()
    var currentRow = mutableListOf<Triple<android.graphics.Bitmap?, String, Float>>()
    var currentW = 0f
    for (item in measured) {
        val addedW = if (currentRow.isEmpty()) item.third else sepW + item.third
        if (currentRow.isNotEmpty() && (currentRow.size >= 3 || currentW + addedW > maxRowW)) {
            rows.add(currentRow)
            currentRow = mutableListOf(item)
            currentW = item.third
        } else {
            currentRow.add(item)
            currentW += addedW
        }
    }
    if (currentRow.isNotEmpty()) rows.add(currentRow)

    val height = (rows.size * rowH + 6).coerceAtLeast(28)
    val bmp = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    canvas.drawColor(android.graphics.Color.WHITE)

    rows.forEachIndexed { rIdx, parts ->
        val totalW = parts.sumOf { it.third.toDouble() }.toFloat() + (parts.size - 1).coerceAtLeast(0) * sepW
        var x = ((width - totalW) / 2f).coerceAtLeast(4f)
        val rowTop = rIdx * rowH + 3f
        val fm = paint.fontMetrics
        val baseline = rowTop + (rowH - (fm.ascent + fm.descent)) / 2f
        parts.forEachIndexed { idx, (ic, label, _) ->
            if (ic != null) {
                canvas.drawBitmap(ic, x, rowTop + (rowH - iconSz) / 2f, null)
                x += iconSz + 4f
            }
            canvas.drawText(label, x, baseline, paint)
            x += paint.measureText(label)
            if (idx < parts.lastIndex) {
                canvas.drawText(sep, x, baseline, paint)
                x += sepW
            }
        }
    }
    return bmp
}
