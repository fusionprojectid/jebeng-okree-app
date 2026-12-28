# Audit Rekayasa Balik APK (`app-debug.apk`) — Fase 0

> **Catatan Keterbatasan:** Dokumen ini disusun berdasarkan hasil dekompilasi `app-debug.apk` menggunakan `jadx` v1.5.1 ke direktori `reference/decompiled/`. Kode hasil dekompilasi bersifat perkiraan (terdapat beberapa metode coroutine/Compose yang tidak terdekompilasi sempurna).

## 1. Informasi Umum Aplikasi
- **Package Name:** `com.jebengokree.pos`
- **Versi:** `versionCode = 1`, `versionName = "1.0.0"`
- **SDK:** `minSdk = 24`, `targetSdk = 35`, `compileSdk = 35`
- **Application Class:** `com.jebengokree.pos.JebengOkreeApp`
- **MainActivity:** `com.jebengokree.pos.MainActivity` (`android:screenOrientation="portrait"`)
- **Build Flags:** `android:debuggable="true"`, `android:allowBackup="true"`
- **Ikon Aplikasi:** Masih menggunakan `@android:drawable/ic_menu_manage` (bawaan Android).

## 2. Struktur Paket (`com.jebengokree.pos`)
- `com.jebengokree.pos` — `JebengOkreeApp`, `MainActivity`, `NavTab`
- `com.jebengokree.pos.data.local` — `AppDatabase`, `SettingsDataStore`, `StoreSettings`
- `com.jebengokree.pos.data.local.dao` — `CategoryDao`, `DebtDao`, `ExpenseDao`, `ProductDao`, `StockHistoryDao`, `TransactionDao`, `UserDao`
- `com.jebengokree.pos.data.local.entity` — 9 Entity Room
- `com.jebengokree.pos.data.repository` — `PosRepository`
- `com.jebengokree.pos.ui.screens` — 12 layar Compose
- `com.jebengokree.pos.ui.theme` — `ThemeKt`
- `com.jebengokree.pos.ui.viewmodel` — `PosViewModel`
- `com.jebengokree.pos.util` — `BluetoothPrinterHelper`, `ExportHelper`, `Formatters`

## 3. Daftar Layar (Composable Screens)
1. `LoginScreenKt` — Login dengan username & PIN
2. `DashboardScreenKt` — Ringkasan dashboard
3. `CashierScreenKt` — Layar kasir / transaksi
4. `ProductsScreenKt` — Manajemen produk & kategori
5. `StockScreenKt` — Manajemen stok & riwayat stok
6. `BarcodeScannerScreenKt` — Pemindai barcode (CameraX + ML Kit)
7. `HistoryScreenKt` — Riwayat transaksi
8. `ReceiptScreenKt` — Tampilan/cetak nota
9. `DebtsScreenKt` — Manajemen utang/piutang & cicilan
10. `ExpensesScreenKt` — Manajemen pengeluaran
11. `ReportsScreenKt` — Laporan
12. `SettingsScreenKt` — Pengaturan toko, printer, dan pengguna

## 4. Skema Database Lokal (Room — `jebeng_okree_pos.db`)
Terdapat 9 tabel pada `AppDatabase_Impl`:
1. `categories` — Kategori produk
2. `products` — Produk
3. `transactions` — Transaksi penjualan
4. `transaction_items` — Item per transaksi
5. `stock_history` — Riwayat perubahan stok
6. `expenses` — Pengeluaran
7. `debts` — Utang/piutang
8. `debt_payments` — Pembayaran cicilan utang/piutang
9. `users` — Pengguna (`id`, `username`, `pin`, `role`, `displayName`)

## 5. Autentikasi & Keamanan
- Autentikasi memanggil `PosRepository.authenticate(username, pin)`.
- **Temuan Penting:** `UserEntity` menyimpan `pin` sebagai `String` (perlu diverifikasi apakah plain-text atau hash, namun tidak ditemukan utilitas hashing pada paket `util`).
- `allowBackup="true"` dan `debuggable="true"` aktif di manifest.

## 6. Printer & Bluetooth (`BluetoothPrinterHelper`)
- Menggunakan `BluetoothManager` / `BluetoothAdapter` dengan `SPP_UUID = 00001101-0000-1000-8000-00805F9B34FB`.
- Mendukung `getPairedDevices()` dan `printReceipt()` dengan format ESC/POS (`buildEscPosReceipt`).
- **Belum ada:** Lapisan abstraksi printer, pengaturan lebar kertas 58mm/80mm yang terpisah, maupun perintah pembuka cash drawer RJ11.

## 7. Izin Manifest (`AndroidManifest.xml`)
- `CAMERA`
- `BLUETOOTH`, `BLUETOOTH_ADMIN` (`maxSdkVersion="30"`)
- `BLUETOOTH_CONNECT`, `BLUETOOTH_SCAN` (Android 12+)
- `ACCESS_NETWORK_STATE`, `INTERNET`
- **Belum ada:** `POST_NOTIFICATIONS` (untuk Android 13+).

## 8. Uji Jalan di Emulator
- Pada workspace tersedia AVD `Medium_Phone_API_37.0`, namun saat audit ini dilakukan belum ada emulator yang sedang berjalan (`adb devices` kosong), sehingga APK belum dijalankan secara langsung di emulator.
