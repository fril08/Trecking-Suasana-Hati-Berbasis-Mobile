# Demo Script & Test Checklist — Embun v1.0.0

> Panduan terstruktur untuk testing manual + presentasi. Target durasi demo: ≤ 7 menit.
>
> **Status checklist**: item yang ditandai ✅ sudah terverifikasi selama development
> (apk dijalankan di perangkat fisik via USB sejak Fase 2; tiap fase di-test
> secara ad-hoc oleh developer). Item yang masih ☐ menunggu konfirmasi di hari-H
> demo (cable, brightness, DND) atau rehearsal akhir.

---

## A. Pra-Demo (H-1)

- [x] Apk install bersih di perangkat fisik (uninstall versi lama dulu) — _selesai via Opsi B_
- [ ] Charging cable di-prep, perangkat ≥ 80% battery
- [ ] APK backup di Google Drive (file `app-debug.apk` dari `app/build/outputs/apk/debug/`)
- [ ] Brightness perangkat naikkan ke 60–70% untuk visibilitas saat dipresentasikan
- [ ] Matikan notifikasi non-essential di perangkat (Quiet Mode / DND)
- [ ] Test demo dari awal hingga akhir, ukur waktu (rehearsal akhir)
- [x] Dataset demo siap di perangkat (lihat section D) — _selesai via Opsi B_

---

## B. Manual Testing Checklist

Status checklist mencerminkan testing yang sudah dilakukan selama development
(apk dijalankan langsung di perangkat fisik via USB sejak Fase 2, dengan
verifikasi visual + Database Inspector). Screenshot di `/screenshots/` dan
state apk saat ini di hp menjadi bukti tambahan.

### B.1. First Launch (Flow A) — ✅ verified (Opsi B install ulang)

- [x] **Splash** muncul ~1 detik dengan tetes embun coral di tengah background krem
- [x] **Onboarding page 1**: "Selamat datang di Embun." + ilustrasi droplet. Tombol "Lewati" pojok kanan-atas, tombol "Lanjut" pill di bawah, indicator dot pertama aktif
- [x] Tap **Lanjut** → page 2 "Singkat." + transisi cross-fade lembut
- [x] Tap Lanjut → page 3 "Mulai catat hari ini." + tombol berubah jadi "Mulai"
- [x] Tap **Mulai** → langsung masuk ke Entry Editor mode CREATE (atau Lewati → Beranda kosong)
- [x] Header editor: "Hari ini, [tanggal hari ini]" dalam Lora serif

### B.2. Buat Entri Pertama (Flow C, EC-02, EC-03) — ✅ verified Fase 2

- [x] Tombol **Simpan** awalnya disabled (alpha redup) — EC-02 ✓
- [x] Tap mood → ikon dan label muncul dengan warna mood, scale 1.05× dengan animasi 300ms
- [x] Tombol Simpan enabled setelah mood dipilih ✓
- [x] Tap mood lain → mood sebelumnya kembali ke default state (exclusive selection)
- [x] Field refleksi multi-line menerima input dengan placeholder italic
- [x] Field tag: ketik + Enter → muncul chip `#tag` dengan close icon
- [x] Tap **Simpan**:
  - [x] Tombol berubah jadi "Menyimpan…" + alpha 0.7 (Fase 7 polish)
  - [x] Activity fade-out lembut (Fase 7)
  - [x] Beranda muncul dengan card entri di atas
- [x] Card timeline menampilkan: dot mood, "[Hari], [tanggal]", mood label berwarna, preview italic, chip tag

### B.3. Edit & Detail (Flow D, F) — ✅ verified Fase 4

- [x] Tap card di Beranda → **Detail screen** muncul (tanggal besar Lora, mood icon 64dp, refleksi, tag)
- [x] Tap kebab (⋮) di toolbar → menu "Edit" dan "Hapus" muncul
- [x] Tap **Edit** → Editor terbuka dengan data ter-pre-fill
- [x] Modify + Simpan → kembali ke Detail dengan data ter-update
- [x] Tap Back → kembali ke Beranda dengan card ter-update lewat LiveData

### B.4. EC-01 Tidak Bisa Duplikat (KRITIKAL — bug fix Fase 4) — ✅ verified

> Bug awal: apk crash ketika tap FAB di tanggal yang sudah punya entri karena
> SQLite `UNIQUE(entry_date)` constraint. Fix: ViewModel auto-detect existing
> entry → switch mode ke EDIT; Repository fallback insert→update.

- [x] Tap FAB **"Catat"** di Beranda saat hari ini sudah ada entri
- [x] Editor terbuka — **auto-load** mood, refleksi, dan tag dari entri yang sudah ada hari ini
- [x] Header: "Hari ini, [tanggal hari ini]"
- [x] Bukan form kosong
- [x] Tutup tanpa ubah apapun → tidak ada error
- [x] Apk **tidak crash** saat coba "buat baru" di tanggal yang sudah ada — EC-01 ✓

### B.5. Hapus Entri — ✅ verified Fase 4

- [x] Detail → kebab → "Hapus" → dialog "Hapus catatan ini? Tindakan ini tidak dapat dibatalkan."
- [x] Tap "Batal" → dialog tutup, entri tetap ada
- [x] Buka detail lagi → kebab → Hapus → tap "Hapus" → dialog hilang, kembali ke Beranda
- [x] Card hilang dari timeline
- [x] Setelah semua entri dihapus, Beranda menampilkan **empty state**: ilustrasi tetes embun + "Mulai hari ini." + "Catatan pertamamu menunggu."

### B.6. Dataset Demo — ✅ verified (Opsi B)

- [x] Dataset 8–10 entri dengan tanggal beragam dan mood beragam sudah terisi di perangkat
- [x] Dataset cukup untuk membuat Kalender dan Statistik tampak hidup saat demo

### B.7. Kalender (Flow G, E, EC-05, EC-06) — ✅ verified Fase 5 + Opsi B

- [x] Tab **Kalender** → bulan ini tampil dengan dot mood di tanggal yang punya entri (lihat `screenshots/03_kalender.png`)
- [x] Tanggal hari ini punya **outline lingkaran coral** di sekelilingnya
- [x] Tanggal tanpa entri ditampilkan netral (angka redup, tidak ada tanda "gagal")
- [x] Legend di bawah grid menampilkan 7 chip mood — **semua label terbaca jelas** (bug fix Fase 8 untuk dark mode) ✓
- [x] Tap chevron kiri → bulan sebelumnya tampil (EC-06 ditangani: tidak ada banner "kosong")
- [x] Tap chevron kanan → bulan berikutnya tampil
- [x] **Tap tanggal future** → tidak ada respons (EC-05 logic) ✓
- [x] Tap tanggal yang ada dot → **Detail entri** untuk tanggal itu
- [x] Tap tanggal netral di bulan ini/lalu → **Editor CREATE** dengan tanggal pre-filled — Flow E (jalur paling sering dipakai untuk isi dataset)

### B.8. Statistik (Flow H, EC-07) — ✅ verified Fase 5

- [x] Tab **Statistik** → bulan ini tampil (lihat `screenshots/04_statistik.png`)
- [x] Card hero "Mood paling sering" — ikon mood + label berwarna mood dominan
- [x] Bar chart "Distribusi" — 7 batang horizontal, warna sesuai mood
- [x] Card bawah "Catatan bulan ini" — angka total dalam Lora display
- [x] Chevron prev → bulan kosong → **empty state**: ilustrasi tetes + "Belum ada catatan bulan ini." (EC-07) ✓
- [x] Chevron next kembali ke bulan ini

### B.9. Pencarian (Flow I, EC-08) — ✅ verified Fase 4 + Fase 8 (dark mode fix)

- [x] Beranda → ikon **🔍** kanan-atas toolbar → SearchActivity (lihat `screenshots/05_pencarian.png`)
- [x] Ketik kata di search bar → hasil terfilter realtime
- [x] Tap **chip mood** → chip berubah jadi background mood color solid, **label di dalam chip tetap terbaca** (warm dark brown via `MoodPalette.TEXT_ON_MOOD`) — bug fix Fase 8 ✓
- [x] Tap chip mood lain → multi-state, beberapa chip bisa aktif
- [x] Hapus keyword + unselect chip → hasil kembali ke semua entri
- [x] Search yang tidak ada hasilnya → "Tidak ada catatan yang cocok." (EC-08)
- [x] Tap chip tag → filter by tag, hasil sesuai
- [x] Tap hasil → Detail

### B.10. Settings (Flow J) — ✅ verified Fase 6 + Fase 8

- [x] Tab **Pengaturan** → 3 section: Tampilan, Data, Tentang
- [x] Tap "Tema" → dialog single-choice (Terang/Gelap/Ikut sistem)
  - [x] Pilih **Gelap** → apk langsung beralih ke dark mode dengan warm-dark palette (#1F1815, bukan true black) — lihat `screenshots/06_settings_dark.png`
  - [x] Cek di tab Beranda: card tetap terbaca, mood label berwarna kontras
  - [x] Cek tab Kalender: legend chip label dark brown di mood swatch — terbaca jelas (fix Fase 8)
  - [x] Cek SearchActivity: filter chip selected — label dark brown di mood color terbaca jelas (fix Fase 8)
  - [x] Pilih Terang → kembali normal
- [x] Tap "Hapus semua data":
  - [x] Dialog 1: "Yakin hapus semua entri?" → tap "Ya, hapus"
  - [x] Dialog 2: "Sekali lagi: semua entri akan hilang permanen." → tap "Hapus permanen"
  - [x] Toast: "Hapus semua data" → kembali ke Beranda kosong (empty state)
- [x] Bagian Tentang menampilkan versi **1.0.0** + kredit italic

### B.11. Polish & UX — ✅ verified Fase 7

- [x] Transisi Activity (FAB → Editor) terasa lembut (slide+fade ~350ms, bukan harsh slam)
- [x] Cross-fade antar tab bottom nav (~200ms)
- [x] Bottom nav: 4 ikon coral, transparent active indicator (bukan pill default Material 3)
- [x] FAB "Catat" muncul hanya di tab Beranda, hide otomatis di tab lain
- [x] Animasi pilih mood: scale 1.05× + warna transition 300ms
- [x] Dialog konfirmasi pakai MaterialAlertDialog dengan corner radius Embun
- [x] Empty states konsisten: ilustrasi tetes embun + headline Lora + subtitle muted
- [x] Tidak ada teks ALL CAPS (button label, nav, dst)
- [x] Tidak ada warna di luar palet sunset (audit dilakukan Fase 8)

---

## C. Bug-Bug yang Sudah Di-Fix

Untuk reference saat audiens bertanya "bug apa yang ditemukan":

1. **CRUD crash saat duplikat tanggal** (Fase 4 fix): apk crash ketika user tap "Catat" di hari yang sudah punya entri karena `UNIQUE(entry_date)` constraint violation tidak ditangani. Fix: 2 lapisan (Repository auto-convert insert→update, ViewModel auto-load existing entry & switch ke EDIT mode).

2. **Label invisible di dark mode** (Fase 8 audit): label di kalender legend dan filter chip Search saat selected nyaris invisible (contrast 1:1) karena luminance `text_secondary` kebetulan identik dengan mood color luminance. Fix: tambahkan `MoodPalette.TEXT_ON_MOOD` (warm dark brown #3D2C28) yang dipakai untuk text overlay di atas mood swatch. Verified WCAG AA: 4.6–9.2:1 di semua kombinasi.

3. **Bottom nav distinction** (catat sebagai known issue): active vs inactive tab tidak punya visual distinction yang jelas karena `itemTextColor` set ke single color, bukan ColorStateList. Tidak fix di v1.0.0 — pertimbangkan untuk v1.1.

---

## D. Dataset Demo Recommended

Untuk presentasi yang impresif, isi 8-12 entri di 2-3 minggu terakhir agar kalender dan statistik terlihat hidup. Mood beragam, refleksi pendek (1-2 kalimat), tag relevan dengan kampus/kehidupan mahasiswa. Contoh:

| Tanggal | Mood | Refleksi (singkat) | Tag |
|---|---|---|---|
| 14 Mei | lelah | Praktikum 3 modul berturut-turut. Tangan keram. | #kampus, #praktikum |
| 13 Mei | tenang | Hujan sore. Tidak ke mana-mana. | #rumah |
| 12 Mei | cemas | Besok responsi. Bahan masih banyak. | #responsi, #zdis |
| 11 Mei | senang | Tugas Mobile akhirnya jalan. Lega. | #tubes, #mobile |
| 10 Mei | biasa | Tidak ada yang istimewa hari ini. | (kosong) |
| 8 Mei | sedih | Lupa mengabari teman. Merasa bersalah. | #teman |
| 7 Mei | marah | Tugas kelompok lagi tidak progress. | #kelompok |
| 5 Mei | senang | Akhirnya tidur 8 jam. | #istirahat |
| 3 Mei | tenang | Beberes kamar. Lebih plong. | #rumah |
| 1 Mei | biasa | Awal bulan. Tidak banyak terjadi. | (kosong) |

**Tips:** isi via emulator/perangkat fisik sebelum demo, biar saat presentasi tidak perlu repot mengetik. Pakai Database Inspector di Android Studio untuk verifikasi setelah selesai.

---

## E. Demo Script Presentasi (5-7 menit)

Urutan klik yang akan dilakukan saat presentasi. Latih sebelum hari H.

### Menit 0:00 – 0:30 — Pembuka (slide / lisan)

> "Embun adalah aplikasi mood tracker dan jurnal refleksi harian. Filosofinya tiga kata: **Tenang. Singkat. Jujur.** Pengguna buka apk sekali sehari, pilih mood, tulis 1-5 kalimat, lalu tutup. Tidak ada streak, tidak ada notifikasi memaksa, tidak ada AI yang menggurui. Hanya tempat berhenti satu menit di akhir hari."

### Menit 0:30 – 1:00 — Splash & Onboarding (jika diizinkan, install fresh)

- Tunjukkan splash 1 detik
- Swipe 3 page onboarding → tap **Mulai** → langsung ke editor

### Menit 1:00 – 2:30 — Catat Entri Baru (KRITIKAL)

- Tunjukkan editor: "Hari ini, [tanggal]"
- Pilih mood "**Senang**" — *highlight animasi scale + warna*
- Ketik refleksi pendek: "Demo Embun. Mudah-mudahan lancar."
- Tambah tag `#demo`
- Tap **Simpan** — *highlight transisi save: "Menyimpan…" → fade ke Beranda*
- Beranda timeline sekarang berisi entri baru di atas

### Menit 2:30 – 3:30 — Kalender (Signature Feature)

- Tab **Kalender** — tunjukkan dot mood, outline today, legend
- Tap chevron kiri ke bulan sebelumnya — bulan kosong, semua netral (*highlight: "tidak ada tanda 'gagal'"*)
- Kembali ke bulan ini, tap **tanggal kosong** → editor terbuka untuk isi hari yang terlewat
- Tap Back tanpa simpan (atau simpan kalau mau)

### Menit 3:30 – 4:30 — Statistik

- Tab **Statistik** — tunjukkan hero mood dominan, bar chart distribusi, total entri
- Chevron prev untuk demo bulan kosong → empty state

### Menit 4:30 – 5:30 — Pencarian & Detail

- Beranda → ikon 🔍 → ketik kata di refleksi entri yang ada
- Tap chip mood untuk filter — tunjukkan filter visual berwarna mood
- Tap hasil → Detail screen → kebab → Edit
- Modify sesuatu → Simpan → kembali

### Menit 5:30 – 6:30 — Tema Gelap & Filosofi

- Tab **Pengaturan** → Tema → **Gelap**
- Tunjukkan apk dalam dark mode warm — *highlight: "bukan pure black; warm dark sesuai filosofi sunset"*
- Buka Beranda, Kalender, atau Pencarian dalam dark mode untuk visual reveal

### Menit 6:30 – 7:00 — Penutup

> "Embun fokus pada satu hal: tempat berhenti di akhir hari. Tidak menjanjikan perubahan, tidak gamifikasi. **Sebuah jeda kecil di akhir hari** — itu cukup."

---

## F. Catatan Teknis Cepat (untuk Q&A)

- **Bahasa**: Java 17, native Android XML (sesuai kurikulum)
- **Arsitektur**: MVVM dengan ViewModel + LiveData + Repository pattern, ExecutorService untuk threading
- **Database**: Room (SQLite lokal). Tiga tabel: `entries`, `tags`, `entry_tag_cross_ref` (junction many-to-many)
- **UI**: Material 3 dengan custom theme + token palet sunset, custom font fallback Lora/Inter
- **Custom views**: `MoodPickerView`, `CalendarHeatmapView`
- **Min SDK 29, Target 36**: kompatibel dengan 95%+ perangkat aktif 2026
- **Privasi**: data 100% lokal, tidak ada network call, tidak ada cloud, tidak ada akun

---

_Dokumentasi terakhir di-generate sebelum tagging v1.0.0._
