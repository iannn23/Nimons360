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

## Pembagian Kerja Anggota Kelompok

Kode Kelompok: PET
| NIM | Nama | Pembagian Kerja |
|------|------|----------------|
| 13523131 | Ahmad Wafi Idzharulhaqq |Navbar, Families, Maps, Network Sensing|
| 13523134 | Sebastian Enrico Nathanael |Auth (Login, Logout), Profile (Edit Name, Logout), Home, UI optimizing|
| 13523159 | Anas Ghazi Al Gifari |  |

## Estimasi Waktu Pengerjaan

| NIM | Waktu Persiapan | Waktu Pengerjaan |
|--------------|----------------|------------------|
| 13523131 |  |  |
| 13523134 |  |  |
| 13523159 |  |  |

## Autentikasi

- Login menggunakan endpoint: `POST /api/login`
- Token expired (401) akan mengarahkan user ke halaman login

## Fitur Real-Time (WebSocket)

- Update lokasi pengguna secara live
- Broadcast lokasi antar anggota family
- Auto remove user jika tidak update lokasi > 5 detik
- Menampilkan informasi user (nama, email, lokasi, baterai)

## Cara Menjalankan

1. Clone repository
2. Buka project menggunakan Android Studio
3. Sync Gradle
4. Jalankan aplikasi di emulator atau device fisik
5. Pastikan koneksi internet aktif
