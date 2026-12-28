package com.jebengokree.pos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.data.local.entity.CashShiftEntity
import com.jebengokree.pos.ui.components.JopBottomSheetPopup
import com.jebengokree.pos.ui.components.blurWhen
import com.jebengokree.pos.ui.theme.JopOutline
import com.jebengokree.pos.ui.theme.JopPrimary
import com.jebengokree.pos.ui.theme.JopStatusAvailable
import com.jebengokree.pos.ui.theme.JopStatusAvailableBorder
import com.jebengokree.pos.ui.theme.JopStatusAvailableText
import com.jebengokree.pos.util.Formatters
import com.jebengokree.pos.util.ThousandSeparatorTransformation

@Composable
fun CashierShiftScreen(
    openShift: CashShiftEntity?,
    cashSalesTotal: Long,
    transactionCount: Int,
    expensesTotal: Long,
    onOpenShift: (Long) -> Unit,
    onCloseShift: (CashShiftEntity, Long) -> Unit,
    onBack: () -> Unit
) {
    var openingInput by remember { mutableStateOf("") }
    var closingInput by remember { mutableStateOf("") }
    var showCloseSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .blurWhen(showCloseSheet)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
            Text("Buka/Tutup Kasir", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        if (openShift == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JopOutline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Kasir Belum Dibuka", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = openingInput,
                        onValueChange = { openingInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Modal Awal di Laci (Rp)") },
                        visualTransformation = ThousandSeparatorTransformation,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onOpenShift(openingInput.toLongOrNull() ?: 0L); openingInput = "" },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Buka Kasir", fontWeight = FontWeight.Bold) }
                }
            }
        } else {
            val expectedInDrawer = openShift.openingCash + cashSalesTotal - expensesTotal
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, JopStatusAvailableBorder),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(JopStatusAvailable),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = JopStatusAvailableText)
                            }
                            Spacer(modifier = Modifier.size(10.dp))
                            Column {
                                Text("Kasir Terbuka", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Shift aktif saat ini", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Surface(color = JopStatusAvailableBorder, shape = RoundedCornerShape(20.dp)) {
                            Text("Aktif", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShiftStatTile("Modal awal", Formatters.formatRupiah(openShift.openingCash), Modifier.weight(1f))
                        ShiftStatTile("Penjualan tunai", Formatters.formatRupiah(cashSalesTotal), Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShiftStatTile("Transaksi", "$transactionCount • ${Formatters.formatRupiah(cashSalesTotal)}", Modifier.weight(1f))
                        ShiftStatTile(
                            "Perkiraan di laci",
                            Formatters.formatRupiah(expectedInDrawer),
                            Modifier.weight(1f),
                            highlight = true
                        )
                    }

                    Button(
                        onClick = { closingInput = expectedInDrawer.toString(); showCloseSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = JopPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Tutup Kasir", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showCloseSheet && openShift != null) {
        JopBottomSheetPopup(onDismiss = { showCloseSheet = false }) {
            Text("Tutup Kasir", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = closingInput,
                onValueChange = { closingInput = it.filter { ch -> ch.isDigit() } },
                label = { Text("Uang Fisik di Laci (Rp)") },
                visualTransformation = ThousandSeparatorTransformation,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    onCloseShift(openShift, closingInput.toLongOrNull() ?: 0L)
                    showCloseSheet = false
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Konfirmasi Tutup Kasir", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun ShiftStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        color = if (highlight) JopStatusAvailable else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = if (highlight) JopStatusAvailableText else MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (highlight) JopStatusAvailableText else MaterialTheme.colorScheme.onSurface)
        }
    }
}
