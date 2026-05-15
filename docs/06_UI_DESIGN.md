# 06 — UI Design

> _UI Embun adalah filosofi yang dipakaikan baju._

---

## 1. Tujuan Dokumen Ini

Dokumen ini mengunci **identitas visual Embun**: palet warna, tipografi, sistem spacing, prinsip animasi, dan panduan layar per layar. Ini adalah dokumen yang akan paling sering dirujuk saat:
- Membuat prompt untuk Stitch AI
- Mengimplementasikan layout XML di Android Studio
- Memutuskan apakah sebuah elemen "terasa Embun" atau tidak

Bila ada konflik antara apa yang dihasilkan Stitch AI dan dokumen ini, **dokumen ini yang menang**.

---

## 2. Identitas Visual Inti

### 2.1. Mood Visual
**Petang. Sunset. Embun yang turun saat hari berakhir.**

Bayangkan: jendela kamar saat jam 6 sore. Langit di luar warna coral-peach. Lampu di kamar masih mati. Suhu turun pelan. Tidak terang, tidak gelap. Lembut.

### 2.2. Tiga Kata Kunci Visual
1. **Lembut** — gradien halus, tanpa garis tajam, warna yang tidak agresif
2. **Hangat** — palet warm tone (coral, peach, krem), bukan cool tone (biru, hijau)
3. **Bernapas** — banyak white space, layout tidak penuh, ada ruang untuk istirahat

### 2.3. Yang Embun Tidak Mau Jadi
- Tidak fluorescent / neon
- Tidak corporate flat (Material Design vanilla)
- Tidak "cute" infantil (rounded everything + emoji besar)
- Tidak "wellness app" stereotip (sage green + leaf icon + "find your zen")
- Tidak techy (monospace font, terminal aesthetic)

---

## 3. Palet Warna

### 3.1. Tema Terang (Light Theme — Default)

| Token | Hex | RGB | Penggunaan |
|---|---|---|---|
| `bg_primary` | `#FFF8F3` | rgb(255,248,243) | Background utama (krem off-white hangat) |
| `bg_secondary` | `#FCEFE6` | rgb(252,239,230) | Background card, secondary surface |
| `bg_elevated` | `#FFFFFF` | rgb(255,255,255) | Surface paling atas (dialog, sheet) |
| `text_primary` | `#3D2C28` | rgb(61,44,40) | Teks utama (warm dark brown, bukan hitam pekat) |
| `text_secondary` | `#7A6B66` | rgb(122,107,102) | Teks sekunder, hint, caption |
| `text_tertiary` | `#B5A8A3` | rgb(181,168,163) | Placeholder, disabled text |
| `accent_primary` | `#E8896A` | rgb(232,137,106) | Coral utama — aksen interaktif (button, FAB, link) |
| `accent_secondary` | `#F4B895` | rgb(244,184,149) | Peach lembut — hover state, secondary action |
| `accent_muted` | `#FAE3D4` | rgb(250,227,212) | Background aksen sangat halus |
| `divider` | `#EFE0D5` | rgb(239,224,213) | Garis pemisah, border halus |
| `error` | `#C7563D` | rgb(199,86,61) | Warna error (warm red, masih dalam palet) |

### 3.2. Tema Gelap (Dark Theme)

| Token | Hex | RGB | Penggunaan |
|---|---|---|---|
| `bg_primary` | `#1F1815` | rgb(31,24,21) | Background utama (warm dark, bukan true black) |
| `bg_secondary` | `#2A211D` | rgb(42,33,29) | Background card |
| `bg_elevated` | `#352B26` | rgb(53,43,38) | Surface paling atas |
| `text_primary` | `#F5E6DC` | rgb(245,230,220) | Teks utama (warm off-white) |
| `text_secondary` | `#B59E91` | rgb(181,158,145) | Teks sekunder |
| `text_tertiary` | `#7A6B66` | rgb(122,107,102) | Placeholder |
| `accent_primary` | `#F0A487` | rgb(240,164,135) | Coral terang (lebih cerah daripada light theme karena background gelap) |
| `accent_secondary` | `#E8896A` | rgb(232,137,106) | Coral standar |
| `accent_muted` | `#3D2C25` | rgb(61,44,37) | Background aksen halus |
| `divider` | `#3A2E29` | rgb(58,46,41) | Garis pemisah |
| `error` | `#E8896A` | rgb(232,137,106) | Warna error |

### 3.3. Palet Warna Mood

Setiap mood punya warna identitas. Dipakai di:
- Background card entri di timeline (sangat redup, opacity rendah)
- Dot indikator di kalender heatmap (lebih saturated)
- Bar di chart statistik

| Mood | Light Theme | Dark Theme |
|---|---|---|
| Senang | `#F2A88B` (coral terang) | `#F4B89D` |
| Tenang | `#F5C8A8` (peach lembut) | `#E8B89A` |
| Biasa | `#E5D4C3` (krem netral) | `#A89685` |
| Lelah | `#C9A8AC` (mauve redup) | `#B89AA0` |
| Cemas | `#B8A5C7` (ungu pucat) | `#A892B5` |
| Sedih | `#9CADBF` (biru senja) | `#88A0B5` |
| Marah | `#C97D6B` (merah bata) | `#D89180` |

**Aturan penggunaan warna mood:**
- Di background card timeline: gunakan dengan opacity 15–25% supaya tidak dominan
- Di dot kalender: gunakan full saturation untuk readability
- Di chart bar: gunakan full saturation
- **Jangan** gunakan warna mood untuk text — kontras tidak cukup

---

## 4. Tipografi

### 4.1. Pilihan Font
Embun menggunakan **dua font**, tidak lebih:

#### Serif (Display & Headers)
**Font: Lora** — Google Font, serif transitional, hangat, sastrawi. Dipakai untuk:
- Tagline di splash
- Header layar besar
- Tanggal di detail entri
- Mood label besar

Alternatif fallback bila Lora tidak ter-bundle: **Crimson Pro** atau **Source Serif Pro**.

#### Sans-Serif (Body & UI)
**Font: Inter** — Google Font, sans-serif modern, neutral. Dipakai untuk:
- Body text refleksi
- Button label
- Bottom navigation label
- Caption, hint, metadata

Alternatif fallback: **Manrope** atau Android default `Roboto` (sebagai last resort).

### 4.2. Type Scale

| Token | Font | Size | Line Height | Weight | Penggunaan |
|---|---|---|---|---|---|
| `display_large` | Lora | 36sp | 44sp | Regular | Tagline splash, hero text |
| `display_medium` | Lora | 28sp | 36sp | Regular | Tanggal di detail entri |
| `headline` | Lora | 22sp | 30sp | Medium | Mood label di entry editor |
| `title` | Inter | 18sp | 26sp | SemiBold | Section header, dialog title |
| `subtitle` | Inter | 16sp | 24sp | Medium | Card title timeline |
| `body_large` | Inter | 16sp | 26sp | Regular | Body refleksi (entry editor & detail) |
| `body_medium` | Inter | 14sp | 22sp | Regular | Body text default |
| `body_small` | Inter | 13sp | 20sp | Regular | Preview teks di timeline card |
| `caption` | Inter | 12sp | 18sp | Regular | Tanggal kecil, metadata, hint |
| `button` | Inter | 14sp | 20sp | Medium | Button label |
| `nav_label` | Inter | 12sp | 16sp | Medium | Bottom nav label |

### 4.3. Aturan Tipografi
- **Tidak ada ALL CAPS.** Bertentangan dengan tone tenang Embun
- **Tidak ada underline** kecuali untuk hyperlink (yang sebenarnya tidak ada di Embun)
- **Letter spacing:** default semua, kecuali button label ada `letterSpacing: 0.02em` untuk readability
- **Italic dipakai hemat:** hanya untuk placeholder, empty state, atau frase reflektif tertentu
- **Line height generous:** body text 1.6x font size minimum — kasih ruang napas

---

## 5. Spacing System

Embun pakai **8dp grid system**. Semua spacing kelipatan 4dp.

| Token | Nilai | Penggunaan |
|---|---|---|
| `space_xs` | 4dp | Spacing antar elemen yang sangat dekat (icon ↔ label) |
| `space_sm` | 8dp | Spacing kecil |
| `space_md` | 16dp | Spacing standar (padding card, margin antar elemen) |
| `space_lg` | 24dp | Spacing besar (section separator) |
| `space_xl` | 32dp | Spacing antar section utama |
| `space_2xl` | 48dp | Spacing untuk hero / empty state |

**Aturan padding global:**
- Padding horizontal layar: 24dp (jangan pakai 16dp default Material — kurang lega)
- Padding vertikal section: 24dp minimum
- Padding internal card: 20dp
- Margin antar card di list: 12dp

---

## 6. Shape & Corner Radius

Embun tidak suka sudut tajam, tapi juga tidak pillow-soft.

| Token | Nilai | Penggunaan |
|---|---|---|
| `radius_sm` | 8dp | Chip, small button |
| `radius_md` | 16dp | Card timeline, dialog |
| `radius_lg` | 24dp | Bottom sheet, large card |
| `radius_xl` | 32dp | Hero card di splash |
| `radius_pill` | 999dp | Pill button (Simpan, FAB) |

**Catatan FAB:** FAB Embun BUKAN circle default. Pakai `extended FAB` dengan corner pill (32dp height, 16dp horizontal padding). Label di-show saat di Beranda.

---

## 7. Elevation & Shadow

Embun tidak suka shadow tebal. Pakai **shadow halus, blur tinggi, opacity rendah**.

| Token | Y-offset | Blur | Opacity | Penggunaan |
|---|---|---|---|---|
| `elevation_sm` | 2dp | 8dp | 0.06 | Card timeline |
| `elevation_md` | 4dp | 16dp | 0.08 | FAB, dialog |
| `elevation_lg` | 8dp | 24dp | 0.10 | Bottom sheet expanded |

Di Android XML, ini diatur via `app:cardElevation` untuk CardView atau `elevation` untuk View biasa, dengan modifikasi `outlineSpotShadowColor` ke warna `accent_primary` redup untuk warm shadow (Android 9+).

---

## 8. Ikon

### 8.1. Sumber Ikon
**Material Symbols** (variant Rounded) — Google. Konsisten, gratis, lengkap.

### 8.2. Aturan Ikon
- **Stroke style** — bukan filled, kecuali ikon yang sedang aktif (selected state di bottom nav)
- **Ukuran standar:** 24dp untuk UI, 20dp untuk inline icon di text
- **Warna:** `text_primary` atau `text_secondary`, **jangan** pakai `accent_primary` untuk ikon kecuali ikon CTA utama
- **Stroke width:** 1.5pt (lebih tipis dari default), kecuali untuk button utama yang pakai 2pt

### 8.3. Ikon Mood (Custom Vector)
Ikon mood adalah satu-satunya yang TIDAK pakai Material Symbols. Custom 7 vector drawable, style ilustratif minimal, satu warna (warna mood-nya sendiri).

Konsep ikon mood:
- **Senang** — bentuk lingkaran sederhana, kosong di tengah, seperti matahari kecil
- **Tenang** — gelombang horizontal halus, 2 garis
- **Biasa** — garis horizontal lurus tunggal
- **Lelah** — bulan sabit menurun
- **Cemas** — beberapa titik tidak teratur
- **Sedih** — tetes air (drop) tunggal
- **Marah** — segitiga tegas (satu-satunya bentuk dengan sudut tajam di Embun)

Ikon ini ringan, abstrak, bukan emoji. Disain final akan dieksplorasi di Stitch AI.

---

## 9. Komponen UI Spesifik

### 9.1. Card Entri di Timeline
```
┌─────────────────────────────────────────┐
│                                         │
│  [mood dot]  Rabu, 13 Mei 2026          │
│              ─────────────              │
│  "Hari ini ngerjain ZDIS sampai jam 2   │
│  pagi, tapi puas karena auth-nya..."    │
│                                         │
│  #zdis  #ngantuk                        │
│                                         │
└─────────────────────────────────────────┘
```
- Background: `bg_secondary` + tint warna mood opacity 12%
- Padding: 20dp
- Corner radius: 16dp
- Margin bottom: 12dp antar card
- Mood dot: lingkaran 12dp dengan warna mood full saturation
- Tanggal: `subtitle` tipografi
- Preview teks: `body_small`, italic, potong 80 char + "..."
- Tag chip: kecil, `radius_pill`, background `accent_muted`, text `caption`

### 9.2. Mood Picker di Entry Editor
Grid 2 baris × 4 kolom (1 slot kosong di baris 2 supaya tidak terlalu padat, atau 7 mood dalam grid 4×2 dengan slot terakhir kosong).

Layout sebenarnya:
```
[Senang]  [Tenang]  [Biasa]  [Lelah]
[Cemas]   [Sedih]   [Marah]  
```

Setiap mood = touch target 72dp × 72dp, isinya: icon mood (32dp) di atas + label `caption` di bawah.

State:
- **Default:** ikon stroke, label `text_secondary`
- **Selected:** ikon + label warna mood, background pill `accent_muted`, scale 1.05x dengan animasi spring 300ms
- **Tap (transient):** ripple halus

### 9.3. Floating Action Button (FAB)
Extended FAB pill-shape di Beranda:
```
┌─────────────────┐
│  +  Catat       │
└─────────────────┘
```
- Background: `accent_primary`
- Text: `accent_primary` inverse (lihat tabel kontras)
- Tinggi: 56dp, padding horizontal 24dp
- Posisi: 24dp dari bottom right, di atas bottom nav

### 9.4. Bottom Navigation
4 tab:
- Background: `bg_elevated`
- Height: 64dp (sedikit lebih tinggi dari default 56dp untuk napas)
- Label selalu visible (tidak collapse saat tidak selected)
- Selected indicator: dot kecil di atas ikon, warna `accent_primary` (BUKAN pill background ala Material 3 default — terlalu corporate untuk Embun)

### 9.5. Empty State
Layout vertikal centered:
- Ilustrasi minimal di tengah (60dp tall, monoline, warna `accent_muted`)
- Spacing 24dp
- Title `headline` tipografi: pesan utama
- Spacing 8dp
- Subtitle `body_medium` `text_secondary`: pesan tambahan

Contoh empty state Beranda (belum ada entri):
> Ilustrasi tetes embun kecil
> **"Mulai hari ini."**
> Catatan pertamamu menunggu.

### 9.6. Dialog Konfirmasi
Custom layout, bukan AlertDialog default:
- Corner radius: 24dp
- Padding: 32dp
- Title: `title` tipografi
- Body: `body_medium`
- Tombol: stack vertikal (primary action di atas), bukan horizontal. Lebih kontemplatif.

---

## 10. Animasi & Motion

### 10.1. Prinsip Motion
1. **Lambat lebih baik daripada cepat.** Durasi default 300ms, bukan 200ms ala Material.
2. **Ease curve halus.** `EaseOutQuart` atau `EaseInOutCubic`, bukan linear atau bouncy.
3. **Tidak ada animasi yang ditrigger pengguna lalu tidak selesai.** Setiap interaksi punya start-middle-end yang jelas.

### 10.2. Durasi Standar
- **Tap feedback** (ripple, scale press): 150ms
- **Selection state** (mood pick): 300ms spring
- **Layar transisi** (Activity-to-Activity): 350ms fade + slide
- **Fragment transisi** (bottom nav switch): 250ms fade tanpa slide
- **List item enter** (entri baru fade-in): 400ms fade dengan slight slide-up 8dp

### 10.3. Saat Simpan Entri
Moment paling penting. Urutan:
1. Tombol "Simpan" pressed → ripple
2. Tombol shrink horizontal jadi pill kecil dengan loading indicator (300ms)
3. Loading 300–800ms (tergantung DB write)
4. Layar fade out (250ms)
5. Beranda fade in dengan entri baru sudah di puncak timeline (fade-in 400ms, sedikit slide-up)

Total: ~1.5 detik. Cukup untuk terasa _present_, tidak lama.

---

## 11. Panduan Layar Per Layar

Untuk setiap layar, dokumen ini memberikan **brief Stitch AI** yang bisa langsung dipakai. Detail Stitch workflow ada di `07_STITCH_WORKFLOW.md`.

### S-01 Splash
- Background gradient: `bg_primary` ke `accent_muted` (vertical, lembut)
- Center: logo "Embun" tipografi `display_large` Lora, warna `accent_primary`
- Di bawah logo, jarak 16dp: tagline `body_medium` italic `text_secondary`: _"Sebuah jeda kecil di akhir hari."_
- Tampil 1.2 detik, lalu fade ke layar berikutnya

### S-02 Onboarding (3 layar)
- Background full `bg_primary`
- Top: progress dot 3 buah
- Center: ilustrasi monoline minimal (akan dirancang di Stitch)
- Bawah ilustrasi: title `display_medium` Lora
- Bawah title: deskripsi `body_large`
- Bottom: tombol "Lanjut" (FAB-style pill di tengah-bawah) + tombol "Lewati" di pojok kanan atas

### S-03 Beranda
- Toolbar: title "Embun" `title` tipografi (left-aligned), icon search di kanan
- Body: RecyclerView vertical, card entri sesuai 9.1
- FAB: extended FAB pojok kanan-bawah
- Empty state: lihat 9.5

### S-04 Kalender
- Toolbar: chevron kiri | "Mei 2026" `headline` Lora di tengah | chevron kanan
- Body: grid kalender 7×n, sel = 40dp×40dp, mood dot di tengah sel bila ada entri
- Legend di bawah grid: 7 mood swatch + label kecil

### S-05 Statistik
- Toolbar: "Statistik" + chevron untuk pilih bulan
- Section 1: "Mood paling sering bulan ini" — kartu hero dengan icon mood besar + label
- Section 2: "Distribusi" — bar chart horizontal, 7 bar, warna mood masing-masing
- Section 3: "Catatan bulan ini" — angka besar total entri + caption

### S-06 Pengaturan
- List item style minimal, divider halus
- Section "Tampilan": tema (light/dark/system) — pakai dropdown atau bottom sheet
- Section "Data": tombol "Hapus semua data" warna `error`
- Section "Tentang": versi apk, kredit

### S-07 Create/Edit Entri
**Layar paling penting.** Layout vertikal scrollable:
1. Header: tanggal `display_medium` Lora ("Hari ini, 13 Mei 2026")
2. Spacing 32dp
3. Section "Bagaimana hari ini?" — Mood picker grid 9.2
4. Spacing 32dp
5. Section "Catat sedikit" — EditText multiline, no border, placeholder italic
6. Spacing 24dp
7. Section "Tag" — Chip input dengan autocomplete
8. Spacing 48dp
9. Tombol "Simpan" pill di bawah (full width minus padding 24dp)

### S-08 Detail Entri
- Toolbar: back button + overflow menu (Edit, Hapus)
- Body scrollable:
  - Tanggal `display_medium` Lora
  - Mood besar: ikon 64dp + label `headline` Lora dengan warna mood
  - Spacing 32dp
  - Refleksi `body_large`, line-height generous
  - Spacing 24dp
  - Tag chips

### S-09 Pencarian
- Toolbar: search bar full-width (back arrow + text field + clear icon)
- Di bawah search: horizontal scroll filter chips (mood 7 + tag dari history)
- Body: RecyclerView hasil pencarian, format sama dengan timeline card
- Empty state: "Tidak ada catatan yang cocok."

---

## 12. Checklist "Apakah Ini Terasa Embun?"

Setiap kali selesai implementasi layar, jalankan checklist ini:

- [ ] Tidak ada warna di luar palet (light/dark theme)
- [ ] Hanya pakai font Lora dan Inter
- [ ] Tidak ada ALL CAPS
- [ ] Spacing horizontal minimum 24dp dari edge layar
- [ ] Corner radius konsisten dengan token (8/16/24/32)
- [ ] Shadow tidak tebal — pakai warm shadow, opacity rendah
- [ ] Ikon mood pakai custom vector, bukan emoji atau Material default
- [ ] Animasi durasi 300ms+, ease halus
- [ ] Empty state ada dan terasa ramah, bukan teknis
- [ ] Tidak ada text yang menyalahkan/menagih pengguna
- [ ] Jika ditambah elemen baru: sudah lolos "Apakah ini terasa seperti embun?"

Bila ada satu jawaban "tidak", revisi sebelum lanjut.
