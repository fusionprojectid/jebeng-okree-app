# Audit Proyek — JebengOkreePOS (Fase 0)

- **Package Name:** `com.jebengokree.pos`
- **Versi Proyek Saat Ini:** `versionCode = 3`, `versionName = "2.0.1"` (akan dinaikkan ke `1.1.0-debug` / `versionCode = 4` pada Fase 9)
- **Lingkungan Build:** AGP `8.7.3`, Gradle `8.11.1`, Kotlin `2.0.21`, KSP `2.0.21-1.0.28`, Compose BOM `2024.12.01`, `compileSdk = 35`, `minSdk = 24`, `targetSdk = 35`, JDK 17 Temurin.
- **Database:** Room `AppDatabase` (`jebeng_okree_pos.db`, versi 2, `exportSchema = true`, `MIGRATION_1_2` tersedia).
- **Status Baseline:** `.\gradlew.bat assembleDebug` dan `testDebugUnitTest` (14/14 test) sudah lulus sebelum fase ini.
- **Temuan:**
  - `MainActivity` sudah tidak dikunci portrait.
  - Izin `POST_NOTIFICATIONS` dan `BLUETOOTH_CONNECT`/`SCAN` sudah ada di manifest.
  - `design/referensi/` belum ada, sehingga palet warna menggunakan palet sementara netral-hangat.
