# 07 — Stitch Workflow

> _Stitch AI memvisualkan. Claude Desktop mengimplementasikan. Kita yang menerjemahkan._

---

## 1. Tujuan Dokumen Ini

Dokumen ini menjelaskan **alur kerja praktis** dari Stitch AI (Google Labs) ke Claude Desktop untuk pengembangan Embun. Mencakup:
- Setup Stitch AI dan MCP server
- Strategi prompting Stitch supaya hasilnya selaras dengan Embun
- Bagaimana menjembatani output Stitch (HTML/CSS/screenshot) ke implementasi Android Java native (XML layout)
- Iterasi dan kontrol kualitas

---

## 2. Catatan Realistis Sebelum Mulai

Sebelum kita masuk ke teknis, perlu klarifikasi penting:

### 2.1. Stitch TIDAK Mengexport Android Native XML
Stitch AI mengexport ke: **HTML/CSS, React, Tailwind, Flutter, SwiftUI**. **Tidak ada export ke Android XML view system** (yang kita pakai di Embun).

Implikasi: Stitch berperan sebagai **alat visualisasi dan ideation**, bukan alat code generation untuk Embun. Ada **tahap translasi manual** yang harus dilakukan Claude Desktop dari output Stitch ke XML Android.

### 2.2. Alur yang Realistis
```
┌─────────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│   Stitch    │──►  │  Screenshot  │──►  │  Claude Desktop │──►  │  Android XML │
│  (Design)   │     │  + DESIGN.md │     │  (Translator)│     │  + Java code │
└─────────────┘     └──────────────┘     └──────────────┘     └──────────────┘
```

1. **Stitch** menghasilkan visualisasi UI per layar (screenshot atau live preview)
2. Kita extract **screenshot + DESIGN.md** dari Stitch
3. **Claude Desktop** menerima screenshot + dokumen `06_UI_DESIGN.md` sebagai konteks, lalu generate XML layout Android yang sesuai
4. Kita verifikasi visual, iterasi bila perlu

### 2.3. Mengapa Tetap Pakai Stitch?
- **Visualisasi cepat** sebelum coding — menghindari "coding buta" yang menghasilkan UI yang harus di-rework
- **Iterasi murah** — eksplorasi 5 variasi mood picker di Stitch jauh lebih cepat daripada di Android Studio
- **Bahan diskusi konkret** — saat presentasi atau review, screenshot Stitch lebih mudah dipahami daripada wireframe ASCII
- **Reference untuk vibe coding** — Claude Desktop akan generate XML yang lebih akurat bila punya referensi visual

### 2.4. Mengapa Bukan Figma?
Figma lebih powerful, tapi:
- Kurva belajar lebih curam
- Tidak ada AI generation built-in (kecuali plugin terpisah)
- Stitch lebih cepat untuk "first draft", yang lebih relevan untuk timeline tugas ini

Bila ingin **polish lebih jauh** setelah Stitch, output bisa di-export ke Figma untuk fine-tuning. Tapi untuk versi tugas, Stitch saja cukup.

---

## 3. Setup Awal

### 3.1. Akses Stitch AI
1. Buka [stitch.withgoogle.com](https://stitch.withgoogle.com)
2. Login dengan akun Google
3. Stitch free dengan kuota harian — cukup untuk eksplorasi Embun
4. Buat project baru: nama "Embun", target platform: **Mobile**

### 3.2. Lingkungan Pengembangan
Embun dikembangkan di laptop dengan tiga tools utama:

- **Android Studio** — IDE untuk coding, build, dan testing di emulator
- **Claude Desktop** — aplikasi GUI Claude untuk generate kode, diskusi, dan akses file via MCP
- **Stitch AI** — design tool berbasis web (browser)

Alur kerjanya:
```
Claude Desktop → tulis/edit file .java/.xml di folder repo
       ↓
Android Studio → refresh, build, run di emulator
       ↓
(bila error / mau iterasi) → balik ke Claude Desktop
```

### 3.3. Setup MCP Server untuk Claude Desktop
Claude Desktop punya cara setup MCP berbeda dari Claude Code CLI. Setup-nya lewat file konfigurasi JSON.

#### Langkah 1: Generate Stitch API Key
1. Buka [stitch.withgoogle.com](https://stitch.withgoogle.com), login dengan Google
2. Buka Stitch settings (icon pojok kanan atas)
3. Section "API Key" → "Create key" → copy key dan simpan aman (perlakukan seperti password)

#### Langkah 2: Edit Config Claude Desktop
Lokasi file config:
- **Windows:** `%APPDATA%\Claude\claude_desktop_config.json`
- **macOS:** `~/Library/Application Support/Claude/claude_desktop_config.json`
- **Linux:** `~/.config/Claude/claude_desktop_config.json`

Bila file belum ada, buat baru. Bila sudah ada, tambahkan section `mcpServers` (atau tambahkan entry stitch di section yang sudah ada).

```json
{
  "mcpServers": {
    "stitch": {
      "type": "http",
      "url": "https://stitch.googleapis.com/mcp",
      "headers": {
        "X-Goog-Api-Key": "MASUKKAN_API_KEY_DI_SINI"
      }
    },
    "filesystem": {
      "command": "npx",
      "args": [
        "-y",
        "@modelcontextprotocol/server-filesystem",
        "C:\\path\\ke\\folder\\Embun"
      ]
    }
  }
}
```

Penjelasan:
- **`stitch`** — server untuk akses ke project Stitch
- **`filesystem`** — server untuk akses ke folder repo Embun di laptop. Ganti path sesuai lokasi folder Embun-mu (pakai forward slash `/` di macOS/Linux, double backslash `\\` di Windows). Server filesystem akan jadi cara utama Claude Desktop baca/tulis file dokumentasi dan kode.

#### Langkah 3: Restart Claude Desktop
Tutup aplikasi sepenuhnya (dari taskbar/menu bar, bukan hanya minimize), lalu buka lagi.

#### Langkah 4: Verifikasi
Di chat Claude Desktop, ketik:
> _"List MCP tools yang tersedia."_

Bila list-nya mengandung tools dengan prefix `stitch_` dan `filesystem_`, setup berhasil.

Lalu coba:
> _"List my Stitch projects."_

Bila balikin project "Embun" yang sudah kamu buat, MCP Stitch siap dipakai.

### 3.4. Workflow Komunikasi
Setelah MCP terhubung, Claude Desktop dapat:
- Membaca daftar project Stitch
- Mengambil screenshot suatu layar Stitch sebagai base64 image
- Mengambil HTML/CSS dari layar Stitch
- Mengambil DESIGN.md dari project Stitch
- Membaca file `.md` dan `.java`/`.xml` di folder repo Embun
- Menulis file baru atau mengedit file existing di folder Embun

Ini menggantikan workflow manual "screenshot → upload ke chat" dan "copy-paste kode dari chat ke editor".

### 3.5. Catatan tentang Build & Run
Penting untuk dipahami: **Claude Desktop tidak bisa menjalankan `gradle build` atau membuka emulator**. Tools tersebut hanya tersedia di Claude Code CLI.

Konsekuensi praktis:
- Setelah Claude Desktop generate/edit file → kamu refresh project di Android Studio (otomatis terdeteksi karena file ada di disk)
- Build dan run di Android Studio sendiri (`Shift+F10` atau klik Run)
- Bila ada error compile/runtime → screenshot error atau paste log error ke Claude Desktop → diskusi solusi
- Iterasi: edit file → refresh Android Studio → build → test

Workflow ini sedikit lebih banyak step daripada Claude Code CLI yang bisa langsung run command, **tetapi cukup praktis** dan sebenarnya bagus karena memaksa kamu **paham apa yang di-build** dan **lihat error secara langsung**, bukan auto-fix yang membabi buta.

---

## 4. Strategi Prompting Stitch untuk Embun

Stitch hasil terbaik bila prompt-nya **kaya konteks dan spesifik**. Prompt asal akan menghasilkan UI generik.

### 4.1. Anatomi Prompt Stitch yang Baik
Struktur 5 bagian:
1. **Konteks apk** — apa Embun, untuk siapa
2. **Layar spesifik** — layar mana yang sedang didesain
3. **Konten** — elemen apa saja yang ada di layar
4. **Tone visual** — palet, font, mood
5. **Constraint** — apa yang JANGAN ada

### 4.2. Template Prompt Master

Simpan template ini, pakai untuk setiap layar:

```
I'm designing a mobile app called "Embun" — a quiet daily mood tracker
and reflection journal for Indonesian young adults (18-28).

The app philosophy is "Calm. Brief. Honest." — users open it once a day
at night, pick a mood, write 1-5 sentences, and close. No gamification,
no streaks, no notifications.

Design for: [LAYAR SPESIFIK — misal: "main timeline screen showing past entries"]

The screen should contain:
- [ELEMEN 1]
- [ELEMEN 2]
- ...

Visual tone: sunset / dusk mood. Soft coral (#E8896A), peach (#F4B895),
warm cream background (#FFF8F3), warm dark brown text (#3D2C28).
Typography: Lora serif for headers and dates, Inter sans-serif for body.
Generous whitespace (24dp padding from edges, 16dp+ between cards).
Corner radius 16dp for cards, 999dp pill shape for primary buttons.
Soft, warm shadows (low opacity, high blur).
No bold colors, no fluorescent, no all-caps text.
Mobile portrait, 380dp width.

Avoid: corporate flat Material Design vanilla, cute infantile,
techy/monospace, wellness stereotypes (sage green + leaf icons).

Generate 3 variations of this screen.
```

### 4.3. Contoh Prompt Spesifik per Layar

#### Untuk S-03 Beranda (Timeline)
```
[insert template master di atas, lalu lengkapi:]

Design for: main home screen — a vertical timeline of past journal entries.

The screen should contain:
- Top toolbar: app name "Embun" on the left (Lora serif), search icon on the right
- Scrollable vertical list of entry cards (showing 3-4 cards visible)
- Each card shows: a small colored dot (mood indicator), date in format "Rabu, 13 Mei 2026", a preview of reflection text (italic, 2 lines max with ellipsis), and 1-2 tag chips at the bottom
- Floating Action Button (extended pill style, NOT circle) bottom-right: "+ Catat"
- Bottom navigation with 4 tabs: Hari (active), Kalender, Statistik, Pengaturan

Each card's background should be very subtly tinted with the mood color
(opacity ~12%). Cards have 16dp corner radius and soft shadow.
```

#### Untuk S-07 Create/Edit Entri
```
[insert template master, lalu lengkapi:]

Design for: the entry editor screen — the most emotionally important screen
where users record their day.

The screen should contain:
- Header: "Hari ini, 13 Mei 2026" in large Lora serif (28sp)
- Section "Bagaimana hari ini?" with 7 mood options in a grid layout
  (4 columns × 2 rows, last slot empty). Each mood option is 72×72dp,
  with a custom monoline icon on top and a small label below.
  Mood labels: Senang, Tenang, Biasa, Lelah, Cemas, Sedih, Marah.
- Section "Catat sedikit" with a multiline text input field. No visible
  border, italic placeholder text saying "Tuliskan harimu, sepanjang yang
  dibutuhkan."
- Section "Tag" with a chip-style input field with autocomplete suggestions
- Bottom: pill-shaped primary button "Simpan", full width minus 24dp padding,
  warm coral background

The mood icons are abstract, single-color (each mood's color). Examples:
"Senang" = a simple circle (like a small sun), "Tenang" = two horizontal
wavy lines, "Sedih" = a single water drop, "Marah" = a sharp triangle.

When a mood is selected, it should appear visually distinct (filled with
its color, slight scale up).
```

#### Untuk S-04 Kalender
```
[insert template master, lalu lengkapi:]

Design for: monthly calendar heatmap screen.

The screen should contain:
- Top toolbar: left chevron, current month "Mei 2026" centered (Lora serif),
  right chevron
- Calendar grid 7 columns × 6 rows showing the month
- Each date cell is 40×40dp containing the day number
- Dates with entries show a small mood-colored dot in the cell
- Dates without entries are visually neutral (just the number, no dot, no warning)
- Today's date has a subtle outline circle around it
- Below the grid: a legend showing all 7 mood colors with their labels in small text
- Bottom navigation present
```

### 4.4. Strategi Iterasi
Setelah generation pertama:
1. Pilih variasi yang paling mendekati visi
2. Beri **feedback spesifik** ke Stitch: _"In variation 2, make the cards' shadow softer, reduce the FAB size, and try a slightly warmer cream background."_
3. Iterasi hingga "good enough" — jangan kejar pixel-perfect di Stitch, karena akan di-translate ulang
4. **Stop iterasi setelah 5-6 putaran** per layar. Kalau masih belum cocok, masalahnya mungkin di prompt awal, bukan di iterasi

---

## 5. Daftar Layar yang Harus Didesain di Stitch

Tidak semua 9 layar perlu didesain detail di Stitch. Prioritas berdasarkan kompleksitas visual:

| Layar | Prioritas Stitch | Alasan |
|---|---|---|
| S-01 Splash | Rendah | Sederhana, langsung implementasi |
| S-02 Onboarding | Sedang | Butuh ilustrasi minimal |
| **S-03 Beranda** | **Tinggi** | Layar paling sering dilihat, signature feel |
| **S-04 Kalender** | **Tinggi** | Visual unik (heatmap), butuh validasi sebelum coding |
| S-05 Statistik | Sedang | Layout chart, perlu konfirmasi tone |
| S-06 Pengaturan | Rendah | List standar, tidak butuh Stitch |
| **S-07 Entry Editor** | **Tinggi** | Layar paling emosional, signature mood picker |
| S-08 Detail Entri | Sedang | Layout konfirmasi |
| S-09 Pencarian | Rendah | List dengan filter chips, mirip beranda |

**Mulai dari yang prioritas tinggi.** Tiga layar utama (Beranda, Kalender, Entry Editor) selesai dulu — kalau ini sudah solid, layar lain bisa diimplementasi langsung tanpa Stitch.

---

## 6. Workflow Stitch → Claude Desktop Step by Step

### 6.1. Workflow Manual (Tanpa MCP)
Bila MCP belum disetup atau bermasalah:
1. Di Stitch, design satu layar sampai approved
2. Export sebagai **screenshot PNG** (full screen)
3. Export juga **HTML/CSS** dari panel code
4. Buka Claude Desktop di laptop, di folder Embun
5. Drop screenshot ke conversation
6. Kasih prompt:
   ```
   Convert this Stitch design into an Android XML layout for the
   [NAMA LAYAR] screen of Embun. Follow the design tokens in
   06_UI_DESIGN.md. Use ConstraintLayout as the root. Use Material
   Components for buttons/cards. All user-facing strings go to
   strings.xml in Indonesian. Java code stays in [PACKAGE].
   ```
7. Review hasil XML
8. Test di emulator Android Studio
9. Iterasi: bila tidak sesuai screenshot, kasih feedback spesifik

### 6.2. Workflow Dengan MCP (Lebih Efisien)
1. Di Stitch, design satu layar sampai approved
2. Buka Claude Desktop, kasih prompt langsung:
   ```
   Use Stitch MCP to fetch the "Beranda" screen from my Embun project.
   Take its screenshot and HTML. Then convert it into Android XML layout
   following 06_UI_DESIGN.md design tokens. Save to res/layout/
   fragment_timeline.xml. Make sure the RecyclerView item layout is also
   created at res/layout/item_timeline.xml.
   ```
3. Claude Desktop akan:
   - Panggil Stitch MCP untuk ambil screenshot + HTML
   - Baca `06_UI_DESIGN.md`
   - Generate file XML yang sesuai
4. Build di Android Studio, verifikasi visual
5. Iterasi bila perlu

### 6.3. Apa yang Diharapkan dari Translasi
Claude Desktop akan menerjemahkan:
- HTML tags → Android views (e.g., `<div>` dengan flex → `LinearLayout` atau `ConstraintLayout`)
- CSS colors → `@color/` resource references
- CSS fonts → `android:fontFamily="@font/lora"` references
- CSS padding/margin → dp values di Android
- CSS border-radius → `app:cardCornerRadius` atau drawable XML
- HTML buttons → `MaterialButton` dengan style sesuai

Hasil **tidak akan pixel-perfect** identik dengan Stitch. Itu OK. Yang penting:
- Layout structure benar
- Spacing sesuai 8dp grid Embun
- Warna pakai token dari `colors.xml`
- Font pakai resource yang ter-bundle

---

## 7. DESIGN.md Stitch vs `06_UI_DESIGN.md` Embun

Stitch punya konsep `DESIGN.md` — file portable berisi design tokens.

**Strategi untuk Embun:**
- `06_UI_DESIGN.md` (dokumen kita) adalah **sumber kebenaran final**
- Bila Stitch generate `DESIGN.md` yang berbeda, **dokumen kita yang menang**
- Kita boleh ekspor `DESIGN.md` dari Stitch sebagai bahan referensi, tetapi semua color token, typography, spacing yang akhirnya masuk ke `colors.xml`/`themes.xml` Android mengikuti `06_UI_DESIGN.md`

Bila Stitch menampilkan warna sedikit berbeda dari yang kita definisikan, **jangan tergoda mengganti `06_UI_DESIGN.md`** — sesuaikan prompt Stitch agar match dengan dokumen kita, bukan sebaliknya.

---

## 8. Kontrol Kualitas

Setiap layar setelah implementasi XML, jalankan checklist ini:

- [ ] Layout match dengan Stitch design (struktur, hierarki, spacing besar)
- [ ] Semua warna pakai token dari `colors.xml`, tidak ada hex literal di layout
- [ ] Font pakai resource Lora/Inter, tidak default Roboto
- [ ] Semua string di `strings.xml` dalam bahasa Indonesia
- [ ] Test di emulator Android 10 (API 29), 12 (API 31), dan 14 (API 34)
- [ ] Test di dark mode — pastikan readable dan tetap "Embun"
- [ ] Test landscape orientation (atau force portrait di Manifest bila diputuskan)
- [ ] Test dengan font size sistem 130% (accessibility)
- [ ] Lolos checklist "Apakah Ini Terasa Embun?" di `06_UI_DESIGN.md`

---

## 9. Anti-Pattern: Hal yang HARUS DIHINDARI

### 9.1. "Vibe Translating"
**Jangan** suruh Claude Desktop translate Stitch → XML tanpa memberi konteks dokumen. Hasilnya akan generik dan kehilangan karakter Embun.

❌ Buruk: _"Buat layout XML dari screenshot ini."_
✅ Baik: _"Buat layout XML dari screenshot ini, sesuai dengan design tokens di `06_UI_DESIGN.md` dan scope di `02_SCOPE.md`."_

### 9.2. Skip Stitch karena "Bisa Langsung Coding"
Memang bisa, tapi hasil **80% kasus akan butuh rework UI**. Stitch 20 menit menghemat 2 jam coding ulang.

### 9.3. Pixel-Perfect dari Stitch
Stitch generate desain yang **inspired-by**, bukan **spec-final**. Jangan minta Claude Desktop translate 1:1 sampai pixel — itu mustahil dan tidak perlu.

### 9.4. Pakai Output HTML Stitch Apa Adanya
HTML dari Stitch tidak bisa langsung dipakai di Android. **Jangan paste ke WebView** — itu bertentangan dengan tujuan tugas (native Android).

### 9.5. Generate Semua Layar Sekaligus
**Jangan** suruh Stitch generate 9 layar dalam satu prompt. Setiap layar harus dipikirkan dan di-prompt secara spesifik supaya tone konsisten. Generate satu per satu.

---

## 10. Estimasi Waktu Workflow

Untuk satu layar:

| Tahap | Estimasi Waktu |
|---|---|
| Tulis prompt Stitch | 10 menit |
| Generate + iterasi 3-5 putaran di Stitch | 30-60 menit |
| Export screenshot + HTML | 5 menit |
| Claude Desktop translate ke XML | 15-30 menit |
| Test & refine di Android Studio | 30-60 menit |
| **Total per layar** | **1.5-3 jam** |

Untuk 4 layar prioritas tinggi (Beranda, Kalender, Editor, Detail): **6-12 jam**.

Bila menggunakan MCP integration efisien dan prompt sudah well-crafted, waktu bisa lebih cepat.

---

## 11. Checklist Setup di Awal

Sebelum mulai design pertama di Stitch:
- [ ] Akun Google ready, login ke Stitch
- [ ] Buat project "Embun" target Mobile
- [ ] Stitch API key di-generate dan disimpan aman
- [ ] File `claude_desktop_config.json` ter-update dengan entry `stitch` dan `filesystem`
- [ ] Claude Desktop di-restart dan MCP tools muncul saat ditanya
- [ ] Folder repo Embun sudah ter-init di laptop dan path-nya benar di config filesystem MCP
- [ ] Android Studio sudah bisa buka folder repo Embun sebagai project
- [ ] Dokumen `06_UI_DESIGN.md` dan `02_SCOPE.md` sudah di repo dan terbaca Claude Desktop
- [ ] Template prompt Stitch (section 4.2) disimpan di file scratchpad pribadi atau di `07_STITCH_WORKFLOW.md` ini sendiri sebagai reference

Setelah semua tercentang, mulai dari **S-07 Entry Editor** (layar paling kompleks dan paling emosional — kalau ini berhasil, layar lain mengikuti).
