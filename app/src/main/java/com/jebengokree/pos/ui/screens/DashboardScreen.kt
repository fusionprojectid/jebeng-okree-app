package com.jebengokree.pos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.R
import com.jebengokree.pos.data.local.entity.CateringOrderEntity
import com.jebengokree.pos.data.local.entity.OrderSessionEntity
import com.jebengokree.pos.ui.components.StoreInfo
import com.jebengokree.pos.ui.theme.JopBackground
import com.jebengokree.pos.ui.theme.JopOutline
import com.jebengokree.pos.ui.theme.JopPrimary
import com.jebengokree.pos.ui.theme.JopPrimaryContainer
import com.jebengokree.pos.ui.theme.JopStatusOccupied
import com.jebengokree.pos.ui.theme.JopStatusOccupiedBorder
import com.jebengokree.pos.ui.theme.JopStatusOccupiedText
import com.jebengokree.pos.ui.theme.JopStatusWaitingPayment
import com.jebengokree.pos.ui.theme.JopStatusWaitingPaymentBorder
import com.jebengokree.pos.ui.theme.JopStatusWaitingPaymentText
import com.jebengokree.pos.util.Formatters

enum class HomeMenuDestination {
    POS,
    TABLES,
    CATERING,
    PRODUCTS,
    TRANSACTIONS,
    CASHFLOW,
    REPORTS,
    CASHIER_SHIFT,
    PRINTER,
    ACCOUNT_SETTINGS,
    GUIDE
}

private data class HomeMenuCardData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val destination: HomeMenuDestination
)

private data class DashboardAlertItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val bgColor: Color,
    val borderColor: Color,
    val fgColor: Color,
    val destination: HomeMenuDestination
)

@Composable
fun DashboardScreen(
    ownerDisplayName: String,
    userRoleLabel: String,
    occupiedTablesCount: Int,
    cateringCount: Int,
    lowStockCount: Int,
    activeSessions: List<OrderSessionEntity> = emptyList(),
    cateringOrders: List<CateringOrderEntity> = emptyList(),
    onNavigate: (HomeMenuDestination) -> Unit
) {
    val activeCateringCount = cateringOrders.count { it.status != "COMPLETED" && it.status != "CANCELLED" }
    val inProcessSessions = activeSessions.filter { it.status == "OPEN" }
    val unpaidSessions = activeSessions.filter { it.status == "WAITING_PAYMENT" || (it.status != "PAID" && it.status != "CANCELLED" && it.total > it.paidAmount) }
    val preparingCaterings = cateringOrders.filter { it.status == "PREPARING" }
    val readyCaterings = cateringOrders.filter { it.status == "READY" }
    val unpaidCaterings = cateringOrders.filter { it.status != "CANCELLED" && it.remainingAmount > 0L }

    val alerts = buildList {
        if (unpaidSessions.isNotEmpty()) {
            val totalDue = unpaidSessions.sumOf { (it.total - it.paidAmount).coerceAtLeast(0L) }
            add(
                DashboardAlertItem(
                    title = "${unpaidSessions.size} Pesanan Belum Bayar",
                    subtitle = "Sisa tagihan ${Formatters.formatRupiah(totalDue)} • Ketuk untuk lunasi",
                    icon = Icons.Default.Payments,
                    bgColor = JopStatusWaitingPayment,
                    borderColor = JopStatusWaitingPaymentBorder,
                    fgColor = JopStatusWaitingPaymentText,
                    destination = HomeMenuDestination.TRANSACTIONS
                )
            )
        }
        if (inProcessSessions.isNotEmpty()) {
            add(
                DashboardAlertItem(
                    title = "${inProcessSessions.size} Pesanan Sedang Diproses",
                    subtitle = "Meja aktif / pesanan berjalan • Ketuk untuk buka kasir",
                    icon = Icons.Default.Restaurant,
                    bgColor = JopStatusOccupied,
                    borderColor = JopStatusOccupiedBorder,
                    fgColor = JopStatusOccupiedText,
                    destination = HomeMenuDestination.POS
                )
            )
        }
        if (preparingCaterings.isNotEmpty()) {
            add(
                DashboardAlertItem(
                    title = "${preparingCaterings.size} Katering Dalam Persiapan",
                    subtitle = "Sedang dimasak/disiapkan • Ketuk untuk kelola",
                    icon = Icons.Default.NotificationsActive,
                    bgColor = JopStatusOccupied,
                    borderColor = JopStatusOccupiedBorder,
                    fgColor = JopStatusOccupiedText,
                    destination = HomeMenuDestination.CATERING
                )
            )
        }
        if (readyCaterings.isNotEmpty()) {
            add(
                DashboardAlertItem(
                    title = "${readyCaterings.size} Katering Siap Diambil/Dikirim",
                    subtitle = "Menunggu diserahkan ke pelanggan",
                    icon = Icons.Default.Star,
                    bgColor = JopStatusOccupied,
                    borderColor = JopStatusOccupiedBorder,
                    fgColor = JopStatusOccupiedText,
                    destination = HomeMenuDestination.CATERING
                )
            )
        }
        if (unpaidCaterings.isNotEmpty()) {
            val remCat = unpaidCaterings.sumOf { it.remainingAmount }
            add(
                DashboardAlertItem(
                    title = "${unpaidCaterings.size} Katering Belum Lunas",
                    subtitle = "Sisa pembayaran ${Formatters.formatRupiah(remCat)}",
                    icon = Icons.Default.Payments,
                    bgColor = JopStatusWaitingPayment,
                    borderColor = JopStatusWaitingPaymentBorder,
                    fgColor = JopStatusWaitingPaymentText,
                    destination = HomeMenuDestination.CATERING
                )
            )
        }
        if (lowStockCount > 0) {
            add(
                DashboardAlertItem(
                    title = "$lowStockCount Menu Stok Menipis",
                    subtitle = "Segera tambah stok di menu Produk",
                    icon = Icons.Default.WarningAmber,
                    bgColor = JopStatusWaitingPayment,
                    borderColor = JopStatusWaitingPaymentBorder,
                    fgColor = JopStatusWaitingPaymentText,
                    destination = HomeMenuDestination.PRODUCTS
                )
            )
        }
    }

    val menuItems = listOf(
        HomeMenuCardData("Kasir & Meja", "$occupiedTablesCount meja terisi • Dibungkus", Icons.Default.ShoppingCart, HomeMenuDestination.POS),
        HomeMenuCardData("Katering", "$activeCateringCount pesanan aktif", Icons.Default.Star, HomeMenuDestination.CATERING),
        HomeMenuCardData("Produk & Stok", if (lowStockCount > 0) "$lowStockCount stok menipis" else "Kelola menu & kategori", Icons.Default.Inventory2, HomeMenuDestination.PRODUCTS),
        HomeMenuCardData("Transaksi & Kas", if (unpaidSessions.isNotEmpty()) "${unpaidSessions.size} belum bayar" else "Riwayat, struk & arus kas", Icons.Default.ReceiptLong, HomeMenuDestination.TRANSACTIONS),
        HomeMenuCardData("Laporan", "Ringkasan & diagram tren", Icons.Default.BarChart, HomeMenuDestination.REPORTS),
        HomeMenuCardData("Sesi Kasir", "Buka/tutup kasir", Icons.Default.EventNote, HomeMenuDestination.CASHIER_SHIFT),
        HomeMenuCardData("Akun & Printer", "PIN, kasir, printer, backup", Icons.Default.ManageAccounts, HomeMenuDestination.ACCOUNT_SETTINGS),
        HomeMenuCardData("Panduan APK", "Cara pakai kasir & pemilik", Icons.AutoMirrored.Filled.MenuBook, HomeMenuDestination.GUIDE)
    )

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp)) {
        if (alerts.isNotEmpty()) {
            Text(
                "NOTIFIKASI PROSES PESANAN",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                alerts.forEach { alert ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(alert.destination) },
                        colors = CardDefaults.cardColors(containerColor = alert.bgColor),
                        border = BorderStroke(1.dp, alert.borderColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(alert.icon, contentDescription = null, tint = alert.fgColor, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(alert.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = alert.fgColor)
                                Text(alert.subtitle, style = MaterialTheme.typography.bodySmall, color = alert.fgColor.copy(alpha = 0.85f))
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = alert.fgColor)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
        Text(
            "MENU UTAMA",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 155.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(menuItems) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(item.destination) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, JopOutline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(JopPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = JopPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
