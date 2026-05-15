# 02 — Scope

> _Yang tidak dibuat sama pentingnya dengan yang dibuat._

---

## 1. Tujuan Dokumen Ini

Dokumen ini mengunci **apa yang akan dibuat di Embun versi tugas** dan **apa yang tidak akan dibuat**, lengkap dengan alasannya. Bila muncul ide fitur baru di tengah pengembangan, ide tersebut harus diadu dengan dokumen ini terlebih dahulu. Bila tidak ada di dalam daftar IN, jawabannya default-nya adalah tidak.

Scope yang dipilih: **Tier 2 — Sweet Spot.**

---

## 2. Daftar Fitur IN — Yang Akan Dibuat

### 2.1. Fitur Inti (Wajib)

#### F-01. Mencatat Entri Harian
- Pengguna memilih **mood** dari preset (lihat F-02)
- Pengguna menulis **refleksi singkat** (text bebas, tanpa batas karakter keras tapi UI mendorong pendek)
- Pengguna menambahkan **tag opsional** (lihat F-04)
- Tanggal entri default = hari ini, tetapi dapat diubah ke tanggal lain (untuk mengisi hari yang terlewat)
- **Satu entri per tanggal** — bila tanggal sudah punya entri, pengguna diarahkan ke mode edit, bukan membuat duplikat

#### F-02. Sistem Mood
Preset 7 mood, tetap (tidak dapat ditambah/diubah pengguna di versi tugas ini):

| Mood | Warna | Catatan |
|---|---|---|
| Senang | Coral terang | Perasaan positif aktif |
| Tenang | Peach lembut | Perasaan positif tenang |
| Biasa | Krem netral | Tidak ada dominasi perasaan |
| Lelah | Mauve redup | Energi rendah, tidak negatif |
| Cemas | Ungu pucat | Negatif aktif, gelisah |
| Sedih | Biru senja | Negatif tenang |
| Marah | Merah bata | Negatif intens |

*Palet detail akan dikunci di `06_UI_DESIGN.md`.*

#### F-03. Membaca Entri Lama
- Halaman utama menampilkan timeline entri (terbaru di atas)
- Setiap entri di-card berisi: tanggal, mood (warna + label), preview refleksi (potong di ~80 karakter)
- Tap card → halaman detail entri lengkap

#### F-04. Sistem Tag
- Pengguna dapat menambah tag bebas saat menulis entri (contoh: `kampus`, `pai`, `keluarga`, `tugas`)
- Tag disarankan dari daftar tag yang pernah dipakai (autocomplete sederhana)
- Tidak ada batas jumlah tag per entri (tapi UI mendorong ≤ 3)

#### F-05. Edit & Hapus Entri
- Edit: ubah mood, refleksi, tag (tanggal tidak dapat diubah)
- Hapus: dengan konfirmasi dialog
- Tidak ada fitur _undo_ — penghapusan permanen (sesuai prinsip "jujur": pilihan punya konsekuensi)

#### F-06. Halaman Kalender (Heatmap)
- Tampilan bulanan grid 7×n
- Setiap tanggal diwarnai sesuai mood entri hari itu
- Tanggal tanpa entri ditampilkan netral (tidak ditandai sebagai "gagal" atau "terlewat")
- Tap tanggal → buka detail entri (atau halaman create bila belum ada)
- Navigasi bulan sebelumnya / berikutnya

#### F-07. Halaman Statistik Bulanan
- Distribusi mood bulan ini dalam bentuk visual sederhana (bar chart horizontal atau donat kecil)
- Mood paling dominan bulan ini
- Total entri bulan ini
- **Tidak ada "skor" atau "rating" perasaan secara keseluruhan** — karena bertentangan dengan prinsip "jujur"

#### F-08. Pencarian Entri
- Pencarian berdasarkan kata kunci di teks refleksi
- Filter berdasarkan tag
- Filter berdasarkan mood
- Hasil pencarian ditampilkan dalam format yang sama dengan timeline utama

---

### 2.2. Fitur Pendukung (Wajib untuk Kelengkapan UX)

#### F-09. Onboarding Singkat
- Maksimal 3 layar saat pertama buka apk
- Menjelaskan filosofi singkat ("Embun adalah jeda singkat di akhir hari")
- Tidak ada login, tidak ada akun
- Dapat di-skip

#### F-10. Pengaturan Minimal
- Tema gelap / terang (mengikuti sistem secara default)
- Hapus semua data (dengan konfirmasi ganda)
- Tentang apk (versi, lisensi, kredit)

#### F-11. Empty States
- Saat belum ada entri: halaman beranda menampilkan ilustrasi minimal + ajakan halus
- Saat hasil pencarian kosong: pesan ramah, bukan teknis ("Tidak ada catatan dengan kata ini")
- Saat kalender bulan kosong: tetap tampil grid kalender, hanya saja semua tanggal netral

---

## 3. Daftar Fitur OUT — Yang TIDAK Akan Dibuat

Setiap baris berisi fitur yang dipotong + alasannya. Daftar ini bersifat **defensif** — bila ada anggota tim, dosen, atau diri sendiri yang mengusulkan fitur ini, dokumen ini menjadi rujukan untuk menolak.

| Fitur Dipotong | Alasan |
|---|---|
| **Streak / counter hari berurutan** | Bertentangan dengan prinsip "tenang" dan "jujur". Membuat pengguna merasa gagal saat lewat. |
| **Notifikasi pengingat harian** | Bertentangan dengan prinsip "tenang" — Embun tidak menagih. Mungkin masuk di versi pasca-tugas. |
| **AI prompt / refleksi terpandu** | Bertentangan dengan filosofi diam Embun. Juga akan memerlukan API eksternal. |
| **Cloud sync / akun pengguna** | Janji privasi #1: data tidak keluar dari perangkat. |
| **Berbagi entri ke sosial media** | Embun sengaja sendirian. |
| **Foto / gambar per entri** | Menambah kompleksitas teknis (storage, permission kamera/galeri) tanpa nilai filosofis cukup. |
| **Audio note / voice journaling** | Sama seperti di atas, plus menambah ukuran apk signifikan. |
| **Export PDF / backup file** | Awalnya di Tier 3, dipotong karena scope. Mungkin masuk versi pasca-tugas. |
| **Custom mood (pengguna bikin mood sendiri)** | Menambah kompleksitas data model & UI. Preset 7 sudah cukup. |
| **Sub-tag / hierarchical tag** | Tag flat sudah cukup untuk pengelompokan ringan. |
| **Goal setting / mood target** | Bertentangan dengan prinsip "jujur" — Embun tidak menargetkan perubahan. |
| **Grafik tahunan / multi-bulan** | Statistik bulanan saja cukup. Grafik tahunan menambah kompleksitas chart library. |
| **Reminder berbasis lokasi** | Tidak relevan dengan filosofi Embun. |
| **Widget home screen** | Menambah kompleksitas Android (AppWidget API) tanpa nilai inti. Mungkin pasca-tugas. |
| **Quotes harian / wisdom** | Membuat Embun terasa seperti _another self-help app_. |
| **Multi-bahasa** | Bahasa Indonesia saja untuk versi tugas. |
| **In-app purchase / fitur premium** | Tidak relevan, ini tugas kuliah. |

---

## 4. Aturan Penambahan Fitur di Tengah Pengembangan

Bila muncul ide fitur baru yang **tidak ada di daftar IN**, jalankan tes berikut sebelum menambahkannya:

1. **Tes Filosofi.** Apakah fitur ini mendukung salah satu dari tiga nilai inti (Tenang, Singkat, Jujur)? Bila tidak, **tolak**.
2. **Tes Scope.** Apakah fitur ini dapat selesai dalam ≤ 1 hari kerja vibe coding tanpa mengorbankan polish fitur yang sudah ada? Bila tidak, **tolak atau pindahkan ke versi pasca-tugas**.
3. **Tes Diferensiasi.** Apakah fitur ini akan ditemukan di Daylio/Reflectly/Stoic? Bila ya, tanyakan: apakah versinya di Embun akan secara jelas berbeda dan lebih baik? Bila tidak, **tolak**.

Bila lolos ketiga tes, tambahkan ke daftar IN dengan kode F-baru dan dokumentasikan alasannya di sini.

---

## 5. Definisi "Selesai" untuk Versi Tugas

Embun versi tugas dianggap selesai bila:

1. Semua fitur F-01 sampai F-11 berfungsi tanpa _crash_ pada emulator Android 10–14
2. UI sudah diimplementasikan sesuai panduan di `06_UI_DESIGN.md` (bukan placeholder default Android)
3. Data tersimpan persisten antar sesi (Room berfungsi)
4. Tidak ada _hardcoded_ teks dalam bahasa selain Indonesia
5. Apk dapat di-build menjadi APK debug dan terinstal di perangkat fisik
6. Repositori GitHub berisi commit history yang rapi (bukan satu _bulk commit_)
7. Dokumentasi `.md` di repo ter-update sesuai kondisi akhir kode
8. Dapat dipresentasikan dalam waktu ≤ 10 menit dengan demo langsung

---

## 6. Hal yang Boleh "Cukup Bagus" vs Harus "Sangat Bagus"

Untuk menjaga waktu, dokumen ini juga memberi sinyal di mana boleh berkompromi:

### Harus Sangat Bagus (Polish Tinggi)
- **Halaman create/edit entri** — ini layar paling sering dilihat, harus terasa intim
- **Animasi pemilihan mood** — moment paling emosional di apk
- **Kalender heatmap** — _signature feature_, harus terlihat indah
- **Tipografi keseluruhan** — kalau ini gagal, semua filosofi runtuh

### Boleh Cukup Bagus (Polish Standar)
- **Pengaturan** — fungsional saja
- **Onboarding** — 3 layar sederhana, tidak perlu animasi rumit
- **Tentang apk** — text-only halaman boleh
- **Dialog konfirmasi** — pakai Material Dialog standar yang sudah disetel temanya

Aturan ini menjadi panduan saat _trade-off_ waktu muncul. Polish dialihkan ke layar yang lebih penting bila waktu mepet.
