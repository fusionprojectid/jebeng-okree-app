package com.jebengokree.pos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.data.local.entity.ExpenseEntity
import com.jebengokree.pos.data.local.entity.OrderSessionItemEntity
import com.jebengokree.pos.data.local.entity.PaymentEntity
import com.jebengokree.pos.ui.theme.JopOutline
import com.jebengokree.pos.ui.theme.JopPrimary
import com.jebengokree.pos.ui.theme.JopStatusAvailableText
import com.jebengokree.pos.ui.theme.JopStatusWaitingPaymentText
import com.jebengokree.pos.util.Formatters
import com.jebengokree.pos.util.ReceiptShareHelper
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(
    payments: List<PaymentEntity>,
    expenses: List<ExpenseEntity>,
    allOrderItems: List<OrderSessionItemEntity> = emptyList(),
    onBack: () -> Unit
) {
    var selectedPeriod by remember { mutableStateOf("Minggu ini") }
    var chartMode by remember { mutableIntStateOf(0) } // 0 = Transaksi, 1 = Cashflow
    val context = LocalContext.current

    val totalIn = payments.sumOf { it.amount }
    val totalOut = expenses.sumOf { it.amount }
    val todayLabel = remember {
        SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date()).uppercase()
    }
    val dateFmt = remember { SimpleDateFormat("dd/MM", Locale("id", "ID")) }

    // Kelompokkan data untuk diagram batang
    val barData: List<Pair<String, Long>> = remember(payments, expenses, chartMode) {
        if (chartMode == 0) {
            val grouped = payments.groupBy { dateFmt.format(Date(it.paidAt)) }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
            if (grouped.isEmpty()) listOf(dateFmt.format(Date()) to 0L)
            else grouped.entries.map { it.key to it.value }.takeLast(7)
        } else {
            listOf("Masuk" to totalIn, "Keluar" to totalOut)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Laporan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Column {
                    Text("Laporan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Tren • $selectedPeriod", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = {
                val csv = "Periode,Pemasukan,Pengeluaran,Saldo\n$selectedPeriod,$totalIn,$totalOut,${totalIn - totalOut}\n"
                ReceiptShareHelper.exportCsvAndShare(context, "Laporan_JOP.csv", csv)
            }) {
                Icon(Icons.Default.Download, contentDescription = "Ekspor CSV")
            }
        }

        Text("HARI INI • $todayLabel", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)

        // Kartu Penjualan Utama (warna brand merah marun)
        Surface(
            color = JopPrimary,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Penjualan", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(Formatters.formatRupiah(totalIn), style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${payments.size} transaksi", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
            }
        }

        // Pemasukan & Pengeluaran berdampingan
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JopOutline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Pemasukan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(Formatters.formatRupiah(totalIn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = JopStatusAvailableText)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JopOutline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Pengeluaran", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(Formatters.formatRupiah(totalOut), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = JopStatusWaitingPaymentText)
                }
            }
        }

        // Header Grafik Tren + Toggle Transaksi / Cashflow
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("GRAFIK TREN", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterPill("Transaksi", chartMode == 0) { chartMode = 0 }
                FilterPill("Cashflow", chartMode == 1) { chartMode = 1 }
            }
        }

        // Filter Periode
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Hari ini", "Minggu ini", "Bulan ini", "Kustom").forEach { p ->
                FilterPill(p, selectedPeriod == p) { selectedPeriod = p }
            }
        }

        // Diagram Batang (Bar Chart)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, JopOutline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val maxVal = (barData.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(100_000L)
                Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val barCount = barData.size.coerceAtLeast(1)
                        val slotWidth = size.width / barCount
                        val barWidth = (slotWidth * 0.55f).coerceAtMost(140f)

                        // Garis grid horizontal
                        for (i in 0..3) {
                            val yLine = size.height * (i / 3f)
                            drawLine(
                                color = Color.LightGray.copy(alpha = 0.5f),
                                start = Offset(0f, yLine),
                                end = Offset(size.width, yLine),
                                strokeWidth = 1.5f
                            )
                        }

                        barData.forEachIndexed { idx, (_, value) ->
                            val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                            val barHeight = (size.height * ratio).coerceAtLeast(if (value > 0L) 12f else 4f)
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            drawRoundRect(
                                color = if (chartMode == 1 && idx == 1) JopStatusWaitingPaymentText else JopPrimary,
                                topLeft = Offset(left, size.height - barHeight),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    barData.forEach { (label, value) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text(Formatters.formatRupiah(value), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Analisis Jam Sibuk (Peak Hours)
        val peakHours = remember(payments) {
            val cal = Calendar.getInstance()
            val byHour = payments.groupBy { p ->
                cal.timeInMillis = p.paidAt
                cal.get(Calendar.HOUR_OF_DAY)
            }.mapValues { (_, list) -> list.size }
            byHour.entries.sortedByDescending { it.value }.take(5)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, JopOutline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Jam Sibuk (Peak Hours)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (peakHours.isEmpty()) {
                    Text("Belum ada transaksi pada periode ini.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    peakHours.forEach { (hour, count) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pukul %02d:00 – %02d:59".format(hour, hour), style = MaterialTheme.typography.bodyMedium)
                            Text("$count transaksi", fontWeight = FontWeight.Bold, color = JopPrimary)
                        }
                    }
                }
            }
        }

        // Top 10 Menu Terlaris
        val topMenus = remember(allOrderItems) {
            allOrderItems
                .groupBy { it.productName.substringBefore(" (") }
                .mapValues { (_, list) -> list.sumOf { it.quantity } to list.sumOf { it.subtotal } }
                .entries
                .sortedByDescending { it.value.first }
                .take(10)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, JopOutline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Top 10 Menu Terlaris", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (topMenus.isEmpty()) {
                    Text("Belum ada data penjualan menu.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    topMenus.forEachIndexed { idx, (name, stats) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${idx + 1}. $name", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text("${stats.first}x • ${Formatters.formatRupiah(stats.second)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = JopPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) JopPrimary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) JopPrimary else JopOutline)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
