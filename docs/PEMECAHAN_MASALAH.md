# Pemecahan Masalah — JebengOkreePOS (JOP)

1. **Printer Bluetooth (`PS8B26090046`) Tidak Terhubung:**
   - Pastikan printer menyala, kertas terpasang, dan sudah di-*pair* di Pengaturan Bluetooth Android.
   - Pastikan izin Bluetooth (*Nearby Devices*) diaktifkan untuk aplikasi JebengOkreePOS.
2. **Cash Drawer RJ11 Tidak Terbuka:**
   - Pastikan kabel RJ11 terpasang kencang ke port printer.
   - Buka **Pengaturan -> Printer & Laci**, lalu sesuaikan **Pin (0 atau 1)** dan **Durasi Pulsa (t1/t2 ms)** sesuai spesifikasi laci fisik.
   - Ingat: laci hanya terbuka otomatis pada pembayaran **Tunai baru** (bukan QRIS/Transfer/Cetak Ulang).
3. **Backup Gagal:**
   - Periksa koneksi internet dan ruang penyimpanan perangkat.
   - Jika offline, backup otomatis akan tertunda dan dicoba ulang saat internet kembali aktif.
4. **Izin Bluetooth Ditolak (Android 12+):**
   - Buka **Pengaturan HP -> Aplikasi -> JebengOkreePOS -> Izin -> Perangkat di Sekitar (Nearby Devices)** -> pilih **Izinkan**.
