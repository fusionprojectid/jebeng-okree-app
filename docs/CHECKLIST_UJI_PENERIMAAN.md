# Checklist Uji Penerimaan — JebengOkreePOS (JOP)

Cetak dokumen ini dan isi kolom **Lulus/Gagal** serta **Catatan** saat menguji di perangkat nyata.

## Contoh Data Uji & Angka Acuan
- **Pesanan Reguler:** 2x Nasi Goreng (@Rp25.000) + 1x Es Teh (@Rp5.000) = **Total Rp55.000**.
- **Split Payment:** QRIS **Rp20.000** + Tunai **Rp35.000** (uang diterima **Rp50.000** -> kembalian **Rp15.000**).
- **Katering Diantar:** Subtotal **Rp500.000** - Diskon **Rp25.000** + Ongkir **Rp20.000** = **Total Rp495.000**; DP **Rp200.000** -> **Sisa Rp295.000**.
- **Kas Shift:** Kas Awal **Rp200.000** + Penjualan Tunai **Rp35.000** - Pengeluaran Tunai **Rp10.000** = **Saldo Kas Seharusnya Rp225.000** (QRIS Rp20.000 tidak masuk laci).

| Skenario | Langkah | Hasil yang Diharapkan | Lulus/Gagal | Catatan |
| :--- | :--- | :--- | :--- | :--- |
| Makan di tempat | Pilih Meja 01, isi nama pelanggan (opsional), tambah item, simpan | Meja 01 berstatus Terisi, sesi aktif tercatat | | |
| Takeaway | Buat pesanan Takeaway, tambah item | Pesanan aktif tanpa mengunci meja | | |
| Tambah pesanan ke sesi sama | Buka Meja 01, tambah 1 item baru, kirim ke dapur | Item baru masuk batch baru, item lama tidak ganda | | |
| Pindah meja | Pindahkan Meja 01 ke Meja 02 | Meja 01 Tersedia, Meja 02 Terisi, riwayat utuh & tercatat di audit log | | |
| Pembayaran bertahap | Bayar Rp25.000 dari tagihan Rp55.000 | Sisa tagihan Rp30.000 tercatat | | |
| Split payment | Bayar QRIS Rp20.000 + Tunai Rp50.000 (untuk Rp35.000) | Lunas, kembalian Rp15.000, Meja otomatis Tersedia | | |
| Katering ambil sendiri | Buat katering Ambil Sendiri tanpa alamat | Ongkir otomatis Rp0 | | |
| Katering diantar + ongkir | Buat katering Diantar, isi alamat, ongkir Rp20.000 | Total Rp495.000 (contoh uji), alamat wajib | | |
| DP & pelunasan katering | Catat DP Rp200.000 lalu pelunasan Rp295.000 | Sisa awal Rp295.000, setelah pelunasan Rp0 | | |
| Nota reguler & katering | Buka preview & cetak nota reguler dan katering | Semua item, total, DP/sisa, alamat (jika diantar) tercetak rapi | | |
| Cetak ulang nota | Tekan Cetak Ulang pada nota lunas | Nota tercetak, **laci RJ11 TIDAK terbuka** | | |
| Pembayaran tunai | Catat pembayaran tunai baru | Nota tercetak & **laci RJ11 terbuka otomatis** | | |
| Pembayaran non-tunai | Catat pembayaran QRIS/Transfer | Nota tercetak & **laci RJ11 TIDAK terbuka** | | |
| Buka laci manual | Coba buka laci manual sebagai Kasir vs Pemilik | Kasir ditolak; Pemilik berhasil & tercatat di audit log | | |
| Kas awal, akhir, & selisih | Buka kas Rp200.000, tutup kas dengan uang fisik Rp225.000 | Selisih Rp0, non-tunai terpisah | | |
| Stok menipis & notifikasi | Kurangi stok di bawah batas minimum | Peringatan/notifikasi stok menipis muncul | | |
| Backup manual & otomatis | Jalankan backup manual & cek jadwal 00.00 WIB | File `.jopbak` terenkripsi & status backup tampil | | |
| Backup offline -> online | Matikan internet saat backup, lalu nyalakan lagi | Tertunda saat offline, berjalan saat online | | |
| Restore perangkat sama & baru | Restore file `.jopbak` dengan passphrase pemilik | Checksum valid, data pulih tanpa hilang | | |
| Koreksi pembayaran & audit log | Pemilik mengoreksi pembayaran | Tercatat di audit log lengkap dengan waktu & pengguna | | |
| Smartphone & Tablet (Portrait/Landscape) | Putar layar saat ada pesanan aktif | Tidak ada teks terpotong, state pesanan tetap utuh | | |
