# JebengOkreePOS (JOP)

Aplikasi kasir (POS) *offline-first* untuk **Warung Jebeng Okree** (Kotlin, Jetpack Compose, Room, Material 3).

## Cara Build & Uji
Buka proyek di **Android Studio** (JDK 17, `compileSdk = 35`, `minSdk = 24`), lalu jalankan:
```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleRelease
```

## Struktur Proyek
- `app/src/main/java/com/jebengokree/pos/data/local/` — Room `AppDatabase`, `Entities.kt`, `Daos.kt`
- `app/src/main/java/com/jebengokree/pos/data/repository/` — `AuthRepository`, `OrderRepository`
- `app/src/main/java/com/jebengokree/pos/domain/` — `AccessControl`, `CateringCalculator`, `PaymentAndShiftCalculator`
- `app/src/main/java/com/jebengokree/pos/printer/` — `ThermalPrinterService`, `EscPosBluetoothPrinter`, `CashDrawerPolicy`
- `app/src/main/java/com/jebengokree/pos/backup/` — `BackupCrypto`, `DailyBackupWorker`
- `app/src/main/java/com/jebengokree/pos/ui/` — `TablesGridScreen`, `ResponsiveTwoPaneLayout`, `PosSessionStateViewModel`

## Skema Database & Cara Menambah Migrasi
- Database: `jebeng_okree_pos.db` (saat ini **versi 2** dengan `MIGRATION_1_2`).
- Untuk menambah versi baru: naikkan `version` di `@Database(...)` pada `AppDatabase.kt`, tambahkan objek `Migration(2, 3)` dengan SQL `ALTER TABLE` / `CREATE TABLE` yang aman, dan daftarkan di `.addMigrations(...)`. Jangan pernah mengaktifkan `fallbackToDestructiveMigration()`.
