package com.jebengokree.pos.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.data.local.entity.CategoryEntity
import com.jebengokree.pos.data.local.entity.ProductEntity
import com.jebengokree.pos.ui.components.EmptyState
import com.jebengokree.pos.ui.components.JopBottomSheetPopup
import com.jebengokree.pos.ui.components.MenuIllustrationThumb
import com.jebengokree.pos.ui.components.blurWhen
import com.jebengokree.pos.ui.theme.JopOutline
import com.jebengokree.pos.ui.theme.JopPrimary
import com.jebengokree.pos.ui.theme.JopPrimaryContainer
import com.jebengokree.pos.ui.theme.JopStatusWaitingPaymentText
import com.jebengokree.pos.util.Formatters
import com.jebengokree.pos.util.ReceiptShareHelper
import com.jebengokree.pos.util.ThousandSeparatorTransformation
import java.io.File
import java.io.FileOutputStream

@Composable
fun ProductsAndStockScreen(
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    onAddCategory: (String) -> Unit,
    onUpdateCategory: (CategoryEntity, String) -> Unit = { _, _ -> },
    onDeleteCategory: (CategoryEntity) -> Unit = {},
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onAdjustStock: (ProductEntity, Int) -> Unit
) {
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var isFormOpen by remember { mutableStateOf(false) }
    var showImportExportDialog by remember { mutableStateOf(false) }
    var showAddCategorySheet by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current

    if (isFormOpen) {
        ProductFormScreen(
            initial = editingProduct,
            categories = categories,
            onAddCategory = onAddCategory,
            onBack = { isFormOpen = false; editingProduct = null },
            onSave = { product ->
                onSaveProduct(product)
                isFormOpen = false
                editingProduct = null
            },
            onDelete = { product ->
                onDeleteProduct(product)
                isFormOpen = false
                editingProduct = null
            }
        )
        return
    }

    val uiPrefs = remember { context.getSharedPreferences("jop_ui_prefs", android.content.Context.MODE_PRIVATE) }
    var isGridView by remember { mutableStateOf(uiPrefs.getBoolean("products_grid_view", false)) }
    var sortMode by remember { mutableStateOf(uiPrefs.getInt("products_sort_mode", 0)) } // 0=A-Z, 1=Z-A, 2=Termurah, 3=Termahal
    var productPendingDelete by remember { mutableStateOf<ProductEntity?>(null) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var editCategoryName by remember { mutableStateOf("") }

    val filtered = remember(products, searchQuery, selectedCategoryId, sortMode) {
        val base = products.filter { p ->
            val matchCat = selectedCategoryId == null || p.categoryId == selectedCategoryId
            val matchQuery = searchQuery.isBlank() ||
                p.name.contains(searchQuery.trim(), ignoreCase = true) ||
                (p.sku?.contains(searchQuery.trim(), ignoreCase = true) == true)
            matchCat && matchQuery
        }
        when (sortMode) {
            1 -> base.sortedByDescending { it.name.lowercase() }
            2 -> base.sortedBy { it.price }
            3 -> base.sortedByDescending { it.price }
            else -> base.sortedBy { it.name.lowercase() }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingProduct = null; isFormOpen = true },
                containerColor = JopPrimary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Produk", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${products.size} item", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { newCategoryName = ""; editingCategory = null; showAddCategorySheet = true }) {
                        Text("Kategori")
                    }
                    OutlinedButton(onClick = { showImportExportDialog = true }) {
                        Icon(Icons.Default.Description, contentDescription = "Ekspor", modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    if (selectedCategoryId == null) {
                        Button(onClick = { selectedCategoryId = null }) { Text("Semua") }
                    } else {
                        OutlinedButton(onClick = { selectedCategoryId = null }) { Text("Semua") }
                    }
                }
                items(categories, key = { it.id }) { cat ->
                    if (selectedCategoryId == cat.id) {
                        Button(onClick = { selectedCategoryId = cat.id }) { Text(cat.name) }
                    } else {
                        OutlinedButton(onClick = { selectedCategoryId = cat.id }) { Text(cat.name) }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari produk / SKU / barcode") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("A–Z", "Z–A", "Termurah", "Termahal").forEachIndexed { idx, label ->
                        val selected = sortMode == idx
                        Surface(
                            modifier = Modifier.clickable {
                                sortMode = idx
                                uiPrefs.edit().putInt("products_sort_mode", idx).apply()
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) JopPrimary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (selected) JopPrimary else JopOutline)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = {
                    isGridView = !isGridView
                    uiPrefs.edit().putBoolean("products_grid_view", isGridView).apply()
                }) {
                    Icon(
                        imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                        contentDescription = "Ubah Tampilan",
                        tint = JopPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (filtered.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Inventory2,
                    title = "Belum Ada Produk",
                    subtitle = "Ketuk tombol + di kanan bawah untuk menambah menu warung."
                )
            } else if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gridItems(filtered, key = { it.id }) { p ->
                        val lowStock = p.stock <= p.minStock
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                editingProduct = p
                                isFormOpen = true
                            },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, JopOutline),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    MenuIllustrationThumb(p.name, p.photoPath, fillSquare = true)
                                    IconButton(
                                        onClick = { productPendingDelete = p },
                                        modifier = Modifier.align(Alignment.TopEnd).size(28.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(p.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(Formatters.formatRupiah(p.price), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = JopPrimary)
                                Text(
                                    "Stok: ${p.stock}" + if (lowStock) " • MENIPIS" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (lowStock) JopStatusWaitingPaymentText else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { p ->
                        val lowStock = p.stock <= p.minStock
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                editingProduct = p
                                isFormOpen = true
                            },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, JopOutline),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    MenuIllustrationThumb(p.name, p.photoPath, sizeDp = 46)
                                    Spacer(modifier = Modifier.size(10.dp))
                                    Column {
                                        Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text(
                                            "Stok: ${p.stock}" + if (lowStock) " • MENIPIS" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (lowStock) JopStatusWaitingPaymentText else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        Formatters.formatRupiah(p.price),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = JopPrimary
                                    )
                                    IconButton(
                                        onClick = { productPendingDelete = p },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus ${p.name}", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    productPendingDelete?.let { target ->
        JopBottomSheetPopup(onDismiss = { productPendingDelete = null }) {
            Text("Hapus Menu?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Yakin ingin menghapus menu \"${target.name}\"? Riwayat transaksi lama tetap aman.", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { productPendingDelete = null }, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        onDeleteProduct(target)
                        productPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) { Text("Hapus") }
            }
        }
    }

    if (showAddCategorySheet) {
        JopBottomSheetPopup(onDismiss = { showAddCategorySheet = false; editingCategory = null }) {
            Text("Kelola Kategori Menu", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            if (editingCategory != null) {
                Text("Edit Kategori: ${editingCategory!!.name}", style = MaterialTheme.typography.labelMedium, color = JopPrimary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = editCategoryName,
                    onValueChange = { editCategoryName = it },
                    label = { Text("Nama Kategori Baru") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { editingCategory = null }, modifier = Modifier.weight(1f)) { Text("Batal") }
                    Button(
                        onClick = {
                            if (editCategoryName.isNotBlank()) {
                                onUpdateCategory(editingCategory!!, editCategoryName.trim())
                                editingCategory = null
                            }
                        },
                        enabled = editCategoryName.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) { Text("Simpan") }
                }
            } else {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("Tambah Kategori Baru") },
                    placeholder = { Text("Mis. Makanan / Minuman") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (newCategoryName.isNotBlank()) {
                            onAddCategory(newCategoryName.trim())
                            newCategoryName = ""
                        }
                    },
                    enabled = newCategoryName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("+ Tambah Kategori") }
            }
            if (categories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Daftar Kategori (${categories.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cat.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Row {
                                IconButton(
                                    onClick = {
                                        editingCategory = cat
                                        editCategoryName = cat.name
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit ${cat.name}", tint = JopPrimary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        if (selectedCategoryId == cat.id) selectedCategoryId = null
                                        onDeleteCategory(cat)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus ${cat.name}", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showImportExportDialog) {
        AlertDialog(
            onDismissRequest = { showImportExportDialog = false },
            title = { Text("Impor / Ekspor Produk") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${products.size} produk akan diekspor beserta SKU dan stoknya.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(
                        onClick = {
                            val header = "nama,sku,harga_jual,stok,aktif\n"
                            val rows = products.joinToString("\n") { "${it.name},${it.sku.orEmpty()},${it.price},${it.stock},${it.isActive}" }
                            ReceiptShareHelper.exportCsvAndShare(context, "Produk_JebengOkreePOS.csv", header + rows)
                            showImportExportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Ekspor CSV / Excel") }
                }
            },
            confirmButton = { TextButton(onClick = { showImportExportDialog = false }) { Text("Tutup") } }
        )
    }
}

@Composable
private fun ProductFormScreen(
    initial: ProductEntity?,
    categories: List<CategoryEntity>,
    onAddCategory: (String) -> Unit,
    onBack: () -> Unit,
    onSave: (ProductEntity) -> Unit,
    onDelete: (ProductEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var selectedCatId by remember { mutableStateOf(initial?.categoryId ?: (categories.firstOrNull()?.id ?: 1L)) }
    var showAddCatInForm by remember { mutableStateOf(false) }
    var newCatText by remember { mutableStateOf("") }
    var sellPriceText by remember { mutableStateOf(initial?.price?.toString() ?: "") }
    var costPriceText by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf(initial?.sku ?: "") }
    var barcode by remember { mutableStateOf("") }
    var trackStock by remember { mutableStateOf(true) }
    var stockText by remember { mutableStateOf((initial?.stock ?: 10).toString()) }
    var isActive by remember { mutableStateOf(initial?.isActive ?: true) }
    var photoPath by remember { mutableStateOf(initial?.photoPath) }
    val context = LocalContext.current

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val dir = File(context.filesDir, "product_photos").apply { mkdirs() }
                val dest = File(dir, "prod_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                photoPath = dest.absolutePath
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Text(
                    if (initial == null) "Tambah Produk" else "Edit Produk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            if (initial != null) {
                IconButton(onClick = { onDelete(initial) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Area Foto Produk (aktif pilih dari galeri)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val previewBmp = remember(photoPath) {
                photoPath?.let { path -> if (File(path).exists()) BitmapFactory.decodeFile(path) else null }
            }
            Box(
                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)).background(JopPrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (previewBmp != null) {
                    Image(
                        bitmap = previewBmp.asImageBitmap(),
                        contentDescription = "Foto Produk",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.Image, contentDescription = "Foto", tint = JopPrimary, modifier = Modifier.size(32.dp))
                }
            }
            Column {
                OutlinedButton(onClick = { photoPicker.launch("image/*") }) {
                    Text(if (photoPath == null) "Tambah Foto" else "Ganti Foto")
                }
                Text("JPG/PNG dari galeri HP.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nama Produk *") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Pilih atau Tambah Kategori
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Kategori", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = { newCatText = ""; showAddCatInForm = true }) { Text("+ Tambah Kategori") }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories, key = { it.id }) { cat ->
                if (selectedCatId == cat.id) {
                    Button(onClick = { selectedCatId = cat.id }) { Text(cat.name) }
                } else {
                    OutlinedButton(onClick = { selectedCatId = cat.id }) { Text(cat.name) }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = sellPriceText,
                onValueChange = { sellPriceText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Harga Jual (Rp)") },
                visualTransformation = ThousandSeparatorTransformation,
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = costPriceText,
                onValueChange = { costPriceText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Harga Modal (Rp)") },
                visualTransformation = ThousandSeparatorTransformation,
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = barcode, onValueChange = { barcode = it }, label = { Text("Barcode (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

        // Kartu Lacak Stok
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, JopOutline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Lacak Stok", fontWeight = FontWeight.SemiBold)
                        Text("Kurangi stok tiap penjualan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = trackStock, onCheckedChange = { trackStock = it })
                }
                if (trackStock) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it },
                        label = { Text("Jumlah Stok") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Kartu Produk Aktif
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, JopOutline)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Produk Aktif", fontWeight = FontWeight.SemiBold)
                    Text("Tampil di layar kasir", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }
        }

        Button(
            onClick = {
                if (name.isNotBlank()) {
                    val saved = (initial ?: ProductEntity(categoryId = selectedCatId, name = name.trim(), price = 0L)).copy(
                        categoryId = selectedCatId,
                        name = name.trim(),
                        price = sellPriceText.toLongOrNull() ?: 0L,
                        stock = stockText.toIntOrNull() ?: 0,
                        sku = sku.ifBlank { null },
                        photoPath = photoPath,
                        isActive = isActive
                    )
                    onSave(saved)
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (initial == null) "Simpan Produk" else "Simpan Perubahan", fontWeight = FontWeight.Bold)
        }
    }

    if (showAddCatInForm) {
        JopBottomSheetPopup(onDismiss = { showAddCatInForm = false }) {
            Text("Tambah Kategori Baru", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(value = newCatText, onValueChange = { newCatText = it }, label = { Text("Nama Kategori") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    if (newCatText.isNotBlank()) {
                        onAddCategory(newCatText.trim())
                        showAddCatInForm = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Simpan Kategori", fontWeight = FontWeight.Bold) }
        }
    }
}
