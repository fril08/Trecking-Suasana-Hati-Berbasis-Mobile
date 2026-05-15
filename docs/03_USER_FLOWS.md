# 03 — Alur Pengguna

> _Cara terbaik memahami sebuah apk adalah dengan menjalaninya, bukan membacanya._

---

## 1. Tujuan Dokumen Ini

Dokumen ini memetakan **alur pengguna** (user flow) untuk setiap skenario penting di Embun. Bukan mockup visual — itu di `06_UI_DESIGN.md`. Yang dipetakan di sini adalah **urutan langkah, transisi, dan keputusan** yang dilewati pengguna.

Bagian akhir dokumen berisi **diagram peta layar (screen map)** untuk visualisasi keseluruhan.

---

## 2. Daftar Layar (Screen Inventory)

Sebelum membahas flow, ini daftar layar yang ada di Embun. Total **9 layar utama** + beberapa dialog.

| Kode | Layar | Tipe | Tujuan |
|---|---|---|---|
| S-01 | Splash | Activity | Pintu masuk apk, branding singkat |
| S-02 | Onboarding | Activity | 3 layar penjelasan filosofi (first launch only) |
| S-03 | Beranda (Timeline) | Fragment | Daftar entri terbaru |
| S-04 | Kalender | Fragment | Heatmap bulanan |
| S-05 | Statistik | Fragment | Distribusi mood & ringkasan bulanan |
| S-06 | Pengaturan | Fragment | Tema, hapus data, tentang |
| S-07 | Create/Edit Entri | Activity | Layar paling penting — input mood, refleksi, tag |
| S-08 | Detail Entri | Activity | Tampilan entri tunggal (read-only mode dulu) |
| S-09 | Pencarian | Activity | Search bar + filter mood/tag |

Catatan: S-03 sampai S-06 berada di dalam satu Activity utama dengan bottom navigation (4 tab).

---

## 3. Alur Utama (Happy Paths)

### Flow A — Pertama Kali Buka Apk
1. Pengguna tap ikon Embun di home screen Android
2. **S-01 Splash** muncul ~1 detik (logo + tagline halus)
3. Karena ini first launch, lanjut ke **S-02 Onboarding**
4. Layar 1 onboarding: _"Selamat datang di Embun."_ + ilustrasi minimal
5. Swipe / tap "Lanjut" → Layar 2: _"Singkat. Jeda satu menit di akhir hari."_
6. Swipe / tap "Lanjut" → Layar 3: _"Mulai catat hari ini."_ + tombol "Mulai"
7. Tap "Mulai" → langsung ke **S-07 Create/Edit Entri** (mode create, tanggal = hari ini)
8. Alternatif: tap "Lewati" di sudut atas onboarding → langsung ke **S-03 Beranda** dalam keadaan kosong (empty state)

### Flow B — Buka Apk Sehari-hari (Sudah Pernah Pakai)
1. Pengguna tap ikon Embun
2. **S-01 Splash** muncul ~1 detik
3. Langsung ke **S-03 Beranda** menampilkan timeline entri sebelumnya
4. Beranda menampilkan **floating action button (FAB)** "+" di kanan bawah untuk catat hari ini
5. Bila entri hari ini sudah ada, FAB tetap ada tetapi mengarah ke mode edit entri hari ini

### Flow C — Catat Entri Baru (Skenario Inti)
1. Dari **S-03 Beranda**, pengguna tap FAB "+"
2. Buka **S-07 Create/Edit Entri** dalam mode create
3. Layar menampilkan:
   - Header: "Hari ini, [tanggal]"
   - 7 mood (icon + label) tersusun grid 2 baris
   - Field teks refleksi (placeholder: _"Tuliskan harimu, sepanjang yang dibutuhkan."_)
   - Field tag (chip-style input dengan autocomplete)
   - Tombol "Simpan" di bawah
4. Pengguna tap salah satu mood → mood terpilih membesar / berwarna, lainnya redup
5. Pengguna mengetik refleksi (opsional)
6. Pengguna menambah tag (opsional)
7. Pengguna tap "Simpan"
8. Animasi singkat penyimpanan (~400ms)
9. Kembali ke **S-03 Beranda**, entri baru muncul di atas timeline dengan animasi fade-in halus

### Flow D — Membaca Entri Lama
1. Dari **S-03 Beranda**, pengguna scroll timeline
2. Tap salah satu card entri
3. Buka **S-08 Detail Entri** menampilkan: tanggal lengkap (dengan hari), mood besar (icon + label + warna penuh), refleksi lengkap, tag, dan tombol overflow di kanan atas
4. Tap tombol overflow → menu: "Edit" atau "Hapus"
5. Tap "Edit" → buka **S-07** dalam mode edit dengan data terisi
6. Tap "Hapus" → muncul dialog konfirmasi → bila Ya: kembali ke **S-03**, entri hilang dengan animasi fade-out

### Flow E — Mengisi Hari yang Terlewat
1. Dari **S-04 Kalender**, pengguna melihat ada beberapa tanggal yang netral (tidak terisi)
2. Tap tanggal yang netral → buka **S-07** dalam mode create dengan tanggal = tanggal yang dipilih
3. Header layar berubah jadi: "[Hari], [tanggal]" (bukan "Hari ini")
4. Setelah simpan, kembali ke **S-04 Kalender**, tanggal tersebut sekarang berwarna sesuai mood

### Flow F — Edit Entri Hari Ini
1. Dari **S-03 Beranda**, pengguna tap entri hari ini di puncak timeline
2. Buka **S-08 Detail Entri**
3. Tap "Edit" → buka **S-07** dalam mode edit
4. Pengguna mengubah mood/refleksi/tag
5. Tap "Simpan" → kembali ke **S-08** dengan data ter-update

### Flow G — Menjelajahi Kalender
1. Dari bottom navigation, tap tab "Kalender" → buka **S-04 Kalender**
2. Default: tampil bulan ini
3. Setiap tanggal yang punya entri berwarna sesuai mood-nya; tanggal tanpa entri ditampilkan netral
4. Tap chevron kiri / kanan di header → navigasi bulan sebelumnya / berikutnya
5. Tap salah satu tanggal yang berwarna → buka **S-08 Detail Entri** untuk tanggal tersebut
6. Tap tanggal netral → buka **S-07** mode create untuk tanggal tersebut (lihat Flow E)

### Flow H — Melihat Statistik
1. Dari bottom navigation, tap tab "Statistik" → buka **S-05 Statistik**
2. Default: tampil statistik bulan ini
3. Tampil: mood paling dominan, total entri bulan ini, distribusi mood (bar horizontal atau donat)
4. Tap header bulan → muncul bottom sheet untuk memilih bulan lain
5. Pilih bulan → halaman ter-update

### Flow I — Mencari Entri
1. Dari **S-03 Beranda**, tap ikon search di toolbar atas
2. Buka **S-09 Pencarian**
3. Field search di atas, di bawahnya filter chips (mood: 7 pilihan, tag: dari tag yang pernah dipakai)
4. Pengguna mengetik kata kunci → hasil muncul real-time di bawah
5. Pengguna tap filter mood / tag → hasil terfilter sesuai
6. Tap hasil → buka **S-08 Detail Entri**
7. Tombol back → kembali ke beranda

### Flow J — Hapus Semua Data
1. Dari bottom nav, tab "Pengaturan" → **S-06 Pengaturan**
2. Tap "Hapus semua data"
3. Dialog konfirmasi pertama: _"Yakin hapus semua entri? Tindakan ini tidak dapat dibatalkan."_
4. Tap "Ya" → dialog konfirmasi kedua: _"Sekali lagi: semua entri akan hilang permanen."_
5. Tap "Hapus permanen" → loading singkat → kembali ke **S-03 Beranda** dalam state kosong

---

## 4. Alur Edge Case (Skenario Tidak Biasa)

### EC-01. Pengguna Mencoba Buat Entri di Tanggal yang Sudah Ada Entrinya
- Skenario: Dari kalender, tap tanggal yang sudah berwarna
- Aturan: **Tidak boleh membuat duplikat**
- Sistem: arahkan langsung ke **S-08 Detail Entri**, dari sana pengguna dapat memilih "Edit" bila ingin mengubah

### EC-02. Pengguna Tap "Simpan" Tanpa Memilih Mood
- Aturan: Mood adalah _required field_. Refleksi dan tag opsional.
- Sistem: Tombol "Simpan" disabled sampai mood dipilih. Tidak ada error popup — UI yang berbicara secara visual (tombol redup).

### EC-03. Pengguna Tap "Simpan" Hanya dengan Mood (Tanpa Refleksi)
- Aturan: **Diperbolehkan**. Ada hari di mana pengguna hanya ingin mencatat perasaan tanpa kata-kata.
- Sistem: Entri tersimpan dengan refleksi kosong. Di timeline, entri ini ditampilkan dengan placeholder halus: _"(tanpa kata)"_ dalam tipografi miring redup.

### EC-04. Pengguna Menambah Tag yang Mengandung Spasi atau Karakter Aneh
- Aturan: Tag adalah _single word_ (tanpa spasi)
- Sistem: Field tag mengonversi spasi menjadi underscore otomatis, atau menolak input dengan hint singkat: _"Tag tanpa spasi"_

### EC-05. Pengguna Mencoba Buat Entri untuk Tanggal Masa Depan
- Aturan: **Tidak diperbolehkan**. Embun adalah jurnal harian, bukan perencana.
- Sistem: Date picker hanya membuka tanggal ≤ hari ini.

### EC-06. Bulan di Kalender Kosong Total
- Aturan: Tetap tampilkan grid kalender utuh, semua tanggal netral.
- Sistem: Tidak ada banner "Belum ada entri." — biarkan kalender kosong berbicara sendiri (sesuai prinsip "tenang").

### EC-07. Bulan di Statistik Kosong Total
- Sistem: Tampilkan empty state khusus statistik: _"Belum ada catatan bulan ini."_ + ilustrasi minimal. Tidak menampilkan chart kosong.

### EC-08. Pencarian Tanpa Hasil
- Sistem: _"Tidak ada catatan yang cocok."_ — tone-nya datar, tidak menyalahkan.

### EC-09. Pengguna Membuka Apk Pertama Kali Setelah Update Apk (Bukan First Install)
- Aturan: Onboarding tidak diulang. Langsung ke Beranda.
- Sistem: Flag _onboarding_completed_ di SharedPreferences.

### EC-10. Pengguna Hapus Apk lalu Install Ulang
- Aturan: Semua data hilang (karena lokal). Onboarding muncul lagi karena flag direset.
- Catatan: Ini sudah dijelaskan di onboarding ("Embun tidak menyimpan data di internet.").

---

## 5. Aturan Navigasi Global

- **Back button** Android: selalu kembali ke layar sebelumnya. Bila di layar root (beranda), exit apk dengan konfirmasi ringan _"Tekan sekali lagi untuk keluar."_
- **Up button (panah kiri di toolbar)**: pada layar bukan-root, sama dengan back button.
- **Transisi**: semua transisi antar layar menggunakan _fade + slide halus_ (~250ms). Tidak ada transisi cepat ala default Android (yang harsh).
- **State preservation**: bila pengguna keluar dari Create Entri di tengah pengisian, draft tidak disimpan otomatis (sesuai prinsip "jujur" — entri yang tidak selesai bukan entri). Tetapi sebelum keluar, muncul dialog: _"Catatan belum disimpan. Tutup tanpa menyimpan?"_

---

## 6. Peta Layar (Screen Map Diagram)

```
                          ┌──────────────┐
                          │  S-01 Splash │
                          └──────┬───────┘
                                 │
                  ┌──────────────┴──────────────┐
                  │ first launch?               │
                  ▼                             ▼
         ┌──────────────────┐         ┌─────────────────┐
         │ S-02 Onboarding  │         │   S-03 Beranda  │◄────────┐
         │   (3 screens)    │────────►│    (Timeline)   │         │
         └──────────────────┘         └─────────────────┘         │
                                              │                   │
                  ┌───────────────────────────┼────────┐          │
                  │             │             │        │          │
                  ▼             ▼             ▼        ▼          │
            ┌──────────┐  ┌──────────┐  ┌─────────┐  ┌─────────┐  │
            │  S-04    │  │  S-05    │  │  S-06   │  │  S-09   │  │
            │ Kalender │  │Statistik │  │Pengat.  │  │Pencarian│  │
            └────┬─────┘  └──────────┘  └─────────┘  └────┬────┘  │
                 │                                        │       │
                 │  (tap tanggal berwarna)                │       │
                 │                                        │       │
                 ▼                                        │       │
            ┌──────────────────┐                          │       │
            │  S-08 Detail     │◄─────────────────────────┘       │
            │  Entri           │                                  │
            └────────┬─────────┘                                  │
                     │                                            │
                     │ (Edit)                                     │
                     ▼                                            │
            ┌──────────────────┐                                  │
            │  S-07 Create/    │──────────────────────────────────┘
            │  Edit Entri      │     (Simpan / Batal → Beranda)
            └──────────────────┘
                     ▲
                     │
                     │ (FAB + di Beranda, atau tap tanggal netral di Kalender)
                     │
```

Diagram di atas adalah representasi ASCII. Versi visual yang lebih rapi akan dibuat di Stitch AI atau Figma sebagai bagian dari `07_STITCH_WORKFLOW.md`.

---

## 7. Bottom Navigation — Struktur Utama

Bottom navigation memiliki **4 tab tetap**:

| Posisi | Tab | Ikon | Layar |
|---|---|---|---|
| 1 | Hari | _icon timeline_ | S-03 Beranda |
| 2 | Kalender | _icon calendar_ | S-04 Kalender |
| 3 | Statistik | _icon chart_ | S-05 Statistik |
| 4 | Pengaturan | _icon gear_ | S-06 Pengaturan |

Detail visual ikon akan dirinci di `06_UI_DESIGN.md`. Yang penting di sini: **hanya 4 tab, tidak lebih**. Embun tidak butuh lebih banyak.

---

## 8. Catatan untuk Implementasi

- **Single Activity + Fragments untuk navigasi utama.** Bottom nav switching antar Fragment di MainActivity. S-07, S-08, S-09 adalah Activity terpisah karena melibatkan transisi penuh layar.
- **Splash modern**: pakai `androidx.core.splashscreen` (Android 12+) dengan fallback untuk versi di bawahnya.
- **Onboarding**: ViewPager2 dengan 3 Fragment ringan. Bisa diganti pakai Compose interop bila perlu, tetapi default tetap XML untuk konsistensi.
- **Penghapusan data**: bukan _soft delete_ — entri dihapus permanen dari database. Sesuai prinsip "jujur".

Implementasi teknis akan diperinci di `05_TECH_STACK.md`.
