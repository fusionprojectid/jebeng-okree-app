# Daftar Known Issues — JebengOkreePOS (JOP)

1. **Gradle Wrapper Belum Tersedia di Terminal:** Build & unit test belum dieksekusi di lingkungan terminal ini; harus dijalankan melalui Android Studio.
2. **Printer `PS8B26090046` & Cash Drawer RJ11 Belum Diuji Fisik:** Protokol ESC/POS dan perintah pulsa RJ11 (`ESC p`) menunggu pengujian langsung oleh pemilik.
3. **Backup Google Drive Otomatis:** Menggunakan mode manual (Share/SAF ke Drive) terlebih dahulu karena OAuth Google Cloud Console belum dikonfigurasi.
4. **Keterbatasan WorkManager:** Jadwal backup harian target 00.00 WIB dapat bergeser karena *Doze mode* Android.
