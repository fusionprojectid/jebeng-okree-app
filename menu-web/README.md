# Daftar Menu Web — Warung Jebeng Okree (GitHub Pages)

Halaman web statis responsif (HP, tablet, & PC) berisi seluruh daftar menu **Warung Jebeng Okree** dengan tema warna & identitas yang sama persis dengan aplikasi kasir **JOS (Jebeng Okree POS)**.

## Fitur
- Tema warna identik POS (`#C62828` merah, `#F6F2EE` krem hangat, font header `Bungee-Regular`).
- Pencarian menu & filter kategori interaktif.
- Info pilihan **Rasa & Level Pedas Seblak**.
- Keranjang estimasi pesanan + tombol **Pesan via WhatsApp** otomatis (`+62 812-5245-4186`).

## Cara Upload ke GitHub Pages
1. Buat repository baru di GitHub (mis. `menu-jebeng-okree`), atau upload isi folder `menu-web/` ini ke root repository tersebut.
2. Pastikan file `index.html`, `styles.css`, `app.js`, dan folder `assets/` berada di root branch `main`.
3. Buka **Settings → Pages → Build and deployment → Branch: `main` / `/ (root)` → Save**.
4. Tunggu ±1 menit, halaman menu siap dibuka di `https://<username>.github.io/<nama-repo>/`.

## Mengubah Daftar Menu & Harga
Edit array `MENU_GROUPS` di file `app.js` lalu commit/push kembali ke GitHub.
