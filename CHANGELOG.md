# Changelog — JOS Android (Jebeng Okree POS)

## [2.14.0] (versionCode 79) — 2026-12-20 17:40 WIB *(Sedang)*
- **Setup Wizard Instalasi Baru & Hapus Akun Default:** Saat aplikasi pertama kali diinstal (belum ada akun), tampil **Setup Wizard** untuk mengisi identitas warung dan membuat akun Admin pertama secara manual.
- **Input Manual Keyboard & Keyboard Angka untuk PIN:** Mengganti tombol `PinPad` di layar Login (dan Setup Wizard) dengan input keyboard HP manual serta `KeyboardType.NumberPassword` agar kolom PIN otomatis memunculkan keyboard angka saja.

## [2.13.1] (versionCode 78) — 2026-12-20 17:31 WIB *(Kecil)*
- **Stabilitas Cetak Bluetooth (Fix Karakter Acak / Buffer Overflow):** Memperkecil ukuran chunk pengiriman Bluetooth dari `512 byte` → **`128 byte`** dan memperbesar jeda antar-chunk dari `25 ms` → **`50 ms`** di `ThermalPrinter.kt` agar gambar raster (logo, WhatsApp, dan media sosial) tidak kehilangan/menggeser byte pada printer thermal 58mm (seperti RPP02N).

## [2.13.0] (versionCode 77) — 2026-12-20 15:29 WIB *(Rilis)*
- **Rilis Resmi APK Release (`v2.13.0`):** Ditandatangani dengan keystore rilis pribadi pemilik, memuat seluruh fitur terbaru termasuk auto-print thermal, buka cash drawer 1x setelah cetak struk lunas, QRIS dinamis + logo/identitas warung (bisa zoom layar penuh), ikon media sosial hitam-putih pada struk thermal, word wrap cerdas 32 karakter, login manual username & PIN (`admin` / `Yani`), serta tab **Pengaturan**.

## [2.13.0-debug] (versionCode 76) — 2026-12-20 15:10 WIB *(Sedang)*
- **Auto-Print Thermal & Buka Laci Setelah Selesaikan Pembayaran (Lunas):** Saat klik **Selesaikan Pembayaran (Lunas)**, aplikasi langsung masuk ke halaman **Transaksi Berhasil** (tampilan tetap), mencetak struk otomatis ke printer thermal Bluetooth terakhir, dan membuka **cash drawer 1 kali** tepat setelah struk selesai dicetak (khusus pembayaran **TUNAI**).

## [2.12.11-debug] (versionCode 75) — 2026-12-20 15:06 WIB *(Kecil)*
- **QRIS Dinamis + Logo & Identitas Warung (Bisa Diperbesar):** Kartu QRIS saat pembayaran kini menampilkan **logo, nama, alamat, dan WhatsApp warung** di atas kode QR berukuran lebih besar (`250dp` / `640px`). Ketuk kartu QRIS untuk membuka tampilan **layar penuh (zoom)** agar mudah di-scan di perangkat layar kecil.

## [2.12.10-debug] (versionCode 74) — 2026-12-20 14:53 WIB *(Kecil)*
- **Teks Pengembang di Pengaturan:** Memindahkan `Create with ❤️ by AI (Angga-Indra)` ke baris baru tepat di bawah teks versi/diagnostik dengan huruf **tebal (bold)** di halaman Pengaturan.

## [2.12.9-debug] (versionCode 73) — 2026-12-20 14:30 WIB *(Kecil)*
- **Posisi & Gaya Teks Pengembang:** Memindahkan kredit pengembang (`Create with ❤️ by AI (Angga-Indra)`) ke baris tepat di bawah nomor versi dengan huruf **tebal (bold)** di layar Login (Portrait & Landscape).

## [2.12.8-debug] (versionCode 72) — 2026-12-20 14:22 WIB *(Kecil)*
- **Perbaikan Cash Drawer Terbuka 2 Kali:** Menghapus pemicu buka laci ganda saat pesanan berhasil di `MainActivity.kt`, sehingga cash drawer hanya terbuka **1 kali saja** tepat setelah struk pembayaran **TUNAI** selesai dicetak.

## [2.12.7-debug] (versionCode 71) — 2026-12-20 14:17 WIB *(Kecil)*
- **Revisi Struk Dapur:** Menghapus tulisan `(Tanpa Harga)`, header toko, ucapan `Terima kasih`, dan footer media sosial pada struk dapur.
- **Word Wrap Cerdas 32 Karakter (Printer 58mm):** Pemenggalan baris di semua kalimat panjang diprioritaskan setelah tanda baca (`, . ; : ! ?` + spasi), lalu batas spasi antar kata.
- **Footer Media Sosial Adaptif:** Tetap maksimal 3 kolom per baris rata tengah, dan otomatis turun ke 2 atau 1 kolom bila nama akun panjang agar tidak terpotong di kertas 58mm.

## [2.12.6-debug] (versionCode 70) — 2026-12-20 13:43 WIB *(Kecil)*
- **Urutan Buka Cash Drawer Otomatis:** Memindahkan perintah buka laci RJ11 (`ESC p` Pin 2 & 5) ke bagian paling akhir setelah struk pembayaran selesai dicetak dan dipotong (hanya untuk pembayaran **TUNAI** dan bukan tiket dapur).

## [2.12.5-debug] (versionCode 69) — 2026-12-20 13:34 WIB *(Kecil)*
- **Prefix Order ID `JOP-` → `JOS-`:** Mengubah format Order ID pesanan baru menjadi `JOS-...` agar selaras dengan nama aplikasi **JOS**.

## [2.12.4-debug] (versionCode 68) — 2026-12-20 13:24 WIB *(Kecil)*
- **Hapus Duplikat Tanggal/Jam & Order ID di Footer Struk Thermal:** Menghilangkan cetak ulang tanggal/jam dan Order ID di bagian paling bawah struk karena informasinya sudah tampil di bagian atas struk.

## [2.12.3-debug] (versionCode 67) — 2026-12-20 13:11 WIB *(Kecil)*
- **Perbaikan Ikon Media Sosial di Struk Thermal Bluetooth:** Merender baris **WhatsApp** (bawah alamat) dan footer **Media Sosial 3 kolom** (IG, FB, TikTok, YouTube) sebagai gambar raster monochrome ESC/POS (`GS v 0`) sehingga ikon hitam-putih resmi ikut tercetak di printer thermal (bukan lagi huruf `IG:`, `FB:`, dll.).

## [2.12.2-debug] (versionCode 66) — 2026-12-19 00:39 WIB *(Kecil)*
- **Nama Tampilan Admin "Yani":** Mengubah nama tampilan akun `admin` menjadi **Yani** (termasuk migrasi otomatis untuk database lama).

## [2.12.1-debug] (versionCode 65) — 2026-12-19 00:26 WIB *(Kecil)*
- **Ubah Akun `pemilik` → `admin`:** Mengubah username & nama tampilan pemilik menjadi **`admin`** (`Admin`) termasuk migrasi otomatis database lama agar seragam dengan versi Desktop Windows.

## [2.12.0-debug] (versionCode 64) — 2026-12-18 23:35 WIB *(Sedang)*
- **Login Manual Username & PIN:** Mengubah layar Login (Portrait & Landscape) agar pengguna memasukkan **Username** dan **PIN 6 digit** secara manual tanpa menampilkan daftar tombol akun di layar login.

## [2.11.7-debug] (versionCode 63) — 2026-12-18 23:30 WIB *(Kecil)*
- **Label Tab "Pengaturan":** Mengubah nama tab navigasi bawah **Alat** menjadi **Pengaturan** agar seragam dengan versi Desktop Windows.

## [2.11.6-debug] (versionCode 62) — 2026-12-18
- **Kelola & Edit Kategori:** Tombol **Kategori** di halaman Produk kini membuka popup **Kelola Kategori Menu** untuk menambah, mengedit nama, dan menghapus kategori menu.
- **Simpan Pilihan Tampilan & Sort Produk:** Pilihan tampilan (Thumbnail Kotak / Baris) dan urutan (`A–Z`, `Z–A`, `Termurah`, `Termahal`) di halaman Produk kini tersimpan permanen di perangkat agar tidak kembali ke default.

## [2.11.5-debug] (versionCode 61) — 2026-12-18
- **Media Sosial 3 Kolom Per Baris & Tambah X / Website:** Menambahkan kolom **X / Twitter** dan **Website / Lainnya** di Profil Warung, serta menata daftar media sosial di footer struk menjadi **3 kolom per baris** (`(ikon) @ig | (ikon) fb | (ikon) @tiktok`) rata tengah.

## [2.11.4-debug] (versionCode 60) — 2026-12-18
- **Footer Struk Rata Tengah:** Menjadikan ucapan *"Terima kasih"* beserta daftar media sosial di bagian footer Preview Nota rata tengah, seragam dengan hasil cetak Thermal, PDF, dan Gambar WhatsApp.

## [2.11.3-debug] (versionCode 59) — 2026-12-18
- **Ikon Resmi Media Sosial Hitam-Putih:** Memasang 5 ikon hitam-putih seragam (`ic_social_wa`, `ic_social_tt`, `ic_social_fb`, `ic_social_ig`, `ic_social_yt`) dari gambar yang diberikan pada Header Login, Preview Nota, Struk PDF, dan Gambar WhatsApp.

## [2.11.2-debug] (versionCode 58) — 2026-12-18
- **Posisi & Logo Media Sosial di Struk:** WhatsApp tetap di bawah alamat lengkap dengan ikon WhatsApp, sedangkan Instagram, Facebook, YouTube, dan TikTok dipindahkan ke bagian paling bawah di bawah ucapan *"Terima kasih"* lengkap dengan logo vektor masing-masing platform (di PDF, Gambar WhatsApp, dan Preview Nota).

## [2.11.1-debug] (versionCode 57) — 2026-12-18
- **Penyesuaian Font `Bungee-Regular`:** Mengembalikan font isi aplikasi ke `SansSerif` agar bersih dan mudah dibaca, sementara font **`Bungee-Regular`** diterapkan khusus pada judul **Header APK**.

## [2.11.0-debug] (versionCode 56) — 2026-12-18
- **Font Aplikasi `Bungee-Regular`:** Memasang font `Bungee-Regular.ttf` ke tema tipografi aplikasi (`JopTypography`).
- **Thumbnail Otomatis Menu & Meja:** Menambahkan generator ilustrasi thumbnail otomatis sesuai nama menu (Seblak, Nasi, Lauk, Soto/Kuah, Topping, Kopi, Minuman Segar, Jamu, Air Mineral) yang tetap dapat diganti dengan foto galeri oleh admin, serta thumbnail ilustrasi nomor meja di layar Daftar Meja.
- **Upgrade Halaman Produk:** Menambahkan tombol **Sort** (`A–Z`, `Z–A`, `Termurah`, `Termahal`), **Display toggle** (Thumbnail Kotak vs Baris), dan tombol **Hapus** langsung di luar kartu produk dengan popup konfirmasi.

## [2.10.9-debug] (versionCode 55) — 2026-12-18
- **Media Sosial Warung (Instagram, Facebook, YouTube, TikTok):** Menambahkan 4 kolom opsional di **Profil Warung** (tab Alat). Hanya muncul di Header Login, Preview Nota, dan bagian bawah Struk Thermal / PDF / Gambar WhatsApp jika diisi.

## [2.10.8-debug] (versionCode 54) — 2026-12-18
- **Nama Aplikasi Baru (`JOS`):** Mengubah nama tampilan aplikasi (`app_name`) menjadi **`JOS`** (akronim *Jebeng Okree POS*). Package name (`com.jebengokree.pos`) dan seluruh data transaksi tetap sama.

## [2.10.7-debug] (versionCode 53) — 2026-12-18
- **Sinkronisasi Header Aplikasi dengan Profil Warung:** Begitu **Simpan** ditekan di tab Alat → Profil Warung, Nama Warung dan Alamat Warung di header atas seluruh tab langsung ikut diperbarui secara real-time tanpa perlu restart aplikasi.

## [2.10.6-debug] (versionCode 52) — 2026-12-18
- **Sinkronisasi Data Warung ke Seluruh Struk:** Perubahan Nama Warung, Alamat Warung, dan WhatsApp Warung di tab Alat → Profil Warung sekarang otomatis ikut berubah pada seluruh Struk Thermal, PDF, Gambar WhatsApp, Preview Nota, dan Header Login.

## [2.10.5-debug] (versionCode 51) — 2026-12-18
- **Pembaruan Panduan Pengguna (In-App):** Memperbarui layar **Panduan APK** di Home agar mencakup seluruh fitur terbaru: QRIS Dinamis otomatis, Isi Nasi Kotak & Notifikasi Pengingat Katering (H-1 / 2 jam), Audit Log Pemilik, Profil Warung (Simpan/Batal), dan Notifikasi Proses Pesanan di Dashboard.

## [2.10.4-debug] (versionCode 50) — 2026-12-18
- **Keyboard Title Case Otomatis:** Menerapkan `KeyboardCapitalization.Words` pada seluruh kolom input nama pelanggan (Meja & Dibungkus), nama pemesan & nama menu katering, nama/alamat warung, dan keterangan pengeluaran agar huruf awal tiap kata otomatis kapital.

## [2.10.3-debug] (versionCode 49) — 2026-12-18
- **Format Nomor Meja di Struk:** Menghilangkan kata "Meja" ganda sehingga tercetak rapi sebagai `Meja: 01`, `Meja: 02`, dst. di Thermal, PDF, Gambar WhatsApp, dan Preview Nota.

## [2.10.2-debug] (versionCode 48) — 2026-12-18
- **Urutan Tata Letak Struk Baru:** Menyeragamkan urutan header struk di Thermal, PDF, Gambar WhatsApp, dan Preview Nota menjadi: `Logo → Warung Jebeng Okree → Alamat → WA` → garis → `Meja & Pelanggan` → garis → `Tanggal/Jam, Nomor Struk, Order ID, Kasir` → garis → rincian item.

## [2.10.1-debug] (versionCode 47) — 2026-12-18
- **QRIS Dinamis Otomatis (1 QRIS Utama):** Unggah 1 gambar QRIS statis warung di Akun & Setelan; saat pembayaran QRIS, aplikasi otomatis mengubahnya menjadi **QRIS Dinamis** sesuai nominal tagihan (EMVCo + CRC-16) yang uangnya tetap masuk 100% ke rekening QRIS utama Warung Jebeng Okree.
- **Profil Warung (Simpan & Batal):** Seluruh istilah "Toko" diubah menjadi **"Warung"**, dan editing Nama/Alamat/WhatsApp Warung kini dilengkapi tombol **Simpan** dan **Batal** yang tersimpan permanen.

## [2.10.0-debug] (versionCode 46) — 2026-12-18
- **Layar Riwayat Audit Log (Khusus Pemilik):** Tombol **Lihat Riwayat Audit Log** di tab Alat (Akun & Setelan) khusus akun Pemilik untuk memantau catatan permanen seluruh aktivitas sensitif (login, void/batal pesanan, pindah meja, bayar sebagian, buka laci manual, ubah PIN/kasir).
- **Notifikasi Pengingat Jadwal Katering (Status Bar Android):** Layanan latar belakang (`CateringReminderWorker`) yang otomatis memunculkan notifikasi berbunyi di status bar HP pada **H-1** dan **2 jam sebelum** jadwal ambil/antar katering aktif.

## [2.9.9-debug] (versionCode 45) — 2026-12-18
- **Optimasi Ukuran APK & Ringan di RAM:**
  - Kompresi & penyesuaian resolusi seluruh aset PNG (`jop_icon`, `jop_receipt_logo`, `jop_header_icon`, `ic_launcher`) ke ukuran optimal Android.
  - Optimasi pemuatan foto produk di `PosOrderScreen` dengan downsampling otomatis (`inSampleSize`) agar daftar 73+ menu lebih ringan dan hemat RAM.
  - Pembersihan 28 file APK lama dengan perubahan kecil di folder `dist\`.

## [2.9.8-debug] (versionCode 44) — 2026-12-18
- **Isi Nasi Kotak / Rincian Lauk Katering:** Menambahkan kolom manual **Isi Nasi Kotak / Rincian Lauk (Opsional)** pada setiap item pesanan katering (mis. nasi putih, ayam betutu, urap, sambal, kerupuk) yang otomatis tersimpan dan tampil di kartu katering, popup kelola, serta Struk Thermal, PDF, dan WhatsApp.

## [2.9.7-debug] (versionCode 43) — 2026-12-18
- **Tombol Panduan APK di Home:** Menambahkan kartu **Panduan APK** di Dashboard Home yang membuka layar panduan lengkap penggunaan seluruh fitur (Login & Sesi Kasir, Pesanan/Seblak/Dapur, Pembayaran/Diskon/Split Bill, Katering, Cetak Struk/PDF/WhatsApp, Buku Kas/Kasbon, Produk/Laporan/Backup) secara offline.

## [2.9.6-debug] (versionCode 42) — 2026-12-14
- **Notifikasi Dashboard Akurat Sesuai Proses Pesanan:** Menambahkan panel **Notifikasi Proses Pesanan** real-time di Dashboard yang menampilkan status nyata: **Pesanan Belum Bayar** (beserta total sisa tagihan), **Pesanan Sedang Diproses**, **Katering Dalam Persiapan**, **Katering Siap Diambil/Dikirim**, **Katering Belum Lunas**, dan **Stok Menu Menipis**—masing-masing dapat diketuk langsung menuju layar terkait.

## [2.9.5-debug] (versionCode 41) — 2026-12-14
- **Pemilih Kalender & Jam Antar Katering:** Mengganti input teks tanggal katering dengan tombol **Pilih Tanggal** (`DatePickerDialog`) dan **Pilih Jam** (`TimePickerDialog` 24 jam) yang otomatis tersimpan ke jadwal pesanan dan tampil di kartu serta struk.

## [2.9.4-debug] (versionCode 40) — 2026-12-14
- **Rincian Item & Jumlah Porsi Katering:** Form katering sekarang mendukung input banyak item menu (nama menu, jumlah porsi, harga satuan) dengan perhitungan subtotal otomatis, jadwal tanggal/jam ambil/kirim, catatan khusus acara, tombol status lengkap (`Proses`, `Siap`, `Selesai`), serta rincian item lengkap pada Struk Thermal, PDF, dan WhatsApp. Popup katering diseragamkan menggunakan `JopBottomSheetPopup`.

## [2.9.3-debug] (versionCode 39) — 2026-12-14
- **Perbaikan Kritis Force Close Saat Pilih Menu Non-Seblak:** Memperbaiki `StackOverflowError` (rekursi tak terbatas) di `PosOrderScreen.handleProductClick()` ketika memilih menu selain Seblak dan Minuman `(Panas/Es)`.

## [2.9.2-debug] (versionCode 38) — 2026-12-14
- **Wajib Pilih Perangkat Bluetooth Paired untuk Semua Aksi Printer:** Tombol **Test Print Struk** dan **Buka Laci Manual (RJ11)** di Akun & Setelan kini juga membuka popup daftar perangkat Bluetooth yang *paired* di HP—seragam dengan Print Langsung, Cetak Ulang, dan Tiket Dapur.

## [2.9.1-debug] (versionCode 37) — 2026-12-14
- **Perbaikan Kritis Perhitungan Total Seblak & Topping:** Memperbaiki *race condition* saat menambahkan menu Seblak beserta banyak topping sekaligus. Total dan subtotal sesi kini selalu dihitung ulang langsung dari `SUM(subtotal)` seluruh item di database agar 100% akurat.

## [2.9.0-debug] (versionCode 36) — 2026-12-14
### Rilis Besar Pengembangan Fitur F&B Warung
- **Popup Varian & Topping Seblak / Minuman (Panas/Es):** Mengetuk menu Seblak langsung memunculkan pilihan Rasa (`Pedas Manis`, `Pedas Gurih`, `Goreng`), Level Pedas (`Lvl 1 +0`, `Lvl 2 +Rp1.000`, `Lvl 3 +Rp2.000`), dan checklist Topping Seblak dengan perhitungan harga otomatis. Mengetuk minuman `(Panas/Es)` memunculkan pilihan `Es` / `Panas`.
- **Struk Dapur (Tiket Dapur Tanpa Harga):** Tombol **Dapur** di layar pesanan untuk mencetak daftar menu + varian/level khusus koki tanpa harga dan tanpa membuka laci kasir.
- **Diskon Transaksi, Split Bill / Bayar Sebagian, & Void Pesanan:** Mendukung diskon nominal, pembayaran bertahap / patungan antar metode bayar (Tunai/QRIS/Transfer), serta pembatalan pesanan (Void) dengan alasan wajib yang tercatat di Audit Log.
- **Input Pengeluaran Harian (Buku Kas):** Tombol `+ Catat Pengeluaran Harian` (Belanja Bahan / Operasional / Kurir) yang otomatis memotong saldo kas laci saat tutup shift.
- **Buku Kasbon / Piutang Pelanggan:** Sub-tab **Kasbon** di menu Transaksi untuk memantau seluruh nota belum lunas dan tombol **Lunasi** langsung ke layar pembayaran.
- **Analisis Jam Sibuk (Peak Hours) & Top 10 Menu Terlaris:** Ditambahkan pada layar **Laporan**.

## [2.8.15-debug] (versionCode 35) — 2026-12-14
- **Share WhatsApp Dalam Bentuk Gambar (PNG):** Tombol **WhatsApp / Share WhatsApp** kini menghasilkan dan mengirim gambar struk PNG resolusi tinggi (`image/png`) lengkap dengan logo, rincian menu, dan garis putus-putus—langsung tampil sebagai gambar di chat WhatsApp pelanggan (tombol **Cetak PDF** tetap menghasilkan PDF).

## [2.8.14-debug] (versionCode 34) — 2026-12-14
- **Tab Transaksi di Navigasi Bawah:** Menambahkan tab **Transaksi** (Riwayat Transaksi & Buku Kas) langsung di bilah navigasi bawah (`NavigationBar`) dan sisi (`NavigationRail`) agar kasir/pemilik bisa membuka riwayat & cetak ulang dengan satu ketukan.

## [2.8.13-debug] (versionCode 33) — 2026-12-14
- **Tata Letak Jenis Cetak Ulang:** Memindahkan keterangan `(Makan di Tempat)` / `(Dibungkus)` ke baris baru di bawah `Jenis: Cetak Ulang` agar rapi di kertas 58mm maupun PDF.

## [2.8.12-debug] (versionCode 32) — 2026-12-14
- **Hemat Kertas Struk Thermal:** Lebihan feed kertas di bagian bawah struk dikurangi setengahnya (menjadi 2 baris kosong + `ESC d 2`) agar pas di pemotong kertas tanpa boros.

## [2.8.11-debug] (versionCode 31) — 2026-12-14
- **Perataan Harga Struk Thermal:** Seluruh harga item, ongkos kirim, total, bayar, kembalian/sisa, serta baris tanggal & nomor struk pada hasil cetak printer thermal kini rata kiri-kanan (item di kiri, nominal di kanan, lebar 32 karakter/58mm) seperti tampilan PDF.

## [2.8.10-debug] (versionCode 30) — 2026-12-14
- **Rincian Menu Lengkap Saat Cetak Ulang:** Cetak ulang transaksi dari Riwayat sekarang mengambil seluruh item menu dari database dan menampilkannya lengkap per menu (`qty x harga = subtotal`), beserta nomor meja, nama pelanggan, kasir, dan metode bayar—bukan hanya `Total Pesanan`.

## [2.8.9-debug] (versionCode 29) — 2026-12-14
- **Perbaikan Cetak Struk Thermal Penuh:** Pengiriman data ESC/POS sekarang dilakukan bertahap (chunk 512 byte + jeda buffer) agar struk tidak terpotong di tengah jalan, dilengkapi baris tanggal/jam + nomor transaksi di bagian bawah serta extra paper feed (`ESC d 4`).
- **Perbaikan Buka Laci Otomatis (RJ11):** Perintah buka laci otomatis (`ESC p` pin 0 & pin 1) dikirim saat pembayaran **Tunai** selesai (ke printer terakhir yang tersimpan) maupun saat mencetak struk baru pembayaran Tunai. Cetak ulang nota dan pembayaran non-tunai (QRIS/Transfer) tetap tidak membuka laci.

## [2.8.8-debug] (versionCode 28) — 2026-12-14
- **Pilih Perangkat Bluetooth Saat Cetak Struk:** Menambahkan popup daftar perangkat Bluetooth yang terhubung/terpasang di HP saat menekan tombol **Cetak Struk** (di layar Transaksi Berhasil & Preview Nota), lengkap dengan permintaan izin Bluetooth Android 12+, simpan printer terakhir, dan cetak ESC/POS + logo monokrom (`240px`).

## [2.8.7-debug] (versionCode 27) — 2026-12-14
- **Logo Struk Diperbesar:** Ukuran logo monokrom di struk PDF diperbesar menjadi `116px` (dari `68px`) dengan tinggi halaman otomatis disesuaikan, dan di Preview Nota menjadi `112.dp` (dari `64.dp`).

## [2.8.6-debug] (versionCode 26) — 2026-12-14
- **Hapus Meja:** Menambahkan tombol hapus pada kartu meja yang berstatus `Tersedia` (tidak sedang dipakai), dilengkapi popup konfirmasi. Penomoran `+ Meja` otomatis melanjutkan dari nomor meja tertinggi agar tidak duplikat.

## [2.8.5-debug] (versionCode 25) — 2026-12-14
- **Header Aplikasi:** Ukuran logo maskot di header diperbesar menjadi `52.dp` (bingkai `58.dp`).

## [2.8.4-debug] (versionCode 24) — 2026-12-14
- **QRIS Statis Warung:** Menambahkan tombol **`Hapus QRIS`** di Akun & Setelan untuk menghapus gambar QRIS yang sudah diunggah.

## [2.8.3-debug] (versionCode 23) — 2026-12-14
- **Pembaruan Aset Logo:**
  - Ikon aplikasi (`ic_launcher`) dan logo header di dalam aplikasi (`jop_header_icon`) menggunakan gambar maskot baru (gambar 1), sementara layar Login tetap mempertahankan logo sebelumnya (`jop_icon`).
  - Seluruh struk (Preview Nota, PDF, WhatsApp) menggunakan logo monokrom hitam-putih khusus struk (`jop_receipt_logo`, gambar 2).

## [2.8.2-debug] (versionCode 22) — 2026-12-14
- **Title Case Nama Menu:** Input `Nama Produk *` otomatis menggunakan `KeyboardCapitalization.Words` (Title Case).
- **Sesi Login Bertahan 30 Menit:** Saat aplikasi diminimize, berpindah aplikasi, atau ditutup sementara lalu dibuka lagi dalam 30 menit, pengguna tidak perlu login PIN ulang (tombol **Keluar** manual tetap langsung logout).

## [2.8.1-debug] (versionCode 21) — 2026-12-14
- **Tahan Rotasi (Tidak Kembali Login):** Menyimpan `loggedInUserId` dengan `rememberSaveable` sehingga saat HP/tablet diputar (*portrait* <-> *landscape*), sesi login dan halaman aktif tetap utuh.
- **Tampilan Login Landscape 2 Kolom:** Pada orientasi *landscape*, logo & alamat tampil di sisi kiri dan tombol akun + `PinPad` tampil utuh di sisi kanan tanpa terpotong.

## [2.8.0-debug] (versionCode 20) — 2026-12-14
- **Backup & Restore Lokal (`.jopbak`):** Tombol Backup manual dan Restore dari file `.jopbak` di Akun & Setelan (khusus Pemilik) dengan dekripsi AES-GCM, validasi header SQLite, dan backup otomatis database aktif sebelum menimpa.
- **Upload & Tampil Gambar QRIS Toko:** Pemilik dapat mengunggah gambar QRIS warung di Akun & Setelan; saat kasir memilih metode bayar **QRIS**, kode QR otomatis tampil besar di layar untuk discan pembeli.
- **Catatan Pesanan / Pilihan Rasa Seblak:** Pill catatan cepat (`Pedas Manis`, `Pedas Gurih`, `Goreng`, `Es sedikit`) di layar Kasir yang otomatis terlampir pada item pesanan dan struk.

## [2.7.0-debug] (versionCode 19) — 2026-12-14
- **3 Fitur Kasir Harian (`PosOrderScreen`):**
  - Kotak **Cari Menu** & chip **Filter Kategori** (`Semua`, `Menu Nasi`, `Seblak`, `Topping Seblak`, dll.).
  - Tombol **`-`** pada tiap baris pesanan untuk mengurangi/menghapus item sebelum bayar (otomatis mengembalikan stok & menghitung ulang total).
  - Tombol **`Pindah`** pada pesanan Makan di Tempat untuk memindahkan sesi ke meja lain yang tersedia (`JopBottomSheetPopup` + audit log).

## [2.6.0-debug] (versionCode 18) — 2026-12-14
- **Opsi Tambah Meja:** Menambahkan tombol `+ Meja` di Daftar Meja untuk menambah nomor meja baru secara otomatis (`Meja 16`, `Meja 17`, dst.).
- **Dashboard Lebih Ringkas:** Menggabungkan kartu ber-fungsi sama menjadi 7 kartu utama yang unik tanpa duplikasi.
- **Navigasi Tombol Back & Konfirmasi Keluar:** Menekan tombol Back Android kini kembali ke layar/tab sebelumnya; saat di Home muncul dialog konfirmasi *"Keluar Aplikasi?"*.
- **Kredit Pengembang:** Diperbarui menjadi `Create with ❤️ by AI (Angga-Indra)`.

## [2.5.0-debug] (versionCode 17) — 2026-12-14
- **Daftar Menu Resmi Warung Jebeng Okree (`DefaultMenuSeeder`):** Memasukkan seluruh 12 kategori (`Menu Nasi`, `Ayam & Lauk`, `Soto, Rawon & Kesrut`, `Seblak`, `Level Pedas Seblak`, `Topping Seblak`, `Teh & Jeruk`, `Minuman Sachet`, `Minuman Segar`, `Minuman Tradisional`, `Kopi`, `Air Mineral`) beserta seluruh 73 item menu dan harganya secara otomatis & idempoten.

## [2.4.6-debug] (versionCode 16) — 2026-12-14
- **Titik Ribuan Otomatis Menyeluruh:** Memasang `ThousandSeparatorTransformation` pada seluruh input nominal/harga di aplikasi (Pembayaran, Harga Jual & Modal Produk, Subtotal/Diskon/Ongkir/DP/Bayar Katering, serta Modal Awal & Tutup Kasir).

## [2.4.5-debug] (versionCode 15) — 2026-12-14
- **Popup di Tengah Layar:** `JopBottomSheetPopup` dipindah ke tengah layar (`Alignment.Center`, sudut membulat 4 sisi) agar form tidak pernah tertutup keyboard saat mengetik di semua versi Android.
- **Titik Ribuan Otomatis:** Menambahkan `ThousandSeparatorTransformation` agar input nominal uang otomatis menampilkan titik ribuan (misal `60.000`).

## [2.4.4-debug] (versionCode 14) — 2026-12-14
- **Halaman Login:** Logo diperbesar lagi menjadi `190.dp` dan ukuran teks alamat & WhatsApp diperbesar (`largeText = true`).

## [2.4.3-debug] (versionCode 13) — 2026-12-14
- **Latar Belakang Login Blur (Android 7–15):** Menambahkan `BlurBitmapHelper` agar latar belakang logo di halaman Login benar-benar blur di Android 11 (bukan hanya Android 12+), dipadukan dengan lapisan terang lembut sehingga seluruh tombol (`Pemilik`, `Kasir`, `PinPad`) tetap kontras dan jelas terlihat.

## [2.4.2-debug] (versionCode 12) — 2026-12-14
- **Thumbnail Menu:** Diubah menjadi persegi penuh (`aspectRatio(1f)`) dengan skala `ContentScale.Fit` agar gambar menu tampil utuh tanpa terpotong.

## [2.4.1-debug] (versionCode 11) — 2026-12-14
- **Perbaikan Popup & Keyboard:** Menambahkan `decorFitsSystemWindows = true`, `.imePadding()`, `.navigationBarsPadding()`, `.verticalScroll()`, dan `widthIn(max = 520.dp)` pada `JopBottomSheetPopup` agar seluruh popup otomatis bergeser ke atas mengikuti keyboard saat mengetik dan tetap rapi di layar tablet.

## [2.4.0-debug] (versionCode 10) — 2026-12-14
- **Backup Otomatis Harian ke Lokal:** `DailyBackupWorker` aktif dijadwalkan otomatis saat aplikasi dibuka (`JebengOkreeApp`) untuk menyimpan salinan database terenkripsi (`jop_backup_YYYYMMDD.jopbak`) ke penyimpanan lokal perangkat setiap hari (tetap berjalan offline).
- **Rombak Halaman Login:** Latar belakang logo besar blur, logo & alamat di atas pemilih user/PIN diperbesar (`160.dp`), serta penambahan teks versi (`v2.4.0-debug`) dan nama pengembang (**Indra Prasetya**).

## [2.3.1-debug] (versionCode 9) — 2026-12-14
- **Edit Kasir (Pemilik):** Pemilik kini dapat mengedit nama dan PIN 6 digit kasir yang sudah ada langsung dari **Akun & Setelan**.

## [2.3.0-debug] (versionCode 8) — 2026-12-14
- **Layar Pilih Menu Kasir (`PosOrderScreen`):**
  - Menampilkan **thumbnail gambar menu** yang sudah diunggah (baik di mode kotak-kotak maupun daftar).
  - Menambahkan tombol ubah tampilan **Kotak-kotak (`Grid`) / Daftar (`List`)**.
  - Menambahkan pengurutan menu: **A–Z**, **Z–A**, **Termurah**, dan **Termahal**.
  - Menambahkan barisan **Rekomendasi Menu Terlaris** di atas daftar menu.

## [2.2.1-debug] (versionCode 7) — 2026-12-14
- **Perbaikan Struk:** Menu yang sama dan dipesan lebih dari 1 kali kini otomatis digabung menjadi satu baris (`2 x Rp 15.000 = Rp 30.000`), serta margin bawah PDF diperbaiki agar tanggal/jam tidak terpotong.
- **Notifikasi:** Menghilangkan teks notifikasi `Pembayaran TUNAI lunas!` di atas layar.
- **Tata Letak Seragam:** Semua tab (Home, Kasir, Katering, Produk, Alat) kini memiliki susunan yang sama persis: Header merah marun -> Banner Backup -> Konten per tab di dalam lembar pojok membulat (*rounded*).

## [2.2.0-debug] (versionCode 6) — 2026-12-14
- Menambahkan fitur **Tambah & Filter Kategori Menu** di daftar Produk serta di form Tambah/Edit Produk (`JopBottomSheetPopup`).
- Menambahkan dokumentasi `CHANGELOG.md`.

## [2.1.0-debug] (versionCode 5) — 2026-12-14
### Tampilan & Navigasi
- Tema merah marun & emas diturunkan dari logo asli **Warung Jebeng Okree** (`icon.png`).
- Header atas dan tab navigasi bawah (`NavigationBar` / `NavigationRail` Multi-Android) diseragamkan berwarna merah marun.
- Layar Login baru dengan logo besar (`136.dp`), alamat, WhatsApp, pilihan akun dinamis, dan keypad angka **`PinPad`**.
- Dashboard / Home baru dengan banner **Backup & Cadangan Data** dan **Grid 2 Kolom `MENU UTAMA`** (10 kartu menu).
- Seluruh popup (Meja, Pembayaran, Preview Nota, Tutup Kasir, Ganti PIN, Tambah Kasir, Tambah Kategori) diseragamkan menggunakan **`JopBottomSheetPopup`** dengan gestur geser ke bawah (*swipe down*) untuk menutup dan efek blur/scrim di belakang.

### Fitur Baru & Perbaikan
- **Multi-Kasir & PIN 6 Digit:** Pemilik dapat menambah banyak kasir dengan nama & PIN 6 digit berbeda di **Akun & Setelan** (`pemilik: 123456`, `kasir: 654321`), serta mengubah PIN Pemilik/Kasir. Akun Kasir otomatis dibatasi pada pengaturan sensitif.
- **Produk & Kategori:** Layar penuh Tambah/Edit Produk dengan unggah foto dari galeri HP, Harga Jual/Modal, SKU, Barcode, Switch Lacak Stok & Produk Aktif, **Kelola & Filter Kategori**, serta Ekspor CSV.
- **Pembayaran & Transaksi Berhasil:** Popup pembayaran dengan metode Tunai/QRIS/Transfer + tombol nominal cepat + hitung kembalian otomatis, dilanjutkan layar **Transaksi Berhasil**.
- **Struk Printer Thermal, PDF, & WhatsApp:** Tata letak struk ber-logo di tengah atas, garis putus-putus penuh kiri–kanan, tinggi kertas PDF pas, rincian 2 baris per item (mendukung berapa pun jumlah menu), serta aturan info khusus:
  - Makan di Tempat: Nomor Meja + Nama Pelanggan + Pesanan (meja otomatis kosong setelah dibayar).
  - Dibungkus: Nama Pelanggan + Pesanan.
  - Katering: Nama Pemesan + Telp + Alamat & Ongkir (jika diantar) + Pesanan + DP/Sisa.
- **Buka/Tutup Kasir Terpisah:** Layar khusus `Sesi Kasir` di luar Setelan dengan perhitungan selisih kas memakai `PaymentAndShiftCalculator`.
- **Laporan & Diagram Batang:** Ringkasan Penjualan, Pemasukan, Pengeluaran, toggle Transaksi/Cashflow, filter periode, diagram batang offline, dan ekspor CSV.

## [2.0.1] (versionCode 3) — 2026-12-14
- Perbaikan crash saat login dengan PIN kosong (`SecurityUtils` & `LoginResult`).

## [2.0.0] (versionCode 2) — 2026-12-13
- Inisialisasi proyek bersih Kotlin, Jetpack Compose, Room (`jebeng_okree_pos.db` v2 dengan `MIGRATION_1_2`), dan 14 unit test otomatis.

## [1.0.0] (versionCode 1)
- Versi referensi awal (`app-debug.apk`).
