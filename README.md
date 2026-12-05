# Kabin — Launcher Head Unit Topway TS10S

**Kabin** adalah aplikasi *launcher* Android minimalis dan fungsional berbahasa Indonesia yang dirancang khusus untuk head unit mobil **Topway TS10S** (layar lebar *landscape*). Antarmukanya mengadopsi tata letak kokpit satu layar ala [CleanDash](https://github.com/donnyyu/CleanDash) yang dibangun sepenuhnya menggunakan **Material Design 3 (Jetpack Compose)** dengan tema gelap pekat ramah mata saat berkendara malam.

---

## Fitur Utama

### 1. Kokpit Satu Layar & *Driver Rail* Setir Kanan (RHD)
- **Orientasi *Landscape* Imersif**: Dioptimalkan untuk layar head unit 9"–10" dengan mode layar penuh (*edge-to-edge* & bilah sistem otomatis tersembunyi).
- ***Driver Rail* Sisi Kanan (RHD)**: Navigasi utama (*Beranda*, *Aplikasi*, *Setelan*) serta **3 slot pintasan cepat** berada di sisi kanan agar mudah dijangkau pengemudi setir kanan—dapat dipindah ke sisi kiri (LHD) kapan saja.
- **Skala Layar Adaptif**: Dilengkapi pilihan skala tampilan (*Auto TS10S*, *Tablet*, *Normal*, *Besar*) agar proporsi kartu dan tombol sentuh (minimal `48dp`) tetap nyaman di berbagai resolusi head unit.

### 2. Widget Fungsional Beranda
- **Jam Digital Besar & Tanggal Indonesia**: Tipografi jam yang jelas dengan format 24 jam atau 12 jam. Tekan lama kartu jam (atau ketuk ikon palet) untuk membuka menu cepat gaya tema, posisi *Driver Rail*, dan reset ubin.
- **Info Cuaca Lokal Otomatis**: Mengambil suhu, kondisi cuaca, dan nama wilayah sekitar secara otomatis menggunakan **Open-Meteo API** (tanpa perlu *API key*) dan *Geocoder* perangkat. Ketuk bilah cuaca untuk memperbarui manual.
- **Speedometer GPS Digital**: Menampilkan kecepatan aktual (`km/j` atau `mph`) melalui `LocationManager`, indikator status kunci GPS, arah kompas, bilah *gauge* 20 segmen animasi, serta metrik sekunder (**Kecepatan Maks** / **Jarak Tempuh**) yang bisa diganti dengan sekali ketuk atau direset.
- **Kontrol Media Aktif (*Sedang Diputar*)**: Menampilkan judul lagu, artis, nama aplikasi sumber, dan sampul album melalui *Notification Listener* lokal, lengkap dengan tombol Sebelumnya, Putar/Jeda, dan Berikutnya. Bila akses info lagu belum diaktifkan, tombol kontrol tetap bekerja langsung melalui `AudioManager` sistem.
- **Ubin Pintar (*Smart Tiles*) Bergaya CleanDash**:
  - 1 ubin lebar utama **Navigasi** + 6 ubin fungsi (**Musik**, **Radio**, **Bluetooth**, **CarPlay / AA**, **Equalizer**, **Setelan Mobil**).
  - Otomatis mendeteksi aplikasi relevan yang terpasang pada head unit.
  - Ubin yang belum menemukan aplikasi akan tampil redup—ketuk untuk langsung memilih aplikasi pengganti, atau **tekan lama** ubin/slot dock mana pun untuk mengganti atau mengembalikan ke deteksi otomatis.

### 3. Tema Material Design 3
Tersedia 4 preset tema gelap khusus kabin mobil serta dukungan **Warna Dinamis (Material You)** untuk Android 12+:
1. **Obsidian Halo** — Hitam pekat dengan aksen biru es lembut.
2. **Instrumen Amber** — Panel instrumen gelap beraksen amber hangat.
3. **Driver Rail** — Grafit minimalis dengan aksen perak sian.
4. **Kartu Tonal M3** — Ubin berwarna tonal M3 lembut berdasarkan kategori.

### 4. Laci Aplikasi & Pengaturan Head Unit
- **Semua Aplikasi**: Pencarian cepat, filter *Semua* / *Favorit*, serta tekan lama aplikasi untuk menyematkan ke *Favorit*, *Ubin Beranda*, *Dock Samping*, atau membuka *Info Aplikasi*.
- **Pengaturan Kabin**: Pintasan langsung untuk menetapkan Kabin sebagai *Launcher Utama* (tanpa menghapus launcher bawaan), pengaturan *Layar Tetap Menyala*, pemutar musik bawaan, status izin lokasi & media, serta reset semua ubin.

---

## Panduan Penggunaan di Topway TS10S

1. **Pasang APK** Kabin pada head unit Topway TS10S.
2. Buka **Setelan → Launcher Utama → Pilih Launcher**, lalu pilih **Kabin** sebagai layar beranda bawaan.
3. Aktifkan **Izin Lokasi GPS & Cuaca** agar speedometer GPS dan cuaca lokal berjalan otomatis.
4. *(Opsional)* Aktifkan **Akses Info Lagu (Now Playing)** pada *Setelan* agar judul lagu, artis, dan sampul album dari Spotify, YouTube Music, atau pemutar lokal tampil langsung di beranda.
5. **Kustomisasi Cepat**:
   - **Tekan lama kartu jam** untuk mengganti tema atau memindah *Driver Rail* (Kanan/Kiri).
   - **Tekan lama ubin beranda atau ikon dock** untuk mengganti aplikasi yang ditautkan.

---

## Arsitektur & Teknologi

| Komponen | Teknologi |
| --- | --- |
| Bahasa & UI | Kotlin, Jetpack Compose, Material Design 3 |
| Arsitektur | MVVM dengan `ViewModel` & `StateFlow` |
| Penyimpanan Preferensi | Jetpack DataStore (`Preferences DataStore`) |
| Jaringan & Cuaca | Retrofit, OkHttp, Moshi, Open-Meteo API |
| Tipografi | Space Grotesk & Plus Jakarta Sans (font lokal) |
| Minimum / Target SDK | `minSdk 24` (Android 7.0) / `targetSdk 36` |
| Application ID | `com.aistudio.kabinlauncher.vtmqrx` |

---

## Izin Aplikasi

Kabin hanya meminta izin minimal sesuai fungsi yang digunakan:
- `INTERNET` & `ACCESS_NETWORK_STATE` — Mengambil data cuaca lokal dari Open-Meteo.
- `ACCESS_FINE_LOCATION` & `ACCESS_COARSE_LOCATION` — Mengukur kecepatan GPS, arah kompas, jarak tempuh, dan lokasi cuaca saat aplikasi digunakan.
- `BIND_NOTIFICATION_LISTENER_SERVICE` *(opsional, diaktifkan manual oleh pengguna)* — Membaca metadata lagu dan sampul album yang sedang diputar.
- Visibilitas paket menggunakan deklarasi `<queries>` untuk *intent* `MAIN` / `LAUNCHER` (tanpa memerlukan izin `QUERY_ALL_PACKAGES`).
