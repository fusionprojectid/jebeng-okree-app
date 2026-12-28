# Laporan Regresi dan Kesehatan Proyek — Fase Rilis (Langkah 1)

> **Catatan Kejujuran:** Lingkungan terminal saat ini tidak memiliki `gradle` maupun `gradlew.bat`, sehingga eksekusi build, unit test, instrumented test, lint, dan uji emulator **belum dijalankan**. Seluruh item di bawah dicatat apa adanya.

## 1. Status Unit Test & Verifikasi Perhitungan Uang

| Berkas Test | Cakupan | Status |
| :--- | :--- | :--- |
| `Phase2AuthAndSecurityTest.kt` | Hash PBKDF2 + salt, pemisahan hak akses Pemilik vs Kasir | `[TERIMPLEMENTASI]` — belum dijalankan |
| `Phase4CateringMoneyTest.kt` | Katering `500.000 - 25.000 + 20.000 = 495.000`, `DP 200.000 -> sisa 295.000`, ongkir Rp0 ambil sendiri, wajib alamat diantar | `[TERIMPLEMENTASI]` — belum dijalankan |
| `Phase5PaymentAndShiftTest.kt` | Pembayaran bertahap, *split payment*, kembalian, pemisahan non-tunai dari kas laci | `[TERIMPLEMENTASI]` — belum dijalankan |
| `Phase6PrinterDrawerRuleTest.kt` | Aturan buka laci RJ11 (hanya tunai baru), perintah ESC/POS pin & durasi, lebar kertas 58mm/80mm | `[TERIMPLEMENTASI]` — belum dijalankan |
| `Phase7BackupCryptoTest.kt` | Enkripsi AES-256-GCM dengan passphrase pemilik, dekripsi lintas perangkat, checksum SHA-256 | `[TERIMPLEMENTASI]` — belum dijalankan |

## 2. Instrumented Test, Lint, Migrasi Database, & Uji Emulator
- **Instrumented Test (`connectedAndroidTest`):** `[MENUNGGU DIJALANKAN OLEH PEMILIK]`
- **Android Lint (`lintDebug` / `lintRelease`):** `[MENUNGGU DIJALANKAN OLEH PEMILIK]`
- **Uji Migrasi Database (`MIGRATION_1_2`):** Skema dan SQL migrasi aman sudah ditulis di `AppDatabase.kt`, namun eksekusi uji migrasi dengan data contoh berstatus `[MENUNGGU DIJALANKAN OLEH PEMILIK]`.
- **Uji Rotasi Layar & State di Emulator (Smartphone & Tablet):** `ResponsiveTwoPaneLayout` dan `PosSessionStateViewModel` sudah diimplementasikan, namun uji visual di emulator berstatus `[MENUNGGU DIJALANKAN OLEH PEMILIK]`.

## 3. Perintah yang Harus Dijalankan di Android Studio / Terminal Lokal
```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat connectedAndroidTest
```
