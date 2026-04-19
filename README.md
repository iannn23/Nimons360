# Tugas Besar 1 IF3210 Pengembangan Aplikasi Piranti Bergerak

## Deskripsi Aplikasi

Nimons360 merupakan aplikasi mobile berbasis **Kotlin Android Native** yang memungkinkan pengguna untuk mengelola dan berinteraksi dengan fitur *family system* secara real-time.

Setelah login, pengguna dapat melihat dan mengelola daftar family yang dimiliki maupun yang tersedia. Pengguna juga dapat bergabung atau keluar dari sebuah family menggunakan family code yang telah disediakan. Selain itu, Nimons360 memungkinkan pengguna untuk membuat family baru serta mengakses halaman detail dari setiap family.

Aplikasi juga menyediakan fitur peta yang memungkinkan pengguna untuk melihat lokasi anggota family secara real-time menggunakan WebSocket. Untuk meningkatkan kemudahan akses, pengguna dapat melakukan pin pada family tertentu agar dapat dengan cepat ditemukan kembali dengan data pin tersebut disimpan secara lokal menggunakan SQLite melalui Room Database. Pengguna juga dapat mengelola informasi profil mereka melalui halaman profile yang tersedia.

Selain fitur utama tersebut, aplikasi mendukung autentikasi berbasis token untuk menjaga keamanan akses pengguna. Aplikasi juga mampu mendeteksi kondisi koneksi internet (network sensing) dan memberikan notifikasi ketika perangkat tidak terhubung ke jaringan. Sinkronisasi lokasi dilakukan secara real-time menggunakan WebSocket serta memanfaatkan GPS dan sensor orientasi perangkat untuk menampilkan posisi dan arah pengguna secara akurat pada peta.

## Teknologi & Library yang Digunakan

### Bahasa & Framework
- Kotlin (Android Native)
- XML Layout (UI utama)

### Android Jetpack Components
- ViewModel
- LiveData / StateFlow
- Navigation Component
- Room Database (SQLite abstraction)

### Library Eksternal (Third-Party)
* **Osmdroid**: Menampilkan peta interaktif dan marker lokasi (`MapFragment`).
* **Coil**: Memuat gambar/ikon dari URL secara asinkron (`FamilyDetailActivity`, `IconAdapter`).
* **Retrofit & OkHttp**: Menangani komunikasi jaringan REST API (`RetrofitClient`, `ApiService`).
* **OkHttp WebSocket**: Mengelola koneksi *real-time* untuk sinkronisasi lokasi (`WebSocketManager`).

### Google & AndroidX Jetpack
* **Play Services Location**: Mengambil data GPS/lokasi pengguna secara akurat (`MapFragment`).
* **Room Database**: ORM SQLite untuk menyimpan data lokal seperti daftar *Pin Family* (`AppDatabase`, `FamilyDao`).
* **ViewModel & LiveData**: Memisahkan logika bisnis dan mengelola *state* UI secara dinamis (Semua *ViewModel*).
* **ViewBinding**: Menghubungkan UI (XML) ke kode Kotlin dengan aman (Semua *Activity* & *Fragment*).
* **Material Components**: Elemen UI standar seperti *BottomSheet* dan *Chips* (`ProfileActivity`, `MapFragment`).

## Screenshot Aplikasi

Berikut adalah dokumentasi visual antarmuka dari aplikasi Nimons360:

| Halaman Login | Halaman Home | Halaman Peta (Maps) |
| :---: | :---: | :---: |
| <img src="screenshots/login.jpeg" width="250"> | <img src="screenshots/home_page.jpeg" width="250"> | <img src="screenshots/map.jpeg" width="250"> |
| **Halaman Profil** | **Halaman Families** | **Halaman Detail Family** |
| <img src="screenshots/profile.jpeg" width="250"> | <img src="screenshots/families_page.jpeg" width="250"> | <img src="screenshots/family_detail.jpeg" width="250"> |
| **Multi User Status** | **Network Sensing** | **Buat Family** |
| <img src="screenshots/multi_user_status.jpeg" width="250"> | <img src="screenshots/network_sense.png" width="250"> | <img src="screenshots/create_family.png" width="250"> |


*(Catatan: Pastikan meletakkan file gambar Anda di dalam folder `screenshot/` sesuai dengan nama file pada tabel di atas)*

## Pembagian Kerja Anggota Kelompok

**Kode Kelompok: PET**

| NIM | Nama | Pembagian Kerja |
| :--- | :--- | :--- |
| 13523131 | Ahmad Wafi Idzharulhaqq | Navbar, Families, Home, Maps, Network Sensing, OpenAPI, Family Management, Routing |
| 13523134 | Sebastian Enrico Nathanael | Auth (Login, Logout), Profile (Edit Name, Logout), Home, Maps, UI optimizing(Navbar, All Page) |
| 13523159 | Anas Ghazi Al Gifari | Auth, Network Sensing, Themes, Testing |

## Estimasi Waktu Pengerjaan

| NIM | Waktu Persiapan (Jam) | Waktu Pengerjaan (Jam) |
| :--- | :---: | :---: |
| 13523131 | 2 | 48 |
| 13523134 | 2 | 48 |
| 13523159 | 2 | 48 |

## Autentikasi

- Login menggunakan endpoint: `POST /api/login`
- Token expired (401) akan mengarahkan user ke halaman login

## Fitur Real-Time (WebSocket)

- Update lokasi pengguna secara live
- Broadcast lokasi antar anggota family
- Auto remove user jika tidak update lokasi > 5 detik
- Menampilkan informasi user (nama, email, lokasi, baterai)

## Cara Menjalankan

1. Clone repository.
2. Buka project menggunakan Android Studio.
3. Tunggu proses Sync Gradle hingga selesai.
4. Jalankan aplikasi di emulator atau device Android fisik.
5. Pastikan koneksi internet (Wi-Fi/Mobile Data) dan GPS aktif saat mencoba fitur peta.
