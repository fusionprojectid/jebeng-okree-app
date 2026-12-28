package com.jebengokree.pos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.ui.theme.JopOutline
import com.jebengokree.pos.ui.theme.JopPrimary

private data class GuideSection(
    val title: String,
    val steps: List<String>
)

@Composable
fun UserGuideScreen(onBack: () -> Unit) {
    val sections = listOf(
        GuideSection(
            title = "1. Login & Sesi Kasir",
            steps = listOf(
                "Pilih akun Pemilik Warung atau Kasir, lalu masukkan 6 angka PIN.",
                "Sesi login bertahan otomatis 30 menit saat aplikasi diminimize atau layar diputar.",
                "Sebelum mulai jualan, buka menu Sesi Kasir di Home lalu masukkan Kas Awal (uang modal di laci).",
                "Saat warung tutup, buka Sesi Kasir -> Tutup Kasir lalu hitung uang tunai fisik untuk melihat selisih kas."
            )
        ),
        GuideSection(
            title = "2. Pesanan Makan di Tempat & Dibungkus",
            steps = listOf(
                "Buka tab Kasir -> pilih Meja yang berstatus Tersedia (atau tekan Dibungkus untuk takeaway).",
                "Masukkan nama pelanggan (opsional) lalu mulai pilih menu.",
                "Menu Seblak otomatis memunculkan pilihan Rasa, Level Pedas (+Rp0/+Rp1.000/+Rp2.000), dan Topping.",
                "Menu Minuman (Panas/Es) otomatis memunculkan pilihan Es atau Panas.",
                "Tekan tombol '-' di daftar pesanan untuk mengurangi item, atau tekan 'Dapur' untuk cetak tiket dapur tanpa harga.",
                "Jika pesanan dibatalkan, tekan 'Batal' dan isi alasannya (otomatis tercatat di Audit Log)."
            )
        ),
        GuideSection(
            title = "3. Pembayaran, Diskon & Split Bill",
            steps = listOf(
                "Tekan tombol Bayar -> pilih metode Tunai, QRIS, atau Transfer.",
                "Jika ada potongan harga, isi kolom Diskon (Rp) sebelum menyelesaikan pembayaran.",
                "Untuk patungan / bayar sebagian (Split Bill), ketik nominal sebagian lalu tekan 'Catat Bayar Sebagian'.",
                "Saat bayar QRIS, aplikasi otomatis mengubah 1 QRIS utama warung menjadi QRIS Dinamis sesuai nominal tagihan (dana tetap masuk 100% ke rekening QRIS utama Warung Jebeng Okree).",
                "Setelah lunas, meja otomatis kosong kembali dan laci kasir RJ11 terbuka otomatis khusus pembayaran Tunai."
            )
        ),
        GuideSection(
            title = "4. Pesanan Katering",
            steps = listOf(
                "Buka tab Katering -> tekan '+ Katering'.",
                "Isi nama pemesan, nomor WhatsApp, lalu pilih Tanggal (kalender) dan Jam Ambil/Antar.",
                "Masukkan menu katering, isi nasi kotak / rincian lauk (opsional), jumlah porsi, dan harga satuan -> tekan '+ Tambah ke Daftar Pesanan' (bisa lebih dari 1 menu).",
                "Pilih Ambil Sendiri (ongkir Rp0) atau Diantar (wajib isi alamat & ongkir), lalu isi DP jika ada.",
                "HP akan otomatis memunculkan notifikasi pengingat di bar atas Android pada H-1 dan 2 jam sebelum jadwal katering.",
                "Ketuk kartu katering untuk mencatat pelunasan, ubah status (Proses/Siap/Selesai), atau cetak struk."
            )
        ),
        GuideSection(
            title = "5. Cetak Struk, PDF & WhatsApp",
            steps = listOf(
                "Pasangkan (pair) printer Bluetooth terlebih dahulu di Pengaturan Bluetooth HP Android.",
                "Setiap tombol cetak (Cetak Struk, Cetak Ulang, Dapur, Test Print, Buka Laci Manual) akan menampilkan daftar perangkat Bluetooth yang terpasang di HP.",
                "Tekan 'Cetak PDF' untuk menyimpan/membagikan nota PDF, atau 'Share WhatsApp' untuk mengirim struk dalam bentuk gambar PNG langsung ke chat pelanggan."
            )
        ),
        GuideSection(
            title = "6. Transaksi, Buku Kas & Kasbon",
            steps = listOf(
                "Buka tab Transaksi di bagian bawah untuk melihat riwayat transaksi dan cetak ulang struk (rincian menu lengkap, laci tidak terbuka).",
                "Di sub-tab Buku Kas, tekan '+ Catat Pengeluaran Harian' untuk mencatat belanja pasar/gas/es batu agar saldo laci tetap akurat.",
                "Di sub-tab Kasbon, pantau seluruh nota yang belum lunas dan tekan 'Lunasi' untuk melanjutkan pembayaran."
            )
        ),
        GuideSection(
            title = "7. Produk, Laporan & Backup Data",
            steps = listOf(
                "Di tab Produk, Pemilik dapat menambah/edit menu, mengunggah foto dari galeri, menambah kategori, dan memperbarui stok.",
                "Di menu Laporan (Home), lihat grafik tren penjualan, Jam Sibuk (Peak Hours), Top 10 Menu Terlaris, serta ekspor Excel (CSV).",
                "Di tab Alat (Akun & Setelan), Pemilik dapat melakukan Backup/Restore file terenkripsi (.jopbak), upload/hapus 1 QRIS utama warung (otomatis menjadi QRIS Dinamis), mengubah Profil Warung (Simpan/Batal), tambah/edit kasir, ganti PIN, serta membuka 'Lihat Riwayat Audit Log' untuk memantau aktivitas sensitif.",
                "Di halaman Home, panel 'Notifikasi Proses Pesanan' menampilkan status nyata (pesanan belum bayar, sedang diproses, katering, dan stok menipis) yang bisa diketuk langsung."
            )
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Panduan Penggunaan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("JebengOkreePOS • Warung Jebeng Okree", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = onBack) { Text("Kembali") }
        }

        sections.forEach { section ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JopOutline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = JopPrimary
                    )
                    section.steps.forEach { step ->
                        Text(
                            text = "• $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
