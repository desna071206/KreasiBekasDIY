# KreasiBekas DIY (versi 2: logo + gambar 42 ide)

Database & API ada di folder `2_XAMPP_htdocs` (di luar folder proyek ini).

## 1. Backend (XAMPP)
1. Jalankan XAMPP (Apache + MySQL).
2. Salin folder `kreasibekas` (dari `2_XAMPP_htdocs`) ke `C:\xampp\htdocs\kreasibekas`.
3. phpMyAdmin -> tab **Import** -> pilih `kreasibekas/database/kreasibekas.sql` -> Go.
4. Tes: http://localhost/kreasibekas/api/crafts.php (harus keluar JSON, ada kolom "image").

## 2. Android
1. Android Studio -> Open -> folder `KreasiBekasDIY` -> tunggu Gradle sync.
2. Emulator: langsung Run. HP asli: ubah `API_URL` di `CraftRepository.kt` ke IP laptop.
3. Gambar kerajinan ada di `app/src/main/res/drawable-nodpi/craft_01.png ... craft_42.png`
   (angka = id di tabel `crafts`, kolom `image`). Logo: `logo_kreasibekas.png` dan `mipmap-*`.
