# Audit Kesenjangan dan Keputusan Arsitektur — Fase 1

Dokumen ini membandingkan kondisi `app-debug.apk` (hasil Fase 0 di [AUDIT_APK.md](file:///d:/Jebeng-Okree-POS/docs/AUDIT_APK.md)) dengan seluruh kebutuhan aplikasi **JebengOkreePOS (JOP)**.

---

## 1. Tabel Perbandingan Kebutuhan vs Kondisi Saat Ini

| Kategori / Kebutuhan | Kondisi Saat Ini | Tingkat Keyakinan | Estimasi Usaha |
| :--- | :--- | :--- | :--- |
| **Autentikasi & Hak Akses** (Pemilik penuh, 1 Kasir terbatas, hash kredensial, audit log) | **Sebagian** — Ada `LoginScreen` & `users` table, namun `pin` bertipe `String` tanpa utilitas hash yang terlihat; belum ada audit log. | Tinggi | Sedang |
| **Pesanan Reguler & Meja** (Dine-in/takeaway, meja 01–15, status meja, pindah meja, tambah pesanan, dapur) | **Tidak ada** — Saat ini hanya kasir transaksi langsung (`CashierScreenKt`), belum ada sistem meja, sesi pesanan aktif, maupun alur dapur. | Tinggi | Besar |
| **Katering & Ongkos Kirim** (Modul terpisah, DP, cicilan, ambil sendiri/diantar, rumus ongkir, kurir) | **Tidak ada** — Belum ada entitas maupun layar katering. | Tinggi | Besar |
| **Pembayaran & Kas** (Tunai/Transfer/QRIS/custom, split/bertahap, koreksi, kas awal/akhir) | **Sebagian** — Pembayaran dasar & `DebtsScreen` ada, namun belum ada split payment, kas awal/akhir (shift), dan koreksi ber-audit log. | Sedang | Besar |
| **Produk & Stok** (Produk jadi, kategori, foto, SKU/barcode, riwayat stok, peringatan minimum) | **Ada (Sebagian besar)** — `ProductsScreen`, `StockScreen`, `BarcodeScannerScreen`, `StockHistoryEntity` sudah ada. | Tinggi | Kecil |
| **Dashboard & Laporan** (Ringkasan hari ini, laporan periodik, pisahkan tagihan vs uang diterima) | **Sebagian** — `DashboardScreen` dan `ReportsScreen` ada, perlu penyesuaian metrik & pemisahan tagihan vs uang diterima. | Sedang | Sedang |
| **Printer Thermal & Cash Drawer RJ11** (Abstraksi ESC/POS, 58mm/80mm, preview, buka laci terkonfigurasi) | **Sebagian** — `BluetoothPrinterHelper` ada untuk cetak dasar, belum ada abstraksi, pilihan 58/80mm, maupun perintah RJ11. | Tinggi | Sedang |
| **Backup & Restore Google Drive** (WorkManager 00.00 WIB, terenkripsi, checksum, restore perangkat baru) | **Tidak ada** — Hanya ada `ExportHelper` lokal dan `allowBackup="true"` bawaan Android. | Tinggi | Besar |
| **Notifikasi** (Katering, belum lunas, stok menipis, backup gagal + izin Android 13+) | **Tidak ada** — Belum ada `POST_NOTIFICATIONS` di manifest maupun kanal notifikasi. | Tinggi | Sedang |
| **Responsif & Orientasi** (Smartphone & tablet panel ganda, Auto Rotate portrait/landscape, simpan state) | **Rusak / Bertentangan** — `MainActivity` dikunci `android:screenOrientation="portrait"`. | Tinggi | Sedang |
| **Identitas Aplikasi** (Nama JOP, ikon `icon.png` untuk APK & dashboard, adaptive icon) | **Tidak ada** — Masih memakai `@android:drawable/ic_menu_manage`. | Tinggi | Kecil |

---

## 2. Verifikasi Temuan Awal
1. **`MainActivity` dikunci `portrait`:** Terverifikasi di `AndroidManifest.xml` baris 48 (`android:screenOrientation="portrait"`). Harus dihapus/dibuka agar mengikuti Auto Rotate Android.
2. **Ikon bawaan Android:** Terverifikasi di `AndroidManifest.xml` baris 37 & 43 (`@android:drawable/ic_menu_manage`). Akan diganti menggunakan `icon.png` (untuk ikon APK dan ditampilkan di dalam Dashboard).
3. **Izin Notifikasi Android 13+:** Terverifikasi belum ada `<uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>`.
4. **`debuggable="true"` & `allowBackup="true"`:** Terverifikasi aktif di manifest. Untuk keamanan data POS, `allowBackup` sebaiknya dinonaktifkan pada build rilis agar data tidak tersalin tanpa enkripsi aplikasi, dan diganti dengan sistem backup terenkripsi Google Drive (Fase 7).

---

## 3. Keputusan Arsitektur: Rekomendasi (A) Proyek Bersih Kompatibel
Saya merekomendasikan **Opsi (A): Membangun ulang sebagai proyek Android bersih** (Kotlin, Jetpack Compose, Room, Material 3) dengan:
- **Package Name tetap:** `com.jebengokree.pos`
- **Nama Database tetap:** `jebeng_okree_pos.db`
- **Skema & Migrasi:** Mempertahankan struktur tabel lama (`categories`, `products`, `transactions`, `transaction_items`, `stock_history`, `expenses`, `debts`, `debt_payments`, `users`) dan menambahkan tabel/kolom baru melalui **Room Migration** yang aman.

**Alasan:**
- Hasil dekompilasi `jadx` memiliki 40 error dan banyak blok coroutine/Compose yang tidak dapat langsung dikompilasi ulang.
- Proyek bersih memungkinkan arsitektur modular (Repository, ViewModel, UseCase/Domain), unit test perhitungan uang (bilangan bulat Rupiah), serta UI responsif smartphone/tablet yang rapi.

---

## 4. Strategi Penyelamatan Data dari APK Lama
> [!WARNING]
> **Peringatan Signing Key:** `app-debug.apk` lama ditandatangani dengan *debug keystore* pembuat sebelumnya. Jika versi baru dikompilasi dengan *debug keystore* berbeda, Android akan menolak *update-install* langsung (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`).

**Langkah Penyelamatan Data:**
1. Karena `app-debug.apk` lama memiliki `android:debuggable="true"`, sebelum menghapus aplikasi lama, data database `jebeng_okree_pos.db` dapat diekspor menggunakan fitur Export yang sudah ada di aplikasi atau ditarik via `adb exec-out run-as com.jebengokree.pos cat databases/jebeng_okree_pos.db > backup_lama.db`.
2. Pada versi baru, kita sediakan mekanisme impor/migrasi dari file database atau JSON ekspor tersebut.

---

## 5. Rencana Kerja Per Fase
- **Fase 2:** Fondasi Database & Autentikasi (migrasi aman, Pemilik + 1 Kasir, hash kredensial, audit log dasar).
- **Fase 3:** Pesanan Reguler, Sistem Meja Fleksibel (01–15), & Dapur.
- **Fase 4:** Katering & Ongkos Kirim + Unit Test perhitungan uang (integer Rupiah).
- **Fase 5:** Pembayaran (tunai/non-tunai/split), Kas Awal/Akhir, Produk & Stok, Dashboard (termasuk `icon.png`), Laporan, & Notifikasi.
- **Fase 6:** Printer Thermal Bluetooth (`PS8B26090046`) & Cash Drawer RJ11 (status maks `[TERIMPLEMENTASI]` + checklist uji fisik).
- **Fase 7:** Backup & Restore Terenkripsi ke Google Drive (WorkManager + panduan OAuth).
- **Fase 8:** Penyempurnaan Tampilan Responsif (Smartphone & Tablet, Portrait & Landscape, simpan state).
- **Fase 9:** Pengujian Akhir seluruh skenario + Identitas Aplikasi (`icon.png` sebagai ikon APK & aset HD).
