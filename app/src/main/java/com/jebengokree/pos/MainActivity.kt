package com.jebengokree.pos

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.jebengokree.pos.util.BlurBitmapHelper
import com.jebengokree.pos.ui.components.JopBottomSheetPopup
import com.jebengokree.pos.ui.components.StoreInfo
import com.jebengokree.pos.ui.components.blurWhen
import com.jebengokree.pos.ui.theme.BungeeFontFamily
import com.jebengokree.pos.ui.theme.JopBackground
import com.jebengokree.pos.ui.theme.JopPrimary
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.jebengokree.pos.ui.theme.JebengOkreeTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.data.local.AppDatabase
import com.jebengokree.pos.data.local.DefaultMenuSeeder
import com.jebengokree.pos.data.local.entity.CashShiftEntity
import com.jebengokree.pos.data.local.entity.CategoryEntity
import com.jebengokree.pos.data.local.entity.ExpenseEntity
import com.jebengokree.pos.data.local.entity.PaymentEntity
import com.jebengokree.pos.data.local.entity.ProductEntity
import com.jebengokree.pos.data.local.entity.StockHistoryEntity
import com.jebengokree.pos.data.local.entity.TableEntity
import com.jebengokree.pos.data.local.entity.UserEntity
import com.jebengokree.pos.data.repository.AuthRepository
import com.jebengokree.pos.data.repository.LoginResult
import com.jebengokree.pos.data.repository.OrderRepository
import com.jebengokree.pos.domain.PaymentAndShiftCalculator
import com.jebengokree.pos.domain.SensitiveAction
import com.jebengokree.pos.domain.UserRole
import com.jebengokree.pos.ui.components.PinPad
import com.jebengokree.pos.ui.components.StoreHeader
import com.jebengokree.pos.ui.screens.CashierShiftScreen
import com.jebengokree.pos.ui.screens.CateringScreen
import com.jebengokree.pos.ui.screens.DashboardScreen
import com.jebengokree.pos.ui.screens.HistoryAndCashflowScreen
import com.jebengokree.pos.ui.screens.HomeMenuDestination
import com.jebengokree.pos.ui.screens.PosOrderScreen
import com.jebengokree.pos.ui.screens.ProductsAndStockScreen
import com.jebengokree.pos.ui.screens.ReportsScreen
import com.jebengokree.pos.ui.screens.ShiftAndSettingsScreen
import com.jebengokree.pos.ui.screens.TablesGridScreen
import com.jebengokree.pos.ui.screens.TransactionSuccessScreen
import com.jebengokree.pos.ui.screens.UserGuideScreen
import com.jebengokree.pos.util.Formatters
import com.jebengokree.pos.util.ReceiptData
import com.jebengokree.pos.util.ReceiptItemLine
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = (application as JebengOkreeApp).database
        val authRepo = AuthRepository(db.userDao(), db.auditLogDao())
        val orderRepo = OrderRepository(db.tableDao(), db.customerDao(), db.orderSessionDao(), db.auditLogDao())

        setContent {
            JebengOkreeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AuthGateScreen(authRepo, orderRepo, db)
                }
            }
        }
    }
}

@Composable
fun AuthGateScreen(
    authRepo: AuthRepository,
    orderRepo: OrderRepository,
    db: AppDatabase
) {
    val allUsers by db.userDao().observeAll().collectAsState(initial = emptyList())
    val ctx = LocalContext.current
    val sessionPrefs = remember { ctx.getSharedPreferences("jop_session", Context.MODE_PRIVATE) }
    val sessionTimeoutMs = 30L * 60L * 1000L // 30 menit

    var loggedInUserId by rememberSaveable {
        val savedId = sessionPrefs.getLong("user_id", -1L)
        val lastActive = sessionPrefs.getLong("last_active_ms", 0L)
        val valid = savedId != -1L && (System.currentTimeMillis() - lastActive) < sessionTimeoutMs
        mutableStateOf(if (valid) savedId else null)
    }
    val currentUser = allUsers.firstOrNull { it.id == loggedInUserId }
    var username by rememberSaveable { mutableStateOf("") }
    var pin by rememberSaveable { mutableStateOf("") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        authRepo.ensureDefaultUsersSeeded()
        orderRepo.ensureDefaultTablesSeeded()
        DefaultMenuSeeder.seedIfNeeded(db)
    }

    if (currentUser == null) {
        val blurredBg = remember { BlurBitmapHelper.loadBlurredLogo(ctx, R.drawable.jop_icon) }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscape = maxWidth > maxHeight
            // Latar belakang logo besar yang benar-benar blur di semua versi Android (termasuk Android 11)
            if (blurredBg != null) {
                Image(
                    bitmap = blurredBg.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.22f,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(modifier = Modifier.fillMaxSize().background(JopBackground.copy(alpha = 0.55f)))

            if (allUsers.isEmpty()) {
                // Setup Wizard saat pertama kali install (belum ada akun di database)
                var setupStoreName by rememberSaveable { mutableStateOf("Warung Jebeng Okree") }
                var setupStoreAddr by rememberSaveable { mutableStateOf("") }
                var setupStoreWa by rememberSaveable { mutableStateOf("") }
                var setupDisplayName by rememberSaveable { mutableStateOf("") }
                var setupUsername by rememberSaveable { mutableStateOf("") }
                var setupPin by rememberSaveable { mutableStateOf("") }
                var setupPinConfirm by rememberSaveable { mutableStateOf("") }
                var setupErr by remember { mutableStateOf<String?>(null) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StoreHeader(logoSize = 110.dp, largeText = false)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Setup Awal Aplikasi JOS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Lengkapi data warung dan buat akun Admin pertama Anda.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = setupStoreName,
                        onValueChange = { setupStoreName = it; setupErr = null },
                        label = { Text("Nama Warung") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = setupStoreAddr,
                        onValueChange = { setupStoreAddr = it; setupErr = null },
                        label = { Text("Alamat Warung") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = setupStoreWa,
                        onValueChange = { setupStoreWa = it; setupErr = null },
                        label = { Text("Nomor WhatsApp Warung") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = setupDisplayName,
                        onValueChange = { setupDisplayName = it; setupErr = null },
                        label = { Text("Nama Lengkap Admin") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = setupUsername,
                        onValueChange = { setupUsername = it.filter { c -> !c.isWhitespace() }; setupErr = null },
                        label = { Text("Username Admin") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = setupPin,
                        onValueChange = { setupPin = it.filter(Char::isDigit).take(6); setupErr = null },
                        label = { Text("PIN Admin (6 Digit Angka)") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = setupPinConfirm,
                        onValueChange = { setupPinConfirm = it.filter(Char::isDigit).take(6); setupErr = null },
                        label = { Text("Konfirmasi PIN (6 Digit Angka)") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (setupErr != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(setupErr!!, color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (setupPin != setupPinConfirm) {
                                setupErr = "Konfirmasi PIN tidak sama"
                                return@Button
                            }
                            if (setupStoreName.isBlank()) {
                                setupErr = "Nama warung wajib diisi"
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                ctx.getSharedPreferences("jop_store", android.content.Context.MODE_PRIVATE).edit()
                                    .putString("store_name", setupStoreName.trim())
                                    .apply {
                                        if (setupStoreAddr.isNotBlank()) putString("store_address", setupStoreAddr.trim())
                                        if (setupStoreWa.isNotBlank()) putString("store_wa", setupStoreWa.trim())
                                    }
                                    .apply()
                                when (val res = authRepo.createInitialOwner(setupDisplayName, setupUsername, setupPin)) {
                                    is LoginResult.Success -> {
                                        loggedInUserId = res.user.id
                                        sessionPrefs.edit()
                                            .putLong("user_id", res.user.id)
                                            .putLong("last_active_ms", System.currentTimeMillis())
                                            .apply()
                                        setupErr = null
                                    }
                                    is LoginResult.ValidationError -> setupErr = res.message
                                    is LoginResult.InvalidCredentials -> setupErr = res.message
                                    is LoginResult.Error -> setupErr = res.message
                                }
                                isLoading = false
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(if (isLoading) "Menyimpan..." else "Simpan & Mulai Aplikasi")
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("v2.14.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Create with ❤️ by AI (Angga-Indra)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
            val doLogin: () -> Unit = {
                if (!isLoading) {
                    isLoading = true
                    scope.launch {
                        when (val res = authRepo.login(username, pin)) {
                            is LoginResult.Success -> {
                                loggedInUserId = res.user.id
                                sessionPrefs.edit()
                                    .putLong("user_id", res.user.id)
                                    .putLong("last_active_ms", System.currentTimeMillis())
                                    .apply()
                                errorMsg = null
                            }
                            is LoginResult.ValidationError -> errorMsg = res.message
                            is LoginResult.InvalidCredentials -> {
                                errorMsg = res.message
                                pin = ""
                            }
                            is LoginResult.Error -> errorMsg = res.message
                        }
                        isLoading = false
                    }
                }
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(0.95f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        StoreHeader(logoSize = 140.dp, largeText = true)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("v2.14.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Create with ❤️ by AI (Angga-Indra)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(
                        modifier = Modifier.weight(1.05f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it.filter { c -> !c.isWhitespace() }; errorMsg = null },
                            label = { Text("Username") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = pin,
                            onValueChange = { pin = it.filter(Char::isDigit).take(6); errorMsg = null },
                            label = { Text("PIN (6 Digit Angka)") },
                            singleLine = true,
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errorMsg != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(onClick = doLogin, enabled = !isLoading, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text(if (isLoading) "Memeriksa..." else "Masuk")
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StoreHeader(logoSize = 190.dp, largeText = true)
                    Spacer(modifier = Modifier.height(18.dp))
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it.filter { c -> !c.isWhitespace() }; errorMsg = null },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter(Char::isDigit).take(6); errorMsg = null },
                        label = { Text("PIN (6 Digit Angka)") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = doLogin, enabled = !isLoading, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text(if (isLoading) "Memeriksa..." else "Masuk")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("v2.14.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Create with ❤️ by AI (Angga-Indra)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            }
        }
    } else {
        LaunchedEffect(currentUser.id) {
            sessionPrefs.edit()
                .putLong("user_id", currentUser.id)
                .putLong("last_active_ms", System.currentTimeMillis())
                .apply()
        }
        PosMainShell(
            user = currentUser,
            authRepo = authRepo,
            orderRepo = orderRepo,
            db = db,
            onLogout = {
                sessionPrefs.edit().clear().apply()
                loggedInUserId = null
                pin = ""
            }
        )
    }
}

@Composable
fun PosMainShell(
    user: UserEntity,
    authRepo: AuthRepository,
    orderRepo: OrderRepository,
    db: AppDatabase,
    onLogout: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tables by db.tableDao().observeAll().collectAsState(initial = emptyList())
    val activeSessions by db.orderSessionDao().observeActiveSessions().collectAsState(initial = emptyList())
    val allSessions by db.orderSessionDao().observeAllSessions().collectAsState(initial = emptyList())
    val cateringOrders by db.cateringDao().observeAll().collectAsState(initial = emptyList())
    val products by db.productDao().observeActive().collectAsState(initial = emptyList())
    val categories by db.categoryDao().observeActive().collectAsState(initial = emptyList())
    val allUsers by db.userDao().observeAll().collectAsState(initial = emptyList())
    val payments by db.paymentDao().observeAll().collectAsState(initial = emptyList())
    val expenses by db.expenseDao().observeAll().collectAsState(initial = emptyList())
    val allOrderItems by db.orderSessionDao().observeAllItems().collectAsState(initial = emptyList())
    val auditLogs by db.auditLogDao().observeRecent(100).collectAsState(initial = emptyList())
    val openShift by db.cashShiftDao().observeOpenShift().collectAsState(initial = null)

    val cashSalesTotal = payments.filter { it.isCash }.sumOf { it.amount }
    val nonCashSalesTotal = payments.filter { !it.isCash }.sumOf { it.amount }
    val totalReceived = cashSalesTotal + nonCashSalesTotal
    val expensesTotal = expenses.sumOf { it.amount }

    var selectedTableForNewOrder by remember { mutableStateOf<TableEntity?>(null) }
    var activeOrderSessionId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showHistoryScreen by rememberSaveable { mutableStateOf(false) }
    var showShiftScreen by rememberSaveable { mutableStateOf(false) }
    var showReportsScreen by rememberSaveable { mutableStateOf(false) }
    var showGuideScreen by rememberSaveable { mutableStateOf(false) }
    var lastSuccessReceipt by remember { mutableStateOf<ReceiptData?>(null) }
    var showTakeawayDialog by remember { mutableStateOf(false) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }
    var customerNameInput by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var storeProfileVersion by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = context as? Activity

    BackHandler {
        when {
            lastSuccessReceipt != null -> lastSuccessReceipt = null
            activeOrderSessionId != null -> activeOrderSessionId = null
            showReportsScreen -> showReportsScreen = false
            showGuideScreen -> showGuideScreen = false
            showShiftScreen -> showShiftScreen = false
            showHistoryScreen -> showHistoryScreen = false
            selectedTab != 0 -> selectedTab = 0
            else -> showExitConfirmDialog = true
        }
    }

    val mainPopupOpen = selectedTableForNewOrder != null || showTakeawayDialog || showExitConfirmDialog

    BoxWithConstraints(modifier = Modifier.fillMaxSize().blurWhen(mainPopupOpen)) {
        val isWideScreen = maxWidth >= 600.dp
        val navBarItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = JopPrimary,
            selectedTextColor = Color.White,
            indicatorColor = Color.White,
            unselectedIconColor = Color.White.copy(alpha = 0.78f),
            unselectedTextColor = Color.White.copy(alpha = 0.78f)
        )
        val navRailItemColors = NavigationRailItemDefaults.colors(
            selectedIconColor = JopPrimary,
            selectedTextColor = Color.White,
            indicatorColor = Color.White,
            unselectedIconColor = Color.White.copy(alpha = 0.78f),
            unselectedTextColor = Color.White.copy(alpha = 0.78f)
        )
        Scaffold(
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(containerColor = JopPrimary, contentColor = Color.White) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0; showHistoryScreen = false; showShiftScreen = false; showReportsScreen = false; showGuideScreen = false },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home") },
                            colors = navBarItemColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Kasir") },
                            label = { Text("Kasir", maxLines = 1) },
                            colors = navBarItemColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 5,
                            onClick = { selectedTab = 5 },
                            icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Transaksi") },
                            label = { Text("Transaksi", maxLines = 1) },
                            colors = navBarItemColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Default.Star, contentDescription = "Katering") },
                            label = { Text("Katering") },
                            colors = navBarItemColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Icon(Icons.Default.List, contentDescription = "Produk") },
                            label = { Text("Produk") },
                            colors = navBarItemColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 4,
                            onClick = { selectedTab = 4 },
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Pengaturan") },
                            label = { Text("Pengaturan") },
                            colors = navBarItemColors
                        )
                    }
                }
            }
        ) { padding ->
            Row(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (isWideScreen) {
                    NavigationRail(containerColor = JopPrimary, contentColor = Color.White) {
                        NavigationRailItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0; showHistoryScreen = false; showShiftScreen = false; showReportsScreen = false; showGuideScreen = false },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home") },
                            colors = navRailItemColors
                        )
                        NavigationRailItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Kasir") },
                            label = { Text("Kasir") },
                            colors = navRailItemColors
                        )
                        NavigationRailItem(
                            selected = selectedTab == 5,
                            onClick = { selectedTab = 5 },
                            icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Transaksi") },
                            label = { Text("Transaksi") },
                            colors = navRailItemColors
                        )
                        NavigationRailItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Default.Star, contentDescription = "Katering") },
                            label = { Text("Katering") },
                            colors = navRailItemColors
                        )
                        NavigationRailItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Icon(Icons.Default.List, contentDescription = "Produk") },
                            label = { Text("Produk") },
                            colors = navRailItemColors
                        )
                        NavigationRailItem(
                            selected = selectedTab == 4,
                            onClick = { selectedTab = 4 },
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Pengaturan") },
                            label = { Text("Pengaturan") },
                            colors = navRailItemColors
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize().background(JopPrimary)) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (lastSuccessReceipt == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.size(58.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Image(
                                            painter = painterResource(id = R.drawable.jop_header_icon),
                                            contentDescription = "Logo",
                                            modifier = Modifier.size(52.dp).clip(CircleShape)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.size(10.dp))
                                Column {
                                    val headerStoreName = remember(storeProfileVersion) { StoreInfo.getName(context) }
                                    val headerStoreAddress = remember(storeProfileVersion) { StoreInfo.getAddress(context) }
                                    Text(headerStoreName, style = MaterialTheme.typography.titleMedium, fontFamily = BungeeFontFamily, color = Color.White)
                                    Text("${user.displayName} (${user.role}) • $headerStoreAddress", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = onLogout,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) { Text("Keluar") }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showHistoryScreen = false
                                    showShiftScreen = false
                                    showReportsScreen = false
                                    selectedTab = 4
                                }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = "Backup", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.size(10.dp))
                                    Column {
                                        Text("Backup & Cadangan Data", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text("Backup lokal terenkripsi & kirim ke Google Drive", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f), maxLines = 1)
                                    }
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Buka", tint = Color.White.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
                Surface(
                    color = JopBackground,
                    shape = if (lastSuccessReceipt == null) RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp) else RoundedCornerShape(0.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                when (selectedTab) {
                    0 -> if (showGuideScreen) {
                        UserGuideScreen(onBack = { showGuideScreen = false })
                    } else if (showReportsScreen) {
                        ReportsScreen(
                            payments = payments,
                            expenses = expenses,
                            allOrderItems = allOrderItems,
                            onBack = { showReportsScreen = false }
                        )
                    } else if (showShiftScreen) {
                        CashierShiftScreen(
                            openShift = openShift,
                            cashSalesTotal = cashSalesTotal,
                            transactionCount = payments.size,
                            expensesTotal = expensesTotal,
                            onOpenShift = { opening ->
                                scope.launch {
                                    db.cashShiftDao().insert(CashShiftEntity(openedByUserId = user.id, openingCash = opening))
                                    statusMessage = "Kasir dibuka dengan modal Rp$opening"
                                }
                            },
                            onCloseShift = { shift, actual ->
                                scope.launch {
                                    val summary = PaymentAndShiftCalculator.closeShift(
                                        openingCash = shift.openingCash,
                                        cashSales = cashSalesTotal,
                                        nonCashSales = nonCashSalesTotal,
                                        cashExpenses = expensesTotal,
                                        actualDrawerCash = actual
                                    )
                                    db.cashShiftDao().update(
                                        shift.copy(
                                            expectedCash = summary.expectedDrawerCash,
                                            actualCash = summary.actualDrawerCash,
                                            cashDifference = summary.difference,
                                            closedByUserId = user.id,
                                            closedAt = System.currentTimeMillis(),
                                            status = "CLOSED"
                                        )
                                    )
                                    statusMessage = "Kasir ditutup (selisih: Rp${summary.difference})"
                                }
                            },
                            onBack = { showShiftScreen = false }
                        )
                    } else if (showHistoryScreen) {
                        HistoryAndCashflowScreen(
                            sessions = allSessions,
                            tables = tables,
                            payments = payments,
                            expenses = expenses,
                            cashierName = user.displayName,
                            onLoadSessionItems = { sessionId -> db.orderSessionDao().getItemsBySession(sessionId) },
                            onAddExpense = { title, category, amount ->
                                scope.launch {
                                    db.expenseDao().insert(
                                        ExpenseEntity(
                                            title = title,
                                            category = category,
                                            amount = amount,
                                            recordedByUserId = user.id
                                        )
                                    )
                                    statusMessage = "Pengeluaran $title dicatat"
                                }
                            },
                            onOpenKasbonSession = { sessionId ->
                                activeOrderSessionId = sessionId
                                showHistoryScreen = false
                                selectedTab = 1
                            },
                            onReprintThermal = { s ->
                                statusMessage = "Cetak ulang ${s.orderNumber} (laci tidak dibuka)"
                            }
                        )
                    } else {
                        DashboardScreen(
                            ownerDisplayName = user.displayName,
                            userRoleLabel = user.role,
                            occupiedTablesCount = tables.count { it.status == "OCCUPIED" || it.status == "WAITING_PAYMENT" },
                            cateringCount = cateringOrders.size,
                            lowStockCount = products.count { it.stock <= it.minStock },
                            activeSessions = activeSessions,
                            cateringOrders = cateringOrders,
                            onNavigate = { dest ->
                                when (dest) {
                                    HomeMenuDestination.POS, HomeMenuDestination.TABLES -> {
                                        showHistoryScreen = false
                                        selectedTab = 1
                                    }
                                    HomeMenuDestination.CATERING -> {
                                        showHistoryScreen = false
                                        selectedTab = 2
                                    }
                                    HomeMenuDestination.PRODUCTS -> {
                                        showHistoryScreen = false
                                        selectedTab = 3
                                    }
                                    HomeMenuDestination.TRANSACTIONS,
                                    HomeMenuDestination.CASHFLOW -> {
                                        showHistoryScreen = false
                                        showShiftScreen = false
                                        showReportsScreen = false
                                        selectedTab = 5
                                    }
                                    HomeMenuDestination.REPORTS -> {
                                        showReportsScreen = true
                                        showHistoryScreen = false
                                        showShiftScreen = false
                                        selectedTab = 0
                                    }
                                    HomeMenuDestination.CASHIER_SHIFT -> {
                                        showHistoryScreen = false
                                        showShiftScreen = true
                                        selectedTab = 0
                                    }
                                    HomeMenuDestination.PRINTER,
                                    HomeMenuDestination.ACCOUNT_SETTINGS -> {
                                        showHistoryScreen = false
                                        showShiftScreen = false
                                        showGuideScreen = false
                                        selectedTab = 4
                                    }
                                    HomeMenuDestination.GUIDE -> {
                                        showGuideScreen = true
                                        showHistoryScreen = false
                                        showShiftScreen = false
                                        showReportsScreen = false
                                        selectedTab = 0
                                    }
                                }
                            }
                        )
                    }
                    1 -> {
                        if (lastSuccessReceipt != null) {
                            TransactionSuccessScreen(
                                receiptData = lastSuccessReceipt!!,
                                onPrintReceipt = {
                                    statusMessage = "Cetak struk ${lastSuccessReceipt!!.orderNumber} ke printer"
                                },
                                onNewTransaction = { lastSuccessReceipt = null },
                                onViewAllTransactions = {
                                    lastSuccessReceipt = null
                                    showHistoryScreen = false
                                    selectedTab = 5
                                }
                            )
                        } else {
                            val currentSession = activeSessions.firstOrNull { it.id == activeOrderSessionId }
                        if (currentSession != null) {
                            val sessionItems by db.orderSessionDao()
                                .observeItemsBySession(currentSession.id)
                                .collectAsState(initial = emptyList())
                            val currentTable = tables.firstOrNull { it.id == currentSession.tableId }
                            PosOrderScreen(
                                session = currentSession,
                                tableNumber = currentTable?.tableNumber,
                                availableTables = tables.filter { it.status == "AVAILABLE" },
                                categories = categories,
                                items = sessionItems,
                                products = products,
                                onAddProductToSession = { product, note ->
                                    scope.launch {
                                        val displayProductName = if (note.isBlank()) product.name else "${product.name} ($note)"
                                        orderRepo.addItemToSession(
                                            session = currentSession,
                                            productId = product.id,
                                            productName = displayProductName,
                                            unitPrice = product.price,
                                            quantity = 1,
                                            batchNumber = 1,
                                            notes = note
                                        )
                                        val newStock = (product.stock - 1).coerceAtLeast(0)
                                        db.productDao().update(product.copy(stock = newStock))
                                        db.stockHistoryDao().insert(
                                            StockHistoryEntity(
                                                productId = product.id,
                                                changeAmount = -1,
                                                reason = "SALE",
                                                referenceId = currentSession.id,
                                                recordedByUserId = user.id
                                            )
                                        )
                                    }
                                },
                                onAddCustomProduct = { product, displayName, customPrice ->
                                    scope.launch {
                                        orderRepo.addItemToSession(
                                            session = currentSession,
                                            productId = product.id,
                                            productName = displayName,
                                            unitPrice = customPrice,
                                            quantity = 1,
                                            batchNumber = 1
                                        )
                                        val newStock = (product.stock - 1).coerceAtLeast(0)
                                        db.productDao().update(product.copy(stock = newStock))
                                        db.stockHistoryDao().insert(
                                            StockHistoryEntity(
                                                productId = product.id,
                                                changeAmount = -1,
                                                reason = "SALE",
                                                referenceId = currentSession.id,
                                                recordedByUserId = user.id
                                            )
                                        )
                                    }
                                },
                                onRemoveOneItem = { prodName, unitPrice ->
                                    scope.launch {
                                        val targetItem = sessionItems.lastOrNull { it.productName == prodName && it.unitPrice == unitPrice }
                                        if (targetItem != null) {
                                            db.orderSessionDao().deleteItemById(targetItem.id)
                                            val newSub = (currentSession.subtotal - targetItem.subtotal).coerceAtLeast(0L)
                                            val newTot = (newSub - currentSession.discount).coerceAtLeast(0L)
                                            db.orderSessionDao().updateSession(currentSession.copy(subtotal = newSub, total = newTot))
                                            val prod = products.firstOrNull { it.id == targetItem.productId }
                                            if (prod != null) {
                                                db.productDao().update(prod.copy(stock = prod.stock + targetItem.quantity))
                                            }
                                        }
                                    }
                                },
                                onMoveTable = { targetTable ->
                                    scope.launch {
                                        if (currentTable != null) {
                                            orderRepo.moveTable(currentSession, currentTable, targetTable, user)
                                        }
                                    }
                                },
                                onPartialPay = { method, isCash, amount, discount ->
                                    scope.launch {
                                        db.paymentDao().insert(
                                            PaymentEntity(
                                                sessionId = currentSession.id,
                                                method = method,
                                                isCash = isCash,
                                                amount = amount,
                                                cashReceived = amount,
                                                changeAmount = 0L,
                                                recordedByUserId = user.id
                                            )
                                        )
                                        val table = tables.firstOrNull { it.id == currentSession.tableId }
                                        orderRepo.recordPartialPayment(currentSession, table, amount, discount, user)
                                        statusMessage = "Bayar sebagian ${Formatters.formatRupiah(amount)} ($method) tercatat"
                                    }
                                },
                                onPayAndClose = { method, isCash, cashReceived, discount ->
                                    scope.launch {
                                        val safeDiscount = discount.coerceIn(0L, currentSession.subtotal)
                                        val finalTotal = (currentSession.subtotal - safeDiscount).coerceAtLeast(0L)
                                        val remainingDue = (finalTotal - currentSession.paidAmount).coerceAtLeast(0L)
                                        val change = if (isCash) (cashReceived - remainingDue).coerceAtLeast(0L) else 0L
                                        db.paymentDao().insert(
                                            PaymentEntity(
                                                sessionId = currentSession.id,
                                                method = method,
                                                isCash = isCash,
                                                amount = remainingDue,
                                                cashReceived = cashReceived,
                                                changeAmount = change,
                                                recordedByUserId = user.id
                                            )
                                        )
                                        val updatedSession = currentSession.copy(
                                            discount = safeDiscount,
                                            total = finalTotal,
                                            paidAmount = finalTotal
                                        )
                                        val table = tables.firstOrNull { it.id == currentSession.tableId }
                                        orderRepo.closePaidSession(updatedSession, table, user)
                                        val groupedItems = sessionItems.groupBy { it.productName to it.unitPrice }.map { (key, list) ->
                                            ReceiptItemLine(
                                                name = key.first,
                                                qty = list.sumOf { it.quantity },
                                                unitPrice = key.second,
                                                subtotal = list.sumOf { it.subtotal }
                                            )
                                        }
                                        val receiptToPrint = ReceiptData(
                                            orderNumber = currentSession.orderNumber,
                                            title = if (currentSession.orderType == "DINE_IN") "Makan di Tempat" else "Dibungkus",
                                            itemLines = groupedItems,
                                            total = finalTotal,
                                            paid = cashReceived,
                                            changeOrRemainingLabel = "Kembalian",
                                            changeOrRemainingAmount = change,
                                            cashierName = user.displayName,
                                            paymentMethod = method,
                                            tableNumber = if (currentSession.orderType == "DINE_IN") table?.tableNumber else null,
                                            customerName = currentSession.customerName.ifBlank { null }
                                        )
                                        lastSuccessReceipt = receiptToPrint
                                        activeOrderSessionId = null
                                        statusMessage = null
                                        // Cetak otomatis ke printer thermal terakhir + buka laci otomatis di akhir jika TUNAI
                                        val savedMac = context.getSharedPreferences("jop_printer", android.content.Context.MODE_PRIVATE)
                                            .getString("last_printer_mac", null)
                                        if (!savedMac.isNullOrBlank()) {
                                            val shouldOpenDrawer = com.jebengokree.pos.printer.CashDrawerPolicy.shouldAutoOpenDrawer(
                                                isCashPayment = method.equals("TUNAI", ignoreCase = true),
                                                isNewPaymentRecorded = true,
                                                isReprint = false
                                            )
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                val logoBmp = android.graphics.BitmapFactory.decodeResource(context.resources, com.jebengokree.pos.R.drawable.jop_receipt_logo)
                                                val lines = com.jebengokree.pos.ui.components.buildReceiptTextLines(receiptToPrint)
                                                val socialEntries = com.jebengokree.pos.ui.components.StoreInfo.getSocialEntries(context)
                                                val waBmp = com.jebengokree.pos.ui.components.renderWaLineBitmap(context, com.jebengokree.pos.ui.components.StoreInfo.getWhatsApp(context))
                                                val socialBmp = if (socialEntries.isEmpty()) null else com.jebengokree.pos.ui.components.renderSocialFooterBitmap(context, socialEntries)
                                                val payload = com.jebengokree.pos.printer.EscPosReceiptBuilder.buildInitAndText(
                                                    lines = lines,
                                                    logoBitmap = logoBmp,
                                                    drawerConfig = if (shouldOpenDrawer) com.jebengokree.pos.printer.CashDrawerConfig() else null,
                                                    footerMeta = null,
                                                    storeName = com.jebengokree.pos.ui.components.StoreInfo.getName(context),
                                                    storeAddress = com.jebengokree.pos.ui.components.StoreInfo.getAddress(context),
                                                    storeWhatsApp = com.jebengokree.pos.ui.components.StoreInfo.getWhatsApp(context),
                                                    socialLines = com.jebengokree.pos.ui.components.StoreInfo.getSocialLines(context),
                                                    waLineBitmap = waBmp,
                                                    socialFooterBitmap = socialBmp,
                                                    isKitchenTicket = false
                                                )
                                                com.jebengokree.pos.printer.EscPosBluetoothPrinter().printBytes(context, savedMac, payload)
                                            }
                                        }
                                    }
                                },
                                onVoidSession = { reason ->
                                    scope.launch {
                                        val table = tables.firstOrNull { it.id == currentSession.tableId }
                                        orderRepo.voidSession(currentSession, table, reason, user)
                                        activeOrderSessionId = null
                                        statusMessage = "Pesanan ${currentSession.orderNumber} dibatalkan (Audit Log tercatat)"
                                    }
                                },
                                onBack = { activeOrderSessionId = null }
                            )
                        } else {
                            TablesGridScreen(
                                tables = tables,
                                onSelectTable = { table ->
                                    if (table.status == "AVAILABLE") {
                                        customerNameInput = ""
                                        selectedTableForNewOrder = table
                                    } else if (table.activeSessionId != null) {
                                        activeOrderSessionId = table.activeSessionId
                                    } else {
                                        statusMessage = "${table.tableNumber} sedang ${table.status}"
                                    }
                                },
                                onCreateTakeaway = {
                                    customerNameInput = ""
                                    showTakeawayDialog = true
                                },
                                onAddTable = {
                                    scope.launch {
                                        val maxNum = tables.mapNotNull { Regex("\\d+").find(it.tableNumber)?.value?.toIntOrNull() }.maxOrNull() ?: 0
                                        val nextNum = maxNum + 1
                                        val label = "Meja %02d".format(nextNum)
                                        db.tableDao().insertAll(listOf(TableEntity(tableNumber = label, status = "AVAILABLE")))
                                        statusMessage = "$label ditambahkan"
                                    }
                                },
                                onDeleteTable = { table ->
                                    scope.launch {
                                        if (table.status == "AVAILABLE" && table.activeSessionId == null) {
                                            db.tableDao().delete(table)
                                            statusMessage = "${table.tableNumber} dihapus"
                                        } else {
                                            statusMessage = "${table.tableNumber} sedang digunakan, tidak dapat dihapus"
                                        }
                                    }
                                }
                            )
                        }
                        }
                    }
                    5 -> HistoryAndCashflowScreen(
                        sessions = allSessions,
                        tables = tables,
                        payments = payments,
                        expenses = expenses,
                        cashierName = user.displayName,
                        onLoadSessionItems = { sessionId -> db.orderSessionDao().getItemsBySession(sessionId) },
                        onAddExpense = { title, category, amount ->
                            scope.launch {
                                db.expenseDao().insert(
                                    ExpenseEntity(
                                        title = title,
                                        category = category,
                                        amount = amount,
                                        recordedByUserId = user.id
                                    )
                                )
                                statusMessage = "Pengeluaran $title dicatat"
                            }
                        },
                        onOpenKasbonSession = { sessionId ->
                            activeOrderSessionId = sessionId
                            selectedTab = 1
                        },
                        onReprintThermal = { s ->
                            statusMessage = "Cetak ulang ${s.orderNumber} (laci tidak dibuka)"
                        }
                    )
                    2 -> CateringScreen(
                        orders = cateringOrders,
                        createdByUserId = user.id,
                        onCreateOrder = { order ->
                            scope.launch {
                                db.cateringDao().insertOrder(order)
                                com.jebengokree.pos.worker.CateringReminderWorker.triggerImmediateCheck(context)
                                statusMessage = "Katering ${order.orderNumber} disimpan"
                            }
                        },
                        onUpdateOrder = { updated ->
                            scope.launch {
                                db.cateringDao().updateOrder(updated)
                                statusMessage = "Katering ${updated.customerName} diperbarui"
                            }
                        }
                    )
                    3 -> ProductsAndStockScreen(
                        products = products,
                        categories = categories,
                        onAddCategory = { catName ->
                            scope.launch {
                                db.categoryDao().insert(CategoryEntity(name = catName))
                                statusMessage = "Kategori '$catName' ditambahkan"
                            }
                        },
                        onUpdateCategory = { cat, newName ->
                            scope.launch {
                                db.categoryDao().update(cat.copy(name = newName))
                                statusMessage = "Kategori diubah menjadi '$newName'"
                            }
                        },
                        onDeleteCategory = { cat ->
                            scope.launch {
                                db.categoryDao().update(cat.copy(isActive = false))
                                statusMessage = "Kategori '${cat.name}' dihapus"
                            }
                        },
                        onSaveProduct = { product ->
                            scope.launch {
                                if (product.id == 0L) {
                                    db.productDao().insert(product)
                                    statusMessage = "Produk ${product.name} ditambahkan"
                                } else {
                                    db.productDao().update(product)
                                    statusMessage = "Produk ${product.name} diperbarui"
                                }
                            }
                        },
                        onDeleteProduct = { product ->
                            scope.launch {
                                db.productDao().update(product.copy(isActive = false))
                                statusMessage = "Produk ${product.name} dinonaktifkan"
                            }
                        },
                        onAdjustStock = { product, delta ->
                            scope.launch {
                                val next = (product.stock + delta).coerceAtLeast(0)
                                db.productDao().update(product.copy(stock = next))
                                db.stockHistoryDao().insert(
                                    StockHistoryEntity(
                                        productId = product.id,
                                        changeAmount = delta,
                                        reason = "ADJUSTMENT",
                                        recordedByUserId = user.id
                                    )
                                )
                            }
                        }
                    )
                    4 -> ShiftAndSettingsScreen(
                        userRole = UserRole.fromString(user.role),
                        users = allUsers,
                        auditLogs = auditLogs,
                        openShift = openShift,
                        cashSalesTotal = cashSalesTotal,
                        nonCashSalesTotal = nonCashSalesTotal,
                        expensesTotal = expensesTotal,
                        onOpenShift = { opening ->
                            scope.launch {
                                db.cashShiftDao().insert(CashShiftEntity(openedByUserId = user.id, openingCash = opening))
                                statusMessage = "Kasir dibuka dengan kas awal Rp$opening"
                            }
                        },
                        onCloseShift = { shift, actual ->
                            scope.launch {
                                val summary = PaymentAndShiftCalculator.closeShift(
                                    openingCash = shift.openingCash,
                                    cashSales = cashSalesTotal,
                                    nonCashSales = nonCashSalesTotal,
                                    cashExpenses = expensesTotal,
                                    actualDrawerCash = actual
                                )
                                db.cashShiftDao().update(
                                    shift.copy(
                                        expectedCash = summary.expectedDrawerCash,
                                        actualCash = summary.actualDrawerCash,
                                        cashDifference = summary.difference,
                                        closedByUserId = user.id,
                                        closedAt = System.currentTimeMillis(),
                                        status = "CLOSED"
                                    )
                                )
                                statusMessage = "Kasir ditutup (selisih: Rp${summary.difference})"
                            }
                        },
                        onAddExpense = { title, amount ->
                            scope.launch {
                                db.expenseDao().insert(
                                    ExpenseEntity(title = title, category = "Operasional", amount = amount, recordedByUserId = user.id)
                                )
                                statusMessage = "Pengeluaran '$title' dicatat"
                            }
                        },
                        onChangePin = { targetUser, newPin ->
                            scope.launch {
                                val ok = authRepo.updateUserPin(targetUser, newPin, user)
                                statusMessage = if (ok) "PIN $targetUser berhasil diperbarui" else "Gagal mengubah PIN"
                            }
                        },
                        onAddCashier = { name, uname, newPin ->
                            scope.launch {
                                val ok = authRepo.createCashier(name, uname, newPin, user)
                                statusMessage = if (ok) "Kasir '$name' berhasil ditambahkan" else "Gagal: username sudah ada atau PIN bukan 6 angka"
                            }
                        },
                        onEditCashier = { existing, newName, newPin ->
                            scope.launch {
                                authRepo.updateCashier(existing, newName, newPin, user)
                            }
                        },
                        onTestPrinter = {
                            statusMessage = "Tes koneksi printer PS8B26090046 siap diuji pada perangkat fisik"
                        },
                        onOpenDrawerManual = {
                            scope.launch {
                                val allowed = authRepo.logSensitiveAction(user, SensitiveAction.OPEN_DRAWER_MANUAL, "Pembukaan laci manual")
                                statusMessage = if (allowed) "Perintah buka laci manual dicatat" else "Ditolak: hanya Pemilik"
                            }
                        },
                        onStoreProfileUpdated = { storeProfileVersion++ },
                        diagnosticText = "Versi: 2.14.0 (79) | DB: v2 | Perangkat: ${Build.MODEL} (Android ${Build.VERSION.RELEASE})"
                    )
                }
                }
            }
        }
        }
        }
    }

    if (selectedTableForNewOrder != null) {
        val table = selectedTableForNewOrder!!
        JopBottomSheetPopup(onDismiss = { selectedTableForNewOrder = null }) {
            Text("Pesanan Baru • ${table.tableNumber}", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = customerNameInput,
                onValueChange = { customerNameInput = it },
                label = { Text("Nama Pelanggan") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    scope.launch {
                        val newId = orderRepo.createOrderSession("DINE_IN", table, customerNameInput, user)
                        activeOrderSessionId = newId
                        statusMessage = "Pesanan ${table.tableNumber} dibuat"
                        selectedTableForNewOrder = null
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Buat Pesanan") }
        }
    }

    if (showExitConfirmDialog) {
        JopBottomSheetPopup(onDismiss = { showExitConfirmDialog = false }) {
            Text("Keluar Aplikasi?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Apakah Anda yakin ingin keluar dari JebengOkreePOS?", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showExitConfirmDialog = false },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Batal") }
                Button(
                    onClick = {
                        showExitConfirmDialog = false
                        activity?.finish()
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Keluar") }
            }
        }
    }

    if (showTakeawayDialog) {
        JopBottomSheetPopup(onDismiss = { showTakeawayDialog = false }) {
            Text("Pesanan Dibungkus Baru", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = customerNameInput,
                onValueChange = { customerNameInput = it },
                label = { Text("Nama Pelanggan") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    scope.launch {
                        val newId = orderRepo.createOrderSession("TAKEAWAY", null, customerNameInput, user)
                        activeOrderSessionId = newId
                        selectedTab = 1
                        statusMessage = "Pesanan Dibungkus dibuat"
                        showTakeawayDialog = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Buat Pesanan Dibungkus") }
        }
    }
}
