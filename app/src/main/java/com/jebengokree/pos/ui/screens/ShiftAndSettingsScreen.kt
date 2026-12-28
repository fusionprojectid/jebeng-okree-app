package com.jebengokree.pos.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.R
import com.jebengokree.pos.backup.BackupCrypto
import com.jebengokree.pos.data.local.AppDatabase
import com.jebengokree.pos.data.local.entity.AuditLogEntity
import com.jebengokree.pos.data.local.entity.CashShiftEntity
import com.jebengokree.pos.data.local.entity.UserEntity
import com.jebengokree.pos.domain.UserRole
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.jebengokree.pos.ui.components.BluetoothPrinterPickerPopup
import com.jebengokree.pos.ui.components.JopBottomSheetPopup
import com.jebengokree.pos.ui.components.ReceiptPreviewDialog
import com.jebengokree.pos.ui.components.StoreInfo
import com.jebengokree.pos.ui.components.blurWhen
import com.jebengokree.pos.ui.theme.JopOutline
import com.jebengokree.pos.ui.theme.JopPrimary
import com.jebengokree.pos.ui.theme.JopPrimaryContainer
import com.jebengokree.pos.util.QrisDynamicHelper
import com.jebengokree.pos.util.ReceiptData
import com.jebengokree.pos.util.ReceiptShareHelper

@Composable
fun ShiftAndSettingsScreen(
    userRole: UserRole,
    users: List<UserEntity>,
    auditLogs: List<AuditLogEntity> = emptyList(),
    openShift: CashShiftEntity?,
    cashSalesTotal: Long,
    nonCashSalesTotal: Long,
    expensesTotal: Long,
    onOpenShift: (Long) -> Unit,
    onCloseShift: (CashShiftEntity, Long) -> Unit,
    onAddExpense: (title: String, amount: Long) -> Unit,
    onChangePin: (targetUsername: String, newPin: String) -> Unit,
    onAddCashier: (displayName: String, username: String, pin: String) -> Unit,
    onEditCashier: (existing: UserEntity, newDisplayName: String, newPinOrBlank: String) -> Unit,
    onTestPrinter: () -> Unit,
    onOpenDrawerManual: () -> Unit,
    onStoreProfileUpdated: () -> Unit = {},
    diagnosticText: String
) {
    val isOwner = userRole == UserRole.OWNER
    var showReceiptPreview by remember { mutableStateOf(false) }
    var showTestPrintPicker by remember { mutableStateOf(false) }
    var showDrawerKickPicker by remember { mutableStateOf(false) }
    var showAuditLogPopup by remember { mutableStateOf(false) }
    var paperWidthMm by remember { mutableStateOf(58) }
    var pinTargetUser by remember { mutableStateOf<String?>(null) }
    var newPinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    var showAddCashierSheet by remember { mutableStateOf(false) }
    var editingCashier by remember { mutableStateOf<UserEntity?>(null) }
    var cashierNameInput by remember { mutableStateOf("") }
    var cashierUserInput by remember { mutableStateOf("") }
    var cashierPinInput by remember { mutableStateOf("") }
    var cashierError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val storePrefs = remember { context.getSharedPreferences("jop_store", android.content.Context.MODE_PRIVATE) }
    var storeName by remember { mutableStateOf(storePrefs.getString("store_name", "Warung Jebeng Okree") ?: "Warung Jebeng Okree") }
    var storeAddress by remember { mutableStateOf(storePrefs.getString("store_address", StoreInfo.ADDRESS) ?: StoreInfo.ADDRESS) }
    var storeWa by remember { mutableStateOf(storePrefs.getString("store_wa", StoreInfo.WHATSAPP) ?: StoreInfo.WHATSAPP) }
    var storeIg by remember { mutableStateOf(storePrefs.getString("store_ig", "") ?: "") }
    var storeFb by remember { mutableStateOf(storePrefs.getString("store_fb", "") ?: "") }
    var storeYt by remember { mutableStateOf(storePrefs.getString("store_yt", "") ?: "") }
    var storeTt by remember { mutableStateOf(storePrefs.getString("store_tt", "") ?: "") }
    var storeX by remember { mutableStateOf(storePrefs.getString("store_x", "") ?: "") }
    var storeWeb by remember { mutableStateOf(storePrefs.getString("store_web", "") ?: "") }
    var savedStoreName by remember { mutableStateOf(storeName) }
    var savedStoreAddress by remember { mutableStateOf(storeAddress) }
    var savedStoreWa by remember { mutableStateOf(storeWa) }
    var savedStoreIg by remember { mutableStateOf(storeIg) }
    var savedStoreFb by remember { mutableStateOf(storeFb) }
    var savedStoreYt by remember { mutableStateOf(storeYt) }
    var savedStoreTt by remember { mutableStateOf(storeTt) }
    var savedStoreX by remember { mutableStateOf(storeX) }
    var savedStoreWeb by remember { mutableStateOf(storeWeb) }
    var profileSavedMsg by remember { mutableStateOf<String?>(null) }
    var qrisPayload by remember { mutableStateOf(storePrefs.getString("qris_static_payload", null)) }
    var backupStatusMsg by remember { mutableStateOf<String?>(null) }

    val qrisFile = remember { File(context.filesDir, "store_qris.jpg") }
    var qrisVersion by remember { mutableStateOf(if (qrisFile.exists()) qrisFile.lastModified() else 0L) }

    val qrisPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(qrisFile).use { output -> input.copyTo(output) }
                }
                qrisVersion = System.currentTimeMillis()
            }
        }
    }

    val restorePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val encBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("File kosong")
                val plainBytes = BackupCrypto.decrypt(encBytes, "JebengOkreePOS2026")
                val header = plainBytes.take(15).toByteArray().toString(Charsets.UTF_8)
                require(header.startsWith("SQLite format 3")) { "Bukan file database valid" }
                val dbFile = context.getDatabasePath(AppDatabase.DATABASE_NAME)
                if (dbFile.exists()) {
                    dbFile.copyTo(File(dbFile.parentFile, "${AppDatabase.DATABASE_NAME}.bak"), overwrite = true)
                }
                dbFile.writeBytes(plainBytes)
                backupStatusMsg = "Restore berhasil! Silakan tutup dan buka ulang aplikasi."
            }.onFailure {
                backupStatusMsg = "Restore gagal: ${it.message ?: "File tidak valid"}"
            }
        }
    }

    val anyPopup = showReceiptPreview || pinTargetUser != null || showAddCashierSheet || editingCashier != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .blurWhen(anyPopup)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Akun & Setelan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        // 1. BACKUP (menggantikan POS Pro — khusus Pemilik)
        if (isOwner) {
            SectionLabel("BACKUP & CADANGAN")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JopOutline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(JopPrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, tint = JopPrimary)
                            }
                            Spacer(modifier = Modifier.size(12.dp))
                            Column {
                                Text("Backup Data Lokal & Drive", fontWeight = FontWeight.Bold)
                                Text("Ekspor terenkripsi & kirim ke Google Drive", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    val dbFile = context.getDatabasePath(AppDatabase.DATABASE_NAME)
                                    val backupDir = File(context.getExternalFilesDir(null), "backups").apply { mkdirs() }
                                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                    val dest = File(backupDir, "jop_backup_$stamp.jopbak")
                                    dest.writeBytes(BackupCrypto.encrypt(dbFile.readBytes(), "JebengOkreePOS2026"))
                                    backupStatusMsg = "Backup tersimpan: ${dest.name}"
                                }.onFailure { backupStatusMsg = "Backup gagal: ${it.message}" }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Backup .jopbak") }
                        OutlinedButton(
                            onClick = { restorePicker.launch("*/*") },
                            modifier = Modifier.weight(1f)
                        ) { Text("Restore .jopbak") }
                    }
                    if (backupStatusMsg != null) {
                        Text(backupStatusMsg!!, style = MaterialTheme.typography.bodySmall, color = JopPrimary)
                    }
                    OutlinedButton(
                        onClick = {
                            val csv = "Kategori,Nominal\nPenjualan Tunai,$cashSalesTotal\nPenjualan Non-Tunai,$nonCashSalesTotal\nPengeluaran,$expensesTotal\n"
                            ReceiptShareHelper.exportCsvAndShare(context, "Backup_Laporan_JOP.csv", csv)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Ekspor Laporan Excel (CSV)") }
                }
            }

            // PEMBAYARAN QRIS (Upload Gambar QRIS Warung -> otomatis QRIS Dinamis)
            SectionLabel("PEMBAYARAN QRIS WARUNG")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JopOutline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val qrisBmp = remember(qrisVersion) {
                        if (qrisFile.exists()) {
                            val bmp = BitmapFactory.decodeFile(qrisFile.absolutePath)
                            if (bmp != null && qrisPayload.isNullOrBlank()) {
                                val decoded = QrisDynamicHelper.decodeQrFromBitmap(bmp)
                                if (!decoded.isNullOrBlank()) {
                                    storePrefs.edit().putString("qris_static_payload", decoded).apply()
                                    qrisPayload = decoded
                                }
                            }
                            bmp
                        } else null
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (qrisBmp != null) {
                            Image(
                                bitmap = qrisBmp.asImageBitmap(),
                                contentDescription = "QRIS Warung",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("QRIS Utama Warung", fontWeight = FontWeight.Bold)
                            Text(
                                if (!qrisPayload.isNullOrBlank()) "✓ QRIS Dinamis aktif (nominal bayar otomatis terisi)" else "Tampil otomatis saat kasir memilih bayar QRIS.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (!qrisPayload.isNullOrBlank()) JopPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                qrisPayload = null
                                storePrefs.edit().remove("qris_static_payload").apply()
                                qrisPicker.launch("image/*")
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (qrisBmp == null) "Upload Gambar QRIS" else "Ganti QRIS") }
                        if (qrisBmp != null) {
                            OutlinedButton(
                                onClick = {
                                    if (qrisFile.exists()) qrisFile.delete()
                                    storePrefs.edit().remove("qris_static_payload").apply()
                                    qrisPayload = null
                                    qrisVersion = System.currentTimeMillis()
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Hapus QRIS", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { showAuditLogPopup = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Lihat Riwayat Audit Log (${auditLogs.size})") }
                }
            }
        }

        // 2. PROFIL WARUNG (hanya Pemilik yang bisa edit)
        SectionLabel("PROFIL WARUNG")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, JopOutline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.jop_header_icon),
                        contentDescription = "Logo Warung",
                        modifier = Modifier.size(52.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.size(12.dp))
                    Column {
                        Text("Logo Warung", fontWeight = FontWeight.Bold)
                        Text("Tampil di login, dashboard & nota", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedTextField(value = storeName, onValueChange = { if (isOwner) { storeName = it; profileSavedMsg = null } }, label = { Text("Nama Warung") }, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words), enabled = isOwner, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = storeAddress, onValueChange = { if (isOwner) { storeAddress = it; profileSavedMsg = null } }, label = { Text("Alamat Warung") }, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words), enabled = isOwner, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = storeWa, onValueChange = { if (isOwner) { storeWa = it; profileSavedMsg = null } }, label = { Text("WhatsApp Warung") }, enabled = isOwner, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = storeIg, onValueChange = { if (isOwner) { storeIg = it; profileSavedMsg = null } }, label = { Text("Instagram (Opsional)") }, placeholder = { Text("Mis. @warungjebengokree") }, enabled = isOwner, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = storeFb, onValueChange = { if (isOwner) { storeFb = it; profileSavedMsg = null } }, label = { Text("Facebook (Opsional)") }, placeholder = { Text("Mis. Warung Jebeng Okree") }, enabled = isOwner, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = storeYt, onValueChange = { if (isOwner) { storeYt = it; profileSavedMsg = null } }, label = { Text("YouTube (Opsional)") }, placeholder = { Text("Mis. @WarungJebengOkree") }, enabled = isOwner, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = storeTt, onValueChange = { if (isOwner) { storeTt = it; profileSavedMsg = null } }, label = { Text("TikTok (Opsional)") }, placeholder = { Text("Mis. @warungjebengokree") }, enabled = isOwner, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = storeX, onValueChange = { if (isOwner) { storeX = it; profileSavedMsg = null } }, label = { Text("X / Twitter (Opsional)") }, placeholder = { Text("Mis. @jebengokree") }, enabled = isOwner, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = storeWeb, onValueChange = { if (isOwner) { storeWeb = it; profileSavedMsg = null } }, label = { Text("Website / Lainnya (Opsional)") }, placeholder = { Text("Mis. jebengokree.com") }, enabled = isOwner, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (isOwner) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                storeName = savedStoreName
                                storeAddress = savedStoreAddress
                                storeWa = savedStoreWa
                                storeIg = savedStoreIg
                                storeFb = savedStoreFb
                                storeYt = savedStoreYt
                                storeTt = savedStoreTt
                                storeX = savedStoreX
                                storeWeb = savedStoreWeb
                                profileSavedMsg = "Perubahan dibatalkan"
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Batal") }
                        Button(
                            onClick = {
                                storePrefs.edit()
                                    .putString("store_name", storeName.trim())
                                    .putString("store_address", storeAddress.trim())
                                    .putString("store_wa", storeWa.trim())
                                    .putString("store_ig", storeIg.trim())
                                    .putString("store_fb", storeFb.trim())
                                    .putString("store_yt", storeYt.trim())
                                    .putString("store_tt", storeTt.trim())
                                    .putString("store_x", storeX.trim())
                                    .putString("store_web", storeWeb.trim())
                                    .apply()
                                savedStoreName = storeName.trim()
                                savedStoreAddress = storeAddress.trim()
                                savedStoreWa = storeWa.trim()
                                savedStoreIg = storeIg.trim()
                                savedStoreFb = storeFb.trim()
                                savedStoreYt = storeYt.trim()
                                savedStoreTt = storeTt.trim()
                                savedStoreX = storeX.trim()
                                savedStoreWeb = storeWeb.trim()
                                profileSavedMsg = "Profil warung disimpan"
                                onStoreProfileUpdated()
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Simpan") }
                    }
                }
                if (profileSavedMsg != null) {
                    Text(profileSavedMsg!!, style = MaterialTheme.typography.bodySmall, color = JopPrimary)
                }
            }
        }

        // 3. KEAMANAN & GANTI PIN (hanya Pemilik)
        if (isOwner) {
            SectionLabel("KEAMANAN & GANTI PIN (6 DIGIT)")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JopOutline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = JopPrimary)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Kelola PIN Pengguna", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { pinTargetUser = "admin"; newPinInput = ""; pinError = null },
                            modifier = Modifier.weight(1f)
                        ) { Text("Ganti PIN Pemilik") }
                        OutlinedButton(
                            onClick = { pinTargetUser = "kasir"; newPinInput = ""; pinError = null },
                            modifier = Modifier.weight(1f)
                        ) { Text("Ganti PIN Kasir") }
                    }
                    Button(
                        onClick = {
                            cashierNameInput = ""
                            cashierUserInput = ""
                            cashierPinInput = ""
                            cashierError = null
                            showAddCashierSheet = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("+ Tambah Kasir Baru") }
                    users.filter { it.role == "CASHIER" }.forEach { c ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("• ${c.displayName} (${c.username})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedButton(onClick = {
                                editingCashier = c
                                cashierNameInput = c.displayName
                                cashierPinInput = ""
                                cashierError = null
                            }) { Text("Edit") }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { showAuditLogPopup = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Lihat Riwayat Audit Log (${auditLogs.size})") }
                }
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Akun Kasir: Pengaturan Backup, Profil Warung, Ganti PIN, dan Buka Laci Manual dibatasi hanya untuk Pemilik.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // 4. PRINTER & LACI RJ11
        SectionLabel("PRINTER THERMAL & LACI")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, JopOutline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Print, contentDescription = null, tint = JopPrimary)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Printer PS8B26090046 (ESC/POS)", fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (paperWidthMm == 58) {
                        Button(onClick = { paperWidthMm = 58 }, modifier = Modifier.weight(1f)) { Text("58mm") }
                        OutlinedButton(onClick = { paperWidthMm = 80 }, modifier = Modifier.weight(1f)) { Text("80mm") }
                    } else {
                        OutlinedButton(onClick = { paperWidthMm = 58 }, modifier = Modifier.weight(1f)) { Text("58mm") }
                        Button(onClick = { paperWidthMm = 80 }, modifier = Modifier.weight(1f)) { Text("80mm") }
                    }
                }
                OutlinedButton(onClick = { showTestPrintPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Test Print Struk ($paperWidthMm mm)")
                }
                OutlinedButton(onClick = { showReceiptPreview = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Preview Nota / PDF / WhatsApp")
                }
                if (isOwner) {
                    Button(onClick = { showDrawerKickPicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Buka Laci Manual (RJ11)")
                    }
                }
            }
        }

        Text(
            diagnosticText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            "Create with ❤️ by AI (Angga-Indra)",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }

    if (pinTargetUser != null) {
        val target = pinTargetUser!!
        JopBottomSheetPopup(onDismiss = { pinTargetUser = null }) {
            Text("Ganti PIN ${if (target == "admin") "Admin" else "Kasir"}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = newPinInput,
                onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) { newPinInput = it; pinError = null } },
                label = { Text("PIN Baru (6 angka)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (pinError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(pinError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    if (newPinInput.length != 6) {
                        pinError = "PIN harus tepat 6 angka"
                    } else {
                        onChangePin(target, newPinInput)
                        pinTargetUser = null
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Simpan PIN Baru", fontWeight = FontWeight.Bold) }
        }
    }

    if (showAddCashierSheet) {
        JopBottomSheetPopup(onDismiss = { showAddCashierSheet = false }) {
            Text("Tambah Kasir Baru", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(value = cashierNameInput, onValueChange = { cashierNameInput = it; cashierError = null }, label = { Text("Nama Kasir (mis. Angga)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = cashierUserInput, onValueChange = { cashierUserInput = it; cashierError = null }, label = { Text("Username (mis. angga)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = cashierPinInput,
                onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) { cashierPinInput = it; cashierError = null } },
                label = { Text("PIN 6 Angka") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (cashierError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(cashierError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    if (cashierNameInput.isBlank() || cashierUserInput.isBlank() || cashierPinInput.length != 6) {
                        cashierError = "Nama, username, dan PIN 6 angka wajib diisi"
                    } else {
                        onAddCashier(cashierNameInput, cashierUserInput, cashierPinInput)
                        showAddCashierSheet = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Simpan Kasir", fontWeight = FontWeight.Bold) }
        }
    }

    if (editingCashier != null) {
        val target = editingCashier!!
        JopBottomSheetPopup(onDismiss = { editingCashier = null }) {
            Text("Edit Kasir • ${target.username}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(value = cashierNameInput, onValueChange = { cashierNameInput = it; cashierError = null }, label = { Text("Nama Kasir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = cashierPinInput,
                onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) { cashierPinInput = it; cashierError = null } },
                label = { Text("PIN Baru 6 Angka (kosongkan jika tetap)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (cashierError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(cashierError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    if (cashierNameInput.isBlank()) {
                        cashierError = "Nama kasir wajib diisi"
                    } else if (cashierPinInput.isNotEmpty() && cashierPinInput.length != 6) {
                        cashierError = "PIN baru harus tepat 6 angka"
                    } else {
                        onEditCashier(target, cashierNameInput, cashierPinInput)
                        editingCashier = null
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Simpan Perubahan", fontWeight = FontWeight.Bold) }
        }
    }

    if (showReceiptPreview) {
        ReceiptPreviewDialog(
            data = ReceiptData(
                orderNumber = "JOS-CONTOH-001",
                title = "Nota Contoh",
                lines = listOf(
                    "2x Ayam Goreng" to "Rp 30.000",
                    "2x Nasi Putih" to "Rp 10.000"
                ),
                total = 40_000L,
                paid = 50_000L,
                changeOrRemainingLabel = "Kembalian",
                changeOrRemainingAmount = 10_000L
            ),
            onPrintThermal = onTestPrinter,
            onDismiss = { showReceiptPreview = false }
        )
    }

    if (showTestPrintPicker) {
        BluetoothPrinterPickerPopup(
            receiptData = ReceiptData(
                orderNumber = "TEST-PRINT",
                title = "Tes Cetak ($paperWidthMm mm)",
                lines = listOf(
                    "Nasi Betutu x1" to "Rp 20.000",
                    "Es Teh x1" to "Rp 4.000"
                ),
                total = 24_000L,
                paid = 25_000L,
                changeOrRemainingLabel = "Kembalian",
                changeOrRemainingAmount = 1_000L
            ),
            isReprint = true,
            onPrintSuccess = {
                onTestPrinter()
                showTestPrintPicker = false
            },
            onDismiss = { showTestPrintPicker = false }
        )
    }

    if (showDrawerKickPicker) {
        BluetoothPrinterPickerPopup(
            receiptData = ReceiptData(
                orderNumber = "DRAWER-MANUAL",
                title = "Buka Laci Manual",
                total = 0L,
                paid = 0L,
                changeOrRemainingLabel = "",
                changeOrRemainingAmount = 0L
            ),
            isDrawerKickOnly = true,
            onPrintSuccess = {
                onOpenDrawerManual()
                showDrawerKickPicker = false
            },
            onDismiss = { showDrawerKickPicker = false }
        )
    }

    if (showAuditLogPopup) {
        val logFmt = remember { SimpleDateFormat("dd/MM/yy HH:mm", Locale("id", "ID")) }
        JopBottomSheetPopup(onDismiss = { showAuditLogPopup = false }) {
            Text("Riwayat Audit Log (Pemilik)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Catatan permanen aktivitas sensitif (login, void, pindah meja, buka laci, bayar sebagian).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (auditLogs.isEmpty()) {
                Text("Belum ada catatan audit log.", style = MaterialTheme.typography.bodySmall)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    auditLogs.take(50).forEach { log ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(log.action, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = JopPrimary)
                                    Text(logFmt.format(Date(log.createdAt)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Akun: ${log.username}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                Text(log.details, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = { showAuditLogPopup = false }, modifier = Modifier.fillMaxWidth()) {
                Text("Tutup")
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Bold
    )
}
