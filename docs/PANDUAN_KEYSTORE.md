# Panduan Keystore — JebengOkreePOS (JOP)

Keystore adalah "kunci tanda tangan" aplikasi. Anda membuatnya **sendiri**, di luar folder proyek. Saya (asisten) tidak membuat keystore dan tidak boleh mengetahui password-nya.

> [!CAUTION]
> Jika file `.jks` ATAU passwordnya hilang, aplikasi **tidak bisa di-update**. Satu-satunya jalan adalah uninstall lalu pasang ulang, dan itu **menghapus data lokal** di perangkat. Jangan tempel password ke chat AI, dan jangan commit ke git.

## a. Membuat keystore
1. Buat folder di luar proyek: `C:\JOP-Kunci`
2. Buka PowerShell, jalankan (satu baris):
```powershell
& "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\keytool.exe" -genkeypair -v -keystore C:\JOP-Kunci\jop-release.jks -alias jop -keyalg RSA -keysize 2048 -validity 9125
```
(`keytool` juga ada di `C:\Program Files\Android\Android Studio\jbr\bin\`.)
3. Pertanyaan yang muncul dan cara mengisinya:
   - **Enter keystore password / Re-enter**: buat password kuat, catat di tempat aman.
   - **What is your first and last name?**: nama Anda atau `Warung Jebeng Okree`.
   - **Organizational unit / Organization**: `Warung Jebeng Okree`.
   - **City / State / Country code**: kota, provinsi, `ID`.
   - **Is ... correct?**: ketik `yes`.
   - **Enter key password for <jop>**: tekan Enter agar sama dengan password keystore (disarankan, lebih sederhana).

## b. Membuat `keystore.properties`
1. Di folder proyek `d:\Jebeng-Okree-POS`, salin `keystore.properties.example` menjadi `keystore.properties`.
2. Isi nilainya sendiri:
```properties
storeFile=C:/JOP-Kunci/jop-release.jks
storePassword=PASSWORD_ANDA
keyAlias=jop
keyPassword=PASSWORD_ANDA
```
3. Penulisan path Windows: pakai garis miring biasa `C:/JOP-Kunci/...`, ATAU backslash ganda `C\:\\JOP-Kunci\\jop-release.jks` (titik dua pada format `.properties` harus di-escape bila memakai backslash). Garis miring biasa paling mudah.
4. `keystore.properties` sudah ada di `.gitignore`; jangan dihapus dari sana.

## c. Cadangan (WAJIB)
- Simpan file `jop-release.jks` **dan** password di minimal **dua tempat terpisah** di luar repositori (misalnya flashdisk + penyimpan password/cloud pribadi terenkripsi).
- Uji bahwa salinan cadangan bisa dibuka (langkah d) dari lokasi cadangan.

## d. Verifikasi keystore
```powershell
& "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\keytool.exe" -list -v -keystore C:\JOP-Kunci\jop-release.jks -alias jop
```
Anda akan diminta password. Pastikan muncul `Alias name: jop`, `Key algorithm: RSA`, `Key size: 2048`, dan masa berlaku sampai sekitar 25 tahun ke depan.

## e. Setelah siap
Beri tahu saya bahwa **keystore dan keystore.properties sudah siap** (tanpa menyebut password). Saya akan melanjutkan build release dan verifikasinya.

Bila `keystore.properties` belum ada, perintah `assembleRelease` akan berhenti dengan pesan: *"keystore.properties tidak ditemukan, ikuti docs/PANDUAN_KEYSTORE.md"*.
