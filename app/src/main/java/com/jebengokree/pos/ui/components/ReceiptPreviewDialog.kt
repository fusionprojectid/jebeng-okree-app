package com.jebengokree.pos.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.R
import com.jebengokree.pos.util.Formatters
import com.jebengokree.pos.util.ReceiptData
import com.jebengokree.pos.util.ReceiptShareHelper

@Composable
fun ReceiptPreviewDialog(
    data: ReceiptData,
    onPrintThermal: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showPrinterPicker by remember { mutableStateOf(false) }

    JopBottomSheetPopup(onDismiss = onDismiss) {
        Text("Preview Nota Sebelum Cetak", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StoreHeader(logoSize = 112.dp, logoResId = R.drawable.jop_receipt_logo)
            HorizontalDivider()
            if (!data.tableNumber.isNullOrBlank()) {
                val cleanTable = data.tableNumber.removePrefix("Meja ").trim()
                Text("Meja: $cleanTable", style = MaterialTheme.typography.bodySmall)
            }
            if (!data.customerName.isNullOrBlank()) {
                Text("Pelanggan: ${data.customerName}", style = MaterialTheme.typography.bodySmall)
            }
            if (!data.customerPhone.isNullOrBlank()) {
                Text("Telp: ${data.customerPhone}", style = MaterialTheme.typography.bodySmall)
            }
            if (!data.deliveryAddress.isNullOrBlank()) {
                Text("Alamat: ${data.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
            }
            HorizontalDivider()
            Text("Nomor Struk: #${data.orderNumber.takeLast(8)}", style = MaterialTheme.typography.bodySmall)
            Text("Order ID: ${data.orderNumber}", style = MaterialTheme.typography.bodySmall)
            Text("Kasir: ${data.cashierName}", style = MaterialTheme.typography.bodySmall)
            Text("Jenis: ${data.title.replace("\n", " ")}", style = MaterialTheme.typography.bodySmall)
            HorizontalDivider()
            if (data.itemLines.isNotEmpty()) {
                data.itemLines.forEach { item ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(item.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.qty} x ${Formatters.formatRupiah(item.unitPrice)}", style = MaterialTheme.typography.bodySmall)
                            Text(Formatters.formatRupiah(item.subtotal), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                data.lines.forEach { (left, right) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(left, style = MaterialTheme.typography.bodySmall)
                        Text(right, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (data.shippingFee != null && data.shippingFee > 0L) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Ongkos Kirim", style = MaterialTheme.typography.bodySmall)
                    Text(Formatters.formatRupiah(data.shippingFee), style = MaterialTheme.typography.bodySmall)
                }
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", fontWeight = FontWeight.Bold)
                Text(Formatters.formatRupiah(data.total), fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Dibayar", style = MaterialTheme.typography.bodySmall)
                Text(Formatters.formatRupiah(data.paid), style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(data.changeOrRemainingLabel, style = MaterialTheme.typography.bodySmall)
                Text(Formatters.formatRupiah(data.changeOrRemainingAmount), style = MaterialTheme.typography.bodySmall)
            }
            HorizontalDivider()
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Terima kasih telah berkunjung ke\n${StoreInfo.getName(context)}!",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                val socials = StoreInfo.getSocialEntries(context)
                if (socials.isNotEmpty()) {
                    socials.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowItems.forEachIndexed { idx, (platform, handle) ->
                                val iconRes = when (platform) {
                                    "IG" -> R.drawable.ic_social_ig
                                    "FB" -> R.drawable.ic_social_fb
                                    "YT" -> R.drawable.ic_social_yt
                                    "TT" -> R.drawable.ic_social_tt
                                    else -> null
                                }
                                if (iconRes != null) {
                                    Image(painter = painterResource(id = iconRes), contentDescription = platform, modifier = Modifier.size(12.dp))
                                } else {
                                    Text(if (platform == "X") "𝕏" else "🌐", style = MaterialTheme.typography.labelSmall)
                                }
                                Spacer(modifier = Modifier.size(3.dp))
                                Text(handle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                if (idx < rowItems.lastIndex) {
                                    Text(" | ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val pdf = ReceiptShareHelper.generateReceiptPdf(context, data)
                        ReceiptShareHelper.sharePdfFile(context, pdf, preferWhatsApp = false)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Cetak PDF") }
                OutlinedButton(
                    onClick = { ReceiptShareHelper.shareTextToWhatsApp(context, data) },
                    modifier = Modifier.weight(1f)
                ) { Text("WhatsApp") }
            }
            Button(
                onClick = { showPrinterPicker = true },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Cetak ke Printer Thermal", fontWeight = FontWeight.Bold) }
        }
    }

    if (showPrinterPicker) {
        BluetoothPrinterPickerPopup(
            receiptData = data,
            isReprint = true,
            onPrintSuccess = {
                onPrintThermal()
                showPrinterPicker = false
                onDismiss()
            },
            onDismiss = { showPrinterPicker = false }
        )
    }
}
