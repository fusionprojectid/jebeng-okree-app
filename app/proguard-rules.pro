# ===== Aturan R8/ProGuard JebengOkreePOS =====

# Room: entity, DAO, dan database dibuat/diakses lewat kelas hasil KSP + refleksi
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
-dontwarn androidx.room.paging.**

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# WorkManager: Worker dibuat lewat refleksi (nama kelas disimpan WorkManager di database-nya sendiri)
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Printer Bluetooth/ESC-POS: antarmuka dan implementasi dijaga agar nama stabil untuk diagnostik
-keep class com.jebengokree.pos.printer.** { *; }

# Atribut untuk stacktrace yang bisa dibaca (nama file/baris), tanpa membocorkan data
-keepattributes SourceFile,LineNumberTable,Signature,*Annotation*
-renamesourcefileattribute SourceFile

# Catatan: ML Kit barcode dan CameraX TIDAK ada di dependensi proyek ini (belum dipakai),
# sehingga tidak ada aturan keep untuk keduanya. Tambahkan bila fitur pemindai ditambahkan nanti.
