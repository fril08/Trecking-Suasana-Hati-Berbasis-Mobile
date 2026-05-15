# Demo Script & Test Checklist — Embun v1.0.0

> Panduan terstruktur untuk testing manual + presentasi. Target durasi demo: ≤ 7 menit.

---

## A. Pra-Demo (H-1)

- [ ] Apk install bersih di perangkat fisik (uninstall versi lama dulu)
- [ ] Charging cable di-prep, perangkat ≥ 80% battery
- [ ] APK backup di Google Drive (file `app-debug.apk` dari `app/build/outputs/apk/debug/`)
- [ ] Brightness perangkat naikkan ke 60–70% untuk visibilitas saat dipresentasikan
- [ ] Matikan notifikasi non-essential di perangkat (Quiet Mode / DND)
- [ ] Test demo dari awal hingga akhir, ukur waktu
- [ ] Dataset demo siap di perangkat (lihat section D)

---

## B. Manual Testing Checklist

Jalankan **setelah uninstall apk lama** (fresh install). Centang setelah verifikasi.

### B.1. First Launch (Flow A)

- [ ] **Splash** muncul ~1 detik dengan tetes embun coral di tengah background krem
- [ ] **Onboarding page 1**: "Selamat datang di Embun." + ilustrasi droplet. Tombol "Lewati" pojok kanan-atas, tombol "Lanjut" pill di bawah, indicator dot pertama aktif
- [ ] Tap **Lanjut** → page 2 "Singkat." + transisi cross-fade lembut
- [ ] Tap Lanjut → page 3 "Mulai catat hari ini." + tombol berubah jadi "Mulai"
- [ ] Tap **Mulai** → langsung masuk ke Entry Editor mode CREATE
- [ ] Header editor: "Hari ini, [tanggal hari ini]" dalam Lora serif

### B.2. Buat Entri Pertama (Flow C, EC-02, EC-03)

- [ ] Tombol **Simpan** awalnya disabled (alpha redup) — EC-02 ✓
- [ ] Tap mood "Senang" → ikon dan label coral muncul, scale 1.05× dengan animasi 300ms
- [ ] Tombol Simpan sekarang enabled ✓
- [ ] Coba tap "Tenang" → "Senang" kembali ke default, "Tenang" jadi selected
- [ ] Tap field refleksi → ketik: "Tugas Mobile akhirnya selesai. Lega."
- [ ] Field tag → ketik "tubes" + tekan Enter → muncul chip `#tubes` dengan close icon
- [ ] Tap **Simpan**:
  - [ ] Tombol berubah jadi "Menyimpan…" + alpha 0.7
  - [ ] Activity fade-out lembut
  - [ ] Beranda muncul dengan 1 card entri di atas
- [ ] Card timeline menampilkan: dot peach, "[Hari], [tanggal]", mood label coral, preview italic, chip `#tubes`

### B.3. Edit & Detail (Flow D, F)

- [ ] Tap card di Beranda → **Detail screen** muncul (tanggal besar, mood icon 64dp, refleksi, tag)
- [ ] Tap kebab (⋮) di toolbar → menu "Edit" dan "Hapus" muncul
- [ ] Tap **Edit** → Editor terbuka dengan data ter-pre-fill
- [ ] Tambah tag `#lega` → tap Simpan → kembali ke Detail dengan tag baru
- [ ] Tap Back → kembali ke Beranda dengan card terupdate (preview & chip baru)

### B.4. EC-01 Tidak Bisa Duplikat (KRITIKAL — bug fix Fase 4)

- [ ] Tap FAB **"Catat"** di Beranda
- [ ] Editor terbuka — **harus auto-load** mood, refleksi, dan tag dari entri yang sudah ada hari ini
- [ ] Header: "Hari ini, [tanggal hari ini]"
- [ ] Bukan form kosong
- [ ] Tutup tanpa ubah apapun → tidak ada error
- [ ] Apk **tidak crash** saat coba "buat baru" di tanggal yang sudah ada — EC-01 ✓

### B.5. Hapus Entri

- [ ] Detail → kebab → "Hapus" → dialog "Hapus catatan ini? Tindakan ini tidak dapat dibatalkan."
- [ ] Tap "Batal" → dialog tutup, entri tetap ada
- [ ] Buka detail lagi → kebab → Hapus → tap "Hapus" → dialog hilang, kembali ke Beranda
- [ ] Card hilang dari timeline
- [ ] Beranda kembali ke **empty state**: ilustrasi tetes embun + "Mulai hari ini." + "Catatan pertamamu menunggu."

### B.6. Dataset Demo (lihat section D untuk skrip data)

Untuk demo presentasi, isi dataset di section D **sebelum** lanjut ke testing kalender/statistik.

### B.7. Kalender (Flow G, E, EC-05, EC-06)

- [ ] Tab **Kalender** → bulan ini (Mei 2026) tampil dengan dot mood di tanggal yang punya entri
- [ ] Tanggal hari ini punya **outline lingkaran coral** di sekelilingnya
- [ ] Tanggal tanpa entri ditampilkan netral (angka redup, tidak ada tanda "gagal")
- [ ] Legend di bawah grid menampilkan 7 chip mood — **semua label terbaca jelas** (di kedua tema light & dark) — bug fix Fase 8 ✓
- [ ] Tap chevron kiri → April 2026 → bulan kosong, semua netral (EC-06)
- [ ] Tap chevron kanan dua kali → Juni 2026 → tanggal di masa depan tetap netral (EC-05 visual)
- [ ] **Coba tap tanggal di bulan Juni** (masa depan) → tidak ada respons (EC-05 logic) ✓
- [ ] Kembali ke Mei, tap tanggal yang ada dot → **Detail entri** untuk tanggal itu
- [ ] Back ke Kalender, tap tanggal netral di Mei (mis. tanggal 10) → **Editor CREATE** dengan header "[Hari], 10 Mei 2026" — Flow E

### B.8. Statistik (Flow H, EC-07)

- [ ] Tab **Statistik** → Mei 2026
- [ ] Card hero "Mood paling sering" — ikon + label mood dominan dengan warna mood
- [ ] Bar chart "Distribusi" — 7 batang horizontal, warna sesuai mood, panjang sesuai jumlah
- [ ] Card bawah "Catatan bulan ini" — angka total dalam Lora display
- [ ] Chevron prev → bulan kosong → **empty state**: ilustrasi tetes + "Belum ada catatan bulan ini." (EC-07) ✓
- [ ] Chevron next lanjut sampai bulan Mei lagi

### B.9. Pencarian (Flow I, EC-08)

- [ ] Beranda → ikon **🔍** kanan-atas toolbar → SearchActivity
- [ ] Ketik "lega" di search bar → hasil terfilter realtime
- [ ] Tap **chip mood** "Senang" — chip berubah jadi background coral solid, **label di dalam chip tetap terbaca** (warm dark brown, bukan invisible) — bug fix ✓
- [ ] Tap chip lain (e.g., "Tenang") → multi-state, banyak chip aktif
- [ ] Hapus keyword + unselect semua chip → hasil kembali ke semua entri
- [ ] Ketik kata yang tidak ada di entri → "Tidak ada catatan yang cocok." (EC-08)
- [ ] Tap chip tag (`#tubes`) → filter by tag, hasil sesuai
- [ ] Tap hasil → Detail; back → Search masih dalam state filter yang sama

### B.10. Settings (Flow J)

- [ ] Tab **Pengaturan** → 3 section: Tampilan, Data, Tentang
- [ ] Tap "Tema" → dialog single-choice (Terang/Gelap/Ikut sistem)
  - [ ] Pilih **Gelap** → apk langsung beralih ke dark mode dengan warm-dark palette (#1F1815, bukan true black)
  - [ ] Cek di tab Beranda: card tetap terbaca, mood label berwarna kontras
  - [ ] Cek tab Kalender: legend chip label dark brown di mood swatch — **terbaca jelas**
  - [ ] Cek SearchActivity: filter chip selected — label dark brown di mood color **terbaca jelas**
  - [ ] Pilih Terang → kembali normal
- [ ] Tap "Hapus semua data":
  - [ ] Dialog 1: "Yakin hapus semua entri?" → tap "Ya, hapus"
  - [ ] Dialog 2: "Sekali lagi: semua entri akan hilang permanen." → tap "Hapus permanen"
  - [ ] Toast: "Hapus semua data" → kembali ke Beranda kosong (empty state)
- [ ] Bagian Tentang menampilkan versi **1.0.0** + kredit italic

### B.11. Polish & UX

- [ ] Transisi Activity (FAB → Editor) terasa lembut (slide+fade ~350ms, bukan harsh slam)
- [ ] Cross-fade antar tab bottom nav (~200ms)
- [ ] Bottom nav: 4 ikon coral, ikon tab aktif sedikit lebih jelas/saturated (tidak ada pill default Material 3)
- [ ] FAB "Catat" muncul hanya di tab Beranda, hide otomatis di tab lain
- [ ] Animasi pilih mood: scale + warna transition 300ms
- [ ] Dialog konfirmasi pakai MaterialAlertDialog dengan corner radius Embun
- [ ] Empty states konsisten: ilustrasi tetes embun + headline Lora + subtitle muted
- [ ] Tidak ada teks ALL CAPS (button label, nav, dst)
- [ ] Tidak ada warna di luar palet sunset (cek dengan teliti di setiap layar)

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
