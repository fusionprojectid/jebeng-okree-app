# Catatan Keamanan — Fase Rilis (Langkah 2)

## 1. Perubahan Keamanan yang Diterapkan
1. **`debuggable` dinonaktifkan pada rilis:** `AndroidManifest.xml` tidak mencantumkan `android:debuggable="true"`, sehingga build `release` otomatis non-debuggable.
2. **`allowBackup="false"`:** Mencegah sistem backup Android menyalin database `jebeng_okree_pos.db` ke cloud tanpa enkripsi aplikasi.
3. **Kredensial ter-hash:** `UserEntity.pinHash` menggunakan `PBKDF2WithHmacSHA256` dengan salt acak 16-byte (`SecurityUtils`), tanpa password/kunci hardcoded di log.
4. **Backup Terenkripsi:** `BackupCrypto` menggunakan `AES-256-GCM` dengan kunci dari passphrase pemilik (tidak disimpan bersama file backup), memungkinkan restore di perangkat baru.
5. **Minify & Shrink Resource (`release`):** `isMinifyEnabled = true` dan `isShrinkResources = true` diaktifkan di `app/build.gradle.kts` dengan aturan `proguard-rules.pro` untuk Room, Coroutines, dan modul Printer.

## 2. Risiko yang Tersisa
- **Uji pasca-shrink belum dijalankan:** Build `release` dengan R8/ProGuard harus diuji ulang di Android Studio/perangkat nyata (`[MENUNGGU DIJALANKAN OLEH PEMILIK]`) untuk memastikan tidak ada kelas Room/Bluetooth yang terhapus.
- **Passphrase backup:** Jika pemilik lupa passphrase backup, file `.jopbak` tidak dapat didekripsi.
