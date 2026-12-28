package com.jebengokree.pos.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.data.local.entity.CategoryEntity
import com.jebengokree.pos.data.local.entity.OrderSessionEntity
import com.jebengokree.pos.data.local.entity.OrderSessionItemEntity
import com.jebengokree.pos.data.local.entity.ProductEntity
import com.jebengokree.pos.data.local.entity.TableEntity
import com.jebengokree.pos.ui.components.BluetoothPrinterPickerPopup
import com.jebengokree.pos.ui.components.JopBottomSheetPopup
import com.jebengokree.pos.ui.components.MenuIllustrationThumb
import com.jebengokree.pos.ui.components.ReceiptPreviewDialog
import com.jebengokree.pos.ui.components.blurWhen
import com.jebengokree.pos.ui.theme.JopOutline
import com.jebengokree.pos.ui.theme.JopPrimary
import com.jebengokree.pos.ui.theme.JopPrimaryContainer
import com.jebengokree.pos.util.Formatters
import com.jebengokree.pos.util.QrisDynamicHelper
import com.jebengokree.pos.util.ReceiptData
import com.jebengokree.pos.util.ReceiptItemLine
import com.jebengokree.pos.util.ThousandSeparatorTransformation
import java.io.File

private enum class MenuSortMode(val label: String) {
    AZ("A–Z"),
    ZA("Z–A"),
    CHEAPEST("Termurah"),
    MOST_EXPENSIVE("Termahal")
}

@Composable
fun PosOrderScreen(
    session: OrderSessionEntity,
    tableNumber: String?,
    availableTables: List<TableEntity>,
    categories: List<CategoryEntity>,
    items: List<OrderSessionItemEntity>,
    products: List<ProductEntity>,
    onAddProductToSession: (ProductEntity, String) -> Unit,
    onAddCustomProduct: (ProductEntity, String, Long) -> Unit,
    onRemoveOneItem: (productName: String, unitPrice: Long) -> Unit,
    onMoveTable: (TableEntity) -> Unit,
    onPartialPay: (method: String, isCash: Boolean, amount: Long, discount: Long) -> Unit,
    onPayAndClose: (method: String, isCash: Boolean, cashReceived: Long, discount: Long) -> Unit,
    onVoidSession: (reason: String) -> Unit,
    onBack: () -> Unit
) {
    var showPayDialog by remember { mutableStateOf(false) }
    var showPreviewDialog by remember { mutableStateOf(false) }
    var showKitchenPrintDialog by remember { mutableStateOf(false) }
    var showVoidDialog by remember { mutableStateOf(false) }
    var voidReason by remember { mutableStateOf("") }
    var showMoveTableSheet by remember { mutableStateOf(false) }
    var variantProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var selectedMethod by remember { mutableStateOf("TUNAI") }
    var cashReceivedText by remember { mutableStateOf((session.total - session.paidAmount).coerceAtLeast(0L).toString()) }
    var discountText by remember { mutableStateOf(if (session.discount > 0L) session.discount.toString() else "") }
    var isGridView by remember { mutableStateOf(true) }
    var sortMode by remember { mutableStateOf(MenuSortMode.AZ) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var itemNote by remember { mutableStateOf("") }
    val context = LocalContext.current

    val anyPopupOpen = showPayDialog || showPreviewDialog || showMoveTableSheet || showKitchenPrintDialog || showVoidDialog || variantProduct != null

    val toppingCategoryId = remember(categories) {
        categories.firstOrNull { it.name.contains("Topping", ignoreCase = true) }?.id
    }
    val toppingProducts = remember(products, toppingCategoryId) {
        if (toppingCategoryId != null) products.filter { it.categoryId == toppingCategoryId } else emptyList()
    }

    fun handleProductClick(p: ProductEntity) {
        val isSeblak = p.name.startsWith("Seblak", ignoreCase = true)
        val isHotColdDrink = p.name.contains("(Panas/Es)", ignoreCase = true)
        if (isSeblak || isHotColdDrink) {
            variantProduct = p
        } else {
            onAddProductToSession(p, itemNote)
        }
    }

    // Rekomendasi menu terlaris (berdasarkan jumlah pesanan tertinggi atau urutan produk teratas)
    val bestSellers = remember(products, items) {
        val qtyByProduct = items.groupBy { it.productId }.mapValues { (_, list) -> list.sumOf { it.quantity } }
        products.sortedByDescending { qtyByProduct[it.id] ?: 0 }.take(5)
    }

    val sortedProducts = remember(products, sortMode, searchQuery, selectedCategoryId) {
        val filtered = products.filter { p ->
            val matchCat = selectedCategoryId == null || p.categoryId == selectedCategoryId
            val matchQuery = searchQuery.isBlank() || p.name.contains(searchQuery.trim(), ignoreCase = true)
            matchCat && matchQuery
        }
        when (sortMode) {
            MenuSortMode.AZ -> filtered.sortedBy { it.name.lowercase() }
            MenuSortMode.ZA -> filtered.sortedByDescending { it.name.lowercase() }
            MenuSortMode.CHEAPEST -> filtered.sortedBy { it.price }
            MenuSortMode.MOST_EXPENSIVE -> filtered.sortedByDescending { it.price }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .blurWhen(anyPopupOpen)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (tableNumber != null) "$tableNumber • ${session.customerName.ifBlank { "Tamu" }}" else "Dibungkus • ${session.customerName.ifBlank { "Tamu" }}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("Total: ${Formatters.formatRupiah(session.total)}", style = MaterialTheme.typography.titleSmall, color = JopPrimary, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (tableNumber != null && availableTables.isNotEmpty()) {
                    OutlinedButton(onClick = { showMoveTableSheet = true }) { Text("Pindah") }
                }
                OutlinedButton(onClick = onBack) { Text("Kembali") }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari menu...") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (categories.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                item {
                    val sel = selectedCategoryId == null
                    Surface(
                        modifier = Modifier.clickable { selectedCategoryId = null },
                        shape = RoundedCornerShape(16.dp),
                        color = if (sel) JopPrimary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (sel) JopPrimary else JopOutline)
                    ) {
                        Text("Semua", style = MaterialTheme.typography.labelSmall, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
                items(categories, key = { "pos-cat-${it.id}" }) { cat ->
                    val sel = selectedCategoryId == cat.id
                    Surface(
                        modifier = Modifier.clickable { selectedCategoryId = cat.id },
                        shape = RoundedCornerShape(16.dp),
                        color = if (sel) JopPrimary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (sel) JopPrimary else JopOutline)
                    ) {
                        Text(cat.name, style = MaterialTheme.typography.labelSmall, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
            }
        }

        // Pill Catatan / Pilihan Rasa Seblak Cepat
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items(listOf("Pedas Manis", "Pedas Gurih", "Goreng", "Es sedikit")) { preset ->
                val sel = itemNote == preset
                Surface(
                    modifier = Modifier.clickable { itemNote = if (sel) "" else preset },
                    shape = RoundedCornerShape(14.dp),
                    color = if (sel) JopPrimaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (sel) JopPrimary else JopOutline)
                ) {
                    Text(
                        preset,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sel) JopPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Rekomendasi Menu Terlaris
        if (bestSellers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Rekomendasi Terlaris", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(bestSellers, key = { "best-${it.id}" }) { p ->
                    Surface(
                        modifier = Modifier.clickable { handleProductClick(p); itemNote = "" },
                        shape = RoundedCornerShape(12.dp),
                        color = JopPrimaryContainer,
                        border = BorderStroke(1.dp, JopPrimary.copy(alpha = 0.3f))
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            ProductThumb(p.photoPath, sizeDp = 28)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(p.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(Formatters.formatRupiah(p.price), style = MaterialTheme.typography.labelSmall, color = JopPrimary)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        // Baris Urutkan & Toggle Grid / Daftar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(MenuSortMode.entries) { mode ->
                    val selected = sortMode == mode
                    Surface(
                        modifier = Modifier.clickable { sortMode = mode },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) JopPrimary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) JopPrimary else JopOutline)
                    ) {
                        Text(
                            mode.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            IconButton(onClick = { isGridView = !isGridView }) {
                Icon(
                    imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                    contentDescription = "Ubah Tampilan",
                    tint = JopPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        // Daftar Menu (Kotak-kotak atau Daftar) dengan Thumbnail Foto
        if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 130.dp),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sortedProducts, key = { it.id }) { p ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { handleProductClick(p); itemNote = "" },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, JopOutline),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            MenuIllustrationThumb(p.name, p.photoPath, fillSquare = true)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(p.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(Formatters.formatRupiah(p.price), style = MaterialTheme.typography.bodySmall, color = JopPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(sortedProducts, key = { it.id }) { p ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { handleProductClick(p); itemNote = "" },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, JopOutline),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                MenuIllustrationThumb(p.name, p.photoPath, sizeDp = 44)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(p.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("Stok: ${p.stock}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(Formatters.formatRupiah(p.price), style = MaterialTheme.typography.bodyMedium, color = JopPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        val groupedCart = items.groupBy { it.productName to it.unitPrice }.map { (key, list) ->
            ReceiptItemLine(key.first, list.sumOf { it.quantity }, key.second, list.sumOf { it.subtotal })
        }
        Text("Pesanan (${groupedCart.sumOf { it.qty }} item):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        LazyColumn(modifier = Modifier.weight(0.45f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(groupedCart) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${item.qty}x ${item.name}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text(Formatters.formatRupiah(item.subtotal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        modifier = Modifier.clickable { onRemoveOneItem(item.name, item.unitPrice) },
                        shape = RoundedCornerShape(6.dp),
                        color = JopPrimaryContainer
                    ) {
                        Text(" - ", style = MaterialTheme.typography.labelSmall, color = JopPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { showKitchenPrintDialog = true },
                enabled = items.isNotEmpty()
            ) { Text("Dapur") }
            OutlinedButton(
                onClick = { showVoidDialog = true }
            ) { Text("Batal", color = MaterialTheme.colorScheme.error) }
            OutlinedButton(
                onClick = { showPreviewDialog = true },
                enabled = items.isNotEmpty()
            ) { Text("PDF/WA") }
            Button(
                onClick = {
                    val due = (session.total - session.paidAmount).coerceAtLeast(0L)
                    cashReceivedText = due.toString()
                    discountText = if (session.discount > 0L) session.discount.toString() else ""
                    showPayDialog = true
                },
                enabled = session.total > 0L,
                modifier = Modifier.weight(1f)
            ) {
                val due = (session.total - session.paidAmount).coerceAtLeast(0L)
                Text("Bayar (${Formatters.formatRupiah(due)})", maxLines = 1)
            }
        }
    }

    if (showMoveTableSheet) {
        JopBottomSheetPopup(onDismiss = { showMoveTableSheet = false }) {
            Text("Pindah Meja", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Pilih meja tujuan yang tersedia:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                availableTables.take(8).forEach { target ->
                    OutlinedButton(
                        onClick = {
                            onMoveTable(target)
                            showMoveTableSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(target.tableNumber) }
                }
            }
        }
    }

    if (showPreviewDialog) {
        val groupedItems = items.groupBy { it.productName to it.unitPrice }.map { (key, list) ->
            ReceiptItemLine(
                name = key.first,
                qty = list.sumOf { it.quantity },
                unitPrice = key.second,
                subtotal = list.sumOf { it.subtotal }
            )
        }
        ReceiptPreviewDialog(
            data = ReceiptData(
                orderNumber = session.orderNumber,
                title = if (session.orderType == "DINE_IN") "Makan di Tempat" else "Dibungkus",
                itemLines = groupedItems,
                total = session.total,
                paid = session.paidAmount,
                changeOrRemainingLabel = "Sisa Tagihan",
                changeOrRemainingAmount = (session.total - session.paidAmount).coerceAtLeast(0L),
                tableNumber = if (session.orderType == "DINE_IN") tableNumber else null,
                customerName = session.customerName.ifBlank { null }
            ),
            onPrintThermal = { /* Cetak ke printer thermal Bluetooth */ },
            onDismiss = { showPreviewDialog = false }
        )
    }

    if (showPayDialog) {
        val isCash = selectedMethod == "TUNAI"
        val discount = (discountText.toLongOrNull() ?: 0L).coerceIn(0L, session.subtotal)
        val finalTotal = (session.subtotal - discount).coerceAtLeast(0L)
        val remainingDue = (finalTotal - session.paidAmount).coerceAtLeast(0L)
        val cashReceived = cashReceivedText.toLongOrNull() ?: 0L
        val change = (cashReceived - remainingDue).coerceAtLeast(0L)

        JopBottomSheetPopup(onDismiss = { showPayDialog = false }) {
            Text("Pembayaran", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (session.paidAmount > 0L) "Sisa Tagihan (Sudah bayar ${Formatters.formatRupiah(session.paidAmount)})" else "Total Tagihan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(Formatters.formatRupiah(remainingDue), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = discountText,
                onValueChange = { discountText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Diskon (Opsional)") },
                prefix = { Text("Rp ") },
                visualTransformation = ThousandSeparatorTransformation,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentMethodTile("Tunai", "TUNAI", Icons.Default.Payments, selectedMethod == "TUNAI", Modifier.weight(1f)) { selectedMethod = "TUNAI" }
                PaymentMethodTile("QRIS", "QRIS", Icons.Default.QrCode2, selectedMethod == "QRIS", Modifier.weight(1f)) { selectedMethod = "QRIS" }
                PaymentMethodTile("Transfer", "TRANSFER", Icons.Default.SyncAlt, selectedMethod == "TRANSFER", Modifier.weight(1f)) { selectedMethod = "TRANSFER" }
            }
            if (selectedMethod == "QRIS") {
                Spacer(modifier = Modifier.height(14.dp))
                var showLargeQris by remember { mutableStateOf(false) }
                val qrisFile = remember { File(context.filesDir, "store_qris.jpg") }
                val staticPayload = remember {
                    context.getSharedPreferences("jop_store", android.content.Context.MODE_PRIVATE)
                        .getString("qris_static_payload", null)
                }
                val storeName = remember { com.jebengokree.pos.ui.components.StoreInfo.getName(context) }
                val storeAddr = remember { com.jebengokree.pos.ui.components.StoreInfo.getAddress(context) }
                val storeWa = remember { com.jebengokree.pos.ui.components.StoreInfo.getWhatsApp(context) }
                val payAmountForQris = if (cashReceived in 1 until remainingDue) cashReceived else remainingDue
                val dynamicBmp = remember(staticPayload, payAmountForQris) {
                    if (!staticPayload.isNullOrBlank() && payAmountForQris > 0L) {
                        val dynPayload = QrisDynamicHelper.toDynamicQris(staticPayload, payAmountForQris)
                        QrisDynamicHelper.generateQrBitmap(dynPayload, 640)
                    } else null
                }
                val fallbackStaticBmp = remember { if (qrisFile.exists()) BitmapFactory.decodeFile(qrisFile.absolutePath) else null }
                val displayBmp = dynamicBmp ?: fallbackStaticBmp
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (displayBmp != null) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, JopPrimary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showLargeQris = true }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = androidx.compose.ui.res.painterResource(id = com.jebengokree.pos.R.drawable.jop_icon),
                                    contentDescription = "Logo Warung",
                                    modifier = Modifier.size(44.dp).clip(androidx.compose.foundation.shape.CircleShape)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(storeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text(storeAddr, style = MaterialTheme.typography.labelSmall, color = Color.DarkGray)
                                Text(storeWa, style = MaterialTheme.typography.labelSmall, color = Color.DarkGray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Image(
                                    bitmap = displayBmp.asImageBitmap(),
                                    contentDescription = "QRIS Warung",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(250.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    if (dynamicBmp != null) {
                                        "QRIS Dinamis • ${Formatters.formatRupiah(payAmountForQris)}"
                                    } else {
                                        "Scan QRIS $storeName"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = JopPrimary
                                )
                                Text(
                                    "Ketuk QRIS untuk memperbesar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (showLargeQris) {
                            androidx.compose.ui.window.Dialog(
                                onDismissRequest = { showLargeQris = false },
                                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                            ) {
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth(0.95f)
                                        .padding(16.dp)
                                        .clickable { showLargeQris = false }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Image(
                                            painter = androidx.compose.ui.res.painterResource(id = com.jebengokree.pos.R.drawable.jop_icon),
                                            contentDescription = "Logo Warung",
                                            modifier = Modifier.size(56.dp).clip(androidx.compose.foundation.shape.CircleShape)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(storeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.Black)
                                        Text(storeAddr, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                                        Text(storeWa, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Image(
                                            bitmap = displayBmp.asImageBitmap(),
                                            contentDescription = "QRIS Diperbesar",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            if (dynamicBmp != null) {
                                                "Total Bayar: ${Formatters.formatRupiah(payAmountForQris)}"
                                            } else {
                                                "Scan QRIS $storeName"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = JopPrimary
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        OutlinedButton(onClick = { showLargeQris = false }) {
                                            Text("Tutup")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            "Gambar QRIS belum diunggah. Upload di tab Pengaturan -> Akun & Setelan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(if (isCash) "Uang diterima" else "Nominal dibayar (bisa sebagian / split bill)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = cashReceivedText,
                onValueChange = { cashReceivedText = it.filter { ch -> ch.isDigit() } },
                prefix = { Text("Rp ") },
                visualTransformation = ThousandSeparatorTransformation,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (isCash) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickCashPill("Uang pas", cashReceived == remainingDue, Modifier.weight(1f)) { cashReceivedText = remainingDue.toString() }
                    QuickCashPill("Rp 30.000", cashReceived == 30_000L, Modifier.weight(1f)) { cashReceivedText = "30000" }
                    QuickCashPill("Rp 40.000", cashReceived == 40_000L, Modifier.weight(1f)) { cashReceivedText = "40000" }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickCashPill("Rp 50.000", cashReceived == 50_000L, Modifier.weight(1f)) { cashReceivedText = "50000" }
                    QuickCashPill("Rp 100.000", cashReceived == 100_000L, Modifier.weight(1f)) { cashReceivedText = "100000" }
                    Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Kembalian", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.formatRupiah(change), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (cashReceived in 1 until remainingDue) {
                OutlinedButton(
                    onClick = {
                        onPartialPay(selectedMethod, isCash, cashReceived, discount)
                        showPayDialog = false
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Catat Bayar Sebagian (${Formatters.formatRupiah(cashReceived)})", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Button(
                onClick = {
                    onPayAndClose(selectedMethod, isCash, if (cashReceived >= remainingDue) cashReceived else remainingDue, discount)
                    showPayDialog = false
                },
                enabled = !isCash || cashReceived >= remainingDue,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Selesaikan Pembayaran (Lunas)", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showKitchenPrintDialog) {
        val groupedItems = items.groupBy { it.productName to it.unitPrice }.map { (key, list) ->
            ReceiptItemLine(
                name = key.first,
                qty = list.sumOf { it.quantity },
                unitPrice = key.second,
                subtotal = list.sumOf { it.subtotal }
            )
        }
        BluetoothPrinterPickerPopup(
            receiptData = ReceiptData(
                orderNumber = session.orderNumber,
                title = if (session.orderType == "DINE_IN") "Makan di Tempat" else "Dibungkus",
                itemLines = groupedItems,
                total = session.total,
                paid = session.paidAmount,
                changeOrRemainingLabel = "",
                changeOrRemainingAmount = 0L,
                tableNumber = if (session.orderType == "DINE_IN") tableNumber else null,
                customerName = session.customerName.ifBlank { null }
            ),
            isReprint = true,
            isKitchenTicket = true,
            onPrintSuccess = { showKitchenPrintDialog = false },
            onDismiss = { showKitchenPrintDialog = false }
        )
    }

    if (showVoidDialog) {
        JopBottomSheetPopup(onDismiss = { showVoidDialog = false }) {
            Text("Batalkan / Void Pesanan?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Pesanan akan dibatalkan, meja dikosongkan, dan dicatat ke Audit Log.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = voidReason,
                onValueChange = { voidReason = it },
                label = { Text("Alasan Pembatalan *") },
                placeholder = { Text("Mis. Pelanggan batal / salah input") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showVoidDialog = false }, modifier = Modifier.weight(1f)) { Text("Tutup") }
                Button(
                    onClick = {
                        onVoidSession(voidReason.trim())
                        voidReason = ""
                        showVoidDialog = false
                    },
                    enabled = voidReason.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) { Text("Ya, Batalkan") }
            }
        }
    }

    variantProduct?.let { prod ->
        val isSeblak = prod.name.startsWith("Seblak", ignoreCase = true)
        var selectedFlavor by remember(prod.id) { mutableStateOf("Pedas Gurih") }
        var selectedLevel by remember(prod.id) { mutableStateOf(1) }
        var selectedDrinkTemp by remember(prod.id) { mutableStateOf("Es") }
        var selectedToppings by remember(prod.id) { mutableStateOf<Set<Long>>(emptySet()) }
        var extraNote by remember(prod.id) { mutableStateOf("") }

        val levelExtra = when (selectedLevel) {
            2 -> 1_000L
            3 -> 2_000L
            else -> 0L
        }

        JopBottomSheetPopup(onDismiss = { variantProduct = null }) {
            Text("Pilih Varian • ${prod.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            if (isSeblak) {
                Text("Pilihan Rasa", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Pedas Manis", "Pedas Gurih", "Goreng").forEach { flavor ->
                        QuickCashPill(flavor, selectedFlavor == flavor, Modifier.weight(1f)) { selectedFlavor = flavor }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Level Pedas", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickCashPill("Lvl 1 (+0)", selectedLevel == 1, Modifier.weight(1f)) { selectedLevel = 1 }
                    QuickCashPill("Lvl 2 (+1rb)", selectedLevel == 2, Modifier.weight(1f)) { selectedLevel = 2 }
                    QuickCashPill("Lvl 3 (+2rb)", selectedLevel == 3, Modifier.weight(1f)) { selectedLevel = 3 }
                }
                if (toppingProducts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Tambah Topping (Opsional)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        toppingProducts.chunked(2).forEach { rowToppings ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rowToppings.forEach { top ->
                                    val checked = selectedToppings.contains(top.id)
                                    QuickCashPill(
                                        label = "${if (checked) "✓ " else "+ "}${top.name} (${Formatters.formatRupiah(top.price)})",
                                        selected = checked,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        selectedToppings = if (checked) selectedToppings - top.id else selectedToppings + top.id
                                    }
                                }
                                if (rowToppings.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                Text("Penyajian", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickCashPill("Es / Dingin", selectedDrinkTemp == "Es", Modifier.weight(1f)) { selectedDrinkTemp = "Es" }
                    QuickCashPill("Panas / Hangat", selectedDrinkTemp == "Panas", Modifier.weight(1f)) { selectedDrinkTemp = "Panas" }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = extraNote,
                onValueChange = { extraNote = it },
                label = { Text("Catatan tambahan (opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    val variantLabel = if (isSeblak) {
                        val parts = mutableListOf(selectedFlavor, "Lvl $selectedLevel")
                        if (extraNote.isNotBlank()) parts.add(extraNote.trim())
                        "${prod.name} (${parts.joinToString(", ")})"
                    } else {
                        val parts = mutableListOf(selectedDrinkTemp)
                        if (extraNote.isNotBlank()) parts.add(extraNote.trim())
                        "${prod.name.replace("(Panas/Es)", "").trim()} (${parts.joinToString(", ")})"
                    }
                    onAddCustomProduct(prod, variantLabel, prod.price + if (isSeblak) levelExtra else 0L)
                    if (isSeblak) {
                        toppingProducts.filter { selectedToppings.contains(it.id) }.forEach { top ->
                            onAddCustomProduct(top, "Topping ${top.name}", top.price)
                        }
                    }
                    variantProduct = null
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                val totalAdded = prod.price + (if (isSeblak) levelExtra else 0L) +
                    toppingProducts.filter { selectedToppings.contains(it.id) }.sumOf { it.price }
                Text("Tambah ke Pesanan (${Formatters.formatRupiah(totalAdded)})", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProductThumb(photoPath: String?, sizeDp: Int = 64, fillSquare: Boolean = false) {
    val bmp = remember(photoPath) {
        photoPath?.let { path ->
            val file = File(path)
            if (file.exists()) {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, bounds)
                val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                val sample = if (maxDim > 320) (maxDim / 320).coerceAtLeast(2) else 1
                BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
            } else null
        }
    }
    val boxMod = if (fillSquare) {
        Modifier.fillMaxWidth().aspectRatio(1f)
    } else {
        Modifier.size(sizeDp.dp)
    }
    Box(
        modifier = boxMod
            .clip(RoundedCornerShape(10.dp))
            .background(JopPrimaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Foto Menu",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = JopPrimary, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun PaymentMethodTile(
    label: String,
    value: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) JopPrimaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) JopPrimary else JopOutline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) JopPrimary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

@Composable
private fun QuickCashPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) JopPrimaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) JopPrimary else JopOutline)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            maxLines = 1
        )
    }
}
