# Panduan Build dan Pasang — JebengOkreePOS (JOP)

## 1. Cara Membangun Ulang APK
### Melalui Android Studio
1. Buka folder `d:\Jebeng-Okree-POS` di Android Studio.
2. Tunggu proses **Sync Gradle** selesai.
3. Pilih menu **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

### Melalui Baris Perintah (Windows PowerShell)
```powershell
$env:GRADLE_USER_HOME = "d:\Jebeng-Okree-POS\.gradle"
.\gradlew.bat clean assembleDebug
```
Hasil APK berada di `app\build\outputs\apk\debug\app-debug.apk`.

## 2. Cara Memasang ke HP / Tablet
- **Via Kabel USB (`adb`):**
  ```powershell
  adb install -r app\build\outputs\apk\debug\app-debug.apk
  ```
- **Via Salin File APK:** Salin `app-debug.apk` ke HP/tablet, buka file tersebut, lalu aktifkan **"Izinkan instalasi dari sumber tidak dikenal"** jika diminta.

## 3. PERINGATAN DATA (Tanda Tangan Debug Berbeda)
> [!WARNING]
> APK lama di perangkat memakai kunci tanda tangan debug yang berbeda. Jika pemasangan gagal dengan pesan `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, satu-satunya cara memasang APK baru adalah **uninstall aplikasi lama terlebih dahulu**, yang **MENGHAPUS DATA LAMA**.
- **Langkah aman:** Ekspor/backup data dari aplikasi lama sebelum uninstall, atau gunakan **perangkat uji terpisah** untuk percobaan pertama.

## 4. Izin Android 12/13+ & Pairing Printer
1. **Bluetooth (Android 12+):** Buka *Pengaturan > Aplikasi > JebengOkreePOS > Izin > Perangkat di Sekitar (Nearby Devices)* -> **Izinkan**.
2. **Kamera & Notifikasi (Android 13+):** Izinkan saat diminta atau melalui menu *Izin Aplikasi*.
3. **Pairing Printer `PS8B26090046`:** Pasangkan (*pair*) printer terlebih dahulu melalui **Pengaturan Bluetooth Android**, baru pilih printer tersebut di dalam aplikasi.
