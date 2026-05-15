# 08 — Build Order

> _Urutan yang baik membuat pekerjaan terasa ringan. Urutan yang buruk membuat pekerjaan terasa mustahil._

---

## 1. Tujuan Dokumen Ini

Dokumen ini memberikan **urutan implementasi konkret** untuk membangun Embun dari nol hingga siap demo. Bukan estimasi waktu kaku, bukan deadline — tapi **urutan logis** yang menjamin:
- Setiap fase punya output yang bisa di-test/dilihat
- Fitur saling bertumpuk dengan benar (foundation dulu, polish belakangan)
- Kalau waktu mepet di tengah, fase yang sudah selesai tetap menghasilkan apk demo yang fungsional

---

## 2. Prinsip Build Order Embun

### 2.1. Build End-to-End Sejak Awal
Jangan bangun semua data layer dulu, baru semua UI. Sebaliknya: pilih satu fitur, bangun end-to-end (data → repo → viewmodel → ui), test, lalu pindah ke fitur berikutnya. **Vertical slice, bukan horizontal layer.**

Alasan: kalau hanya bangun data layer dulu selama 2 hari, kamu tidak punya apa-apa untuk dilihat/dites. Demoralizing. Dengan end-to-end, di hari pertama sudah ada layar Beranda yang bisa create satu entri.

### 2.2. Tier Polish Berlapis
Fase awal = struktur, fungsional, jelek tapi jalan. Fase tengah = visual sesuai design. Fase akhir = animasi & micro-interaction. **Jangan polish satu layar sampai 100% sebelum layar lain selesai 60%.**

### 2.3. Demo-Ready di Setiap Checkpoint
Setiap fase punya **definisi "bisa didemo apa"**. Bila waktu mendadak habis, fase apapun yang sudah tuntas = demo-ready, tidak ada apk setengah jadi yang malu-maluin.

### 2.4. Commit Sering, Pesan Jelas
Setiap fungsi/fitur selesai = commit. Pesan commit pakai Conventional Commits (`feat:`, `fix:`, `chore:`, `style:`). Repo dengan 50 commit bertahap **jauh lebih impresif** daripada 5 mega-commit.

---

## 3. Roadmap 8 Fase

### Fase 0: Setup Lingkungan (Hari ke-0)

**Tujuan:** Tools siap, project bisa di-build kosongan.

- [ ] Install/update Android Studio Narwhal
- [ ] Buat project baru: template "Empty Views Activity", Java, Min SDK 29
- [ ] Setup folder repo Git lokal + remote (GitHub private repo "embun")
- [ ] Setup `.gitignore` Android standard
- [ ] Pindahkan semua 9 file `.md` dokumentasi ke folder `docs/` di repo
- [ ] Setup Claude Desktop MCP (filesystem + stitch) sesuai `07_STITCH_WORKFLOW.md`
- [ ] Setup project di Stitch AI dengan nama "Embun"
- [ ] Build project default Android Studio, install ke emulator, verifikasi "Hello World" jalan
- [ ] First commit: `chore: initial project setup with documentation`

**Definisi selesai:** Apk default jalan di emulator, semua tools siap, dokumentasi ada di repo.

**Demo-ready:** Belum (cuma Hello World), tapi pondasi sudah benar.

---

### Fase 1: Foundation Layer (Data + Theme)

**Tujuan:** Pondasi data dan visual identity. Belum ada UI fungsional.

#### 1.1. Dependencies & Build Configuration
- [ ] Update `build.gradle` (app-level) dengan semua dependency dari `05_TECH_STACK.md`
- [ ] Sync Gradle, pastikan build sukses
- [ ] Configure `compileOptions` Java 17 + `sourceCompatibility` Java 17

#### 1.2. Resources Foundation
- [ ] Buat `colors.xml` lengkap dengan semua token dari `06_UI_DESIGN.md` section 3.1 (light theme)
- [ ] Buat `values-night/colors.xml` dengan dark theme tokens
- [ ] Download font Lora & Inter (dari Google Fonts), letakkan di `res/font/`, buat font family XML
- [ ] Buat `dimens.xml` dengan token spacing 8dp grid (xs, sm, md, lg, xl, 2xl)
- [ ] Buat `themes.xml` custom Material 3 theme "EmbunTheme" yang reference token-token di atas
- [ ] Buat `styles.xml` reusable text styles (display_large, headline, body_large, dst sesuai type scale)
- [ ] Apply theme di `AndroidManifest.xml`

#### 1.3. Application Class & Database
- [ ] Buat `EmbunApplication.java`, register di Manifest
- [ ] Implementasi semua entity Room: `Entry.java`, `Tag.java`, `EntryTagCrossRef.java`
- [ ] Implementasi POJO: `EntryWithTags.java`, `MoodCount.java`
- [ ] Implementasi semua DAO: `EntryDao`, `TagDao`, `EntryTagDao`
- [ ] Implementasi `EmbunDatabase.java` dengan singleton
- [ ] Build project, pastikan Room annotation processor tidak error

#### 1.4. Repository
- [ ] Implementasi `EntryRepository.java` lengkap dengan ExecutorService
- [ ] Implementasi method `saveEntry`, `deleteEntry`, `deleteAllData`, semua getter LiveData wrapper

#### 1.5. Utilities
- [ ] `DateUtils.java` — helper format/parse tanggal `YYYY-MM-DD`, today string, etc.
- [ ] `MoodPalette.java` — mapping nama mood (String) ↔ color resource ID ↔ icon resource ID
- [ ] `PrefsHelper.java` — wrapper SharedPreferences untuk onboarding flag, theme mode
- [ ] `ThreadUtils.java` — kalau perlu, helper switching antar background ↔ main thread

**Definisi selesai:** Bisa insert/read/delete dummy entry via test sederhana (atau debug menu manual). Theme custom terlihat di MainActivity default. Semua resource ter-load.

**Demo-ready:** Belum (masih UI default), tapi data foundation siap.

**Commit checkpoint:**
- `feat(data): add Room entities and DAOs`
- `feat(data): add Repository with ExecutorService threading`
- `style: apply Embun theme tokens (colors, typography, spacing)`

---

### Fase 2: Vertical Slice — Entry Editor (Layar Inti)

**Tujuan:** Layar paling penting (S-07 Create/Edit Entri) jalan end-to-end, mood picker bekerja, entri tersimpan.

> **Kenapa mulai dari Entry Editor, bukan Beranda?** Karena tanpa Entry Editor, tidak ada data untuk Beranda. Entry Editor = sumber data. Bangun ini dulu, langsung bisa fill database dengan entri asli (bukan dummy).

#### 2.1. Layout XML
- [ ] Design Entry Editor di Stitch AI (S-07) sesuai prompt di `07_STITCH_WORKFLOW.md` section 4.3
- [ ] Iterasi Stitch 3-5 kali sampai mendekati visi
- [ ] Claude Desktop translate ke `activity_entry_editor.xml` mengikuti `06_UI_DESIGN.md`
- [ ] Build & preview di Android Studio Layout Inspector

#### 2.2. Mood Icons
- [ ] Design 7 mood icon di Stitch (atau langsung di Claude Desktop sebagai SVG)
- [ ] Convert ke vector drawable Android: `ic_mood_senang.xml`, `ic_mood_tenang.xml`, dst
- [ ] Test rendering di berbagai ukuran (24dp, 32dp, 48dp)

#### 2.3. Custom View: MoodPickerView
- [ ] Implementasi `MoodPickerView.java` sebagai custom `ViewGroup`
- [ ] Layout grid 4×2 dengan 7 mood (1 slot kosong)
- [ ] State: default, selected (dengan animasi scale + warna)
- [ ] Callback `OnMoodSelectedListener`

#### 2.4. ViewModel
- [ ] Implementasi `EntryEditorViewModel.java`
- [ ] State: currentMood (MutableLiveData), reflectionText, tags list, dateOverride
- [ ] Mode handling: CREATE vs EDIT (load existing entry bila edit)
- [ ] Method `saveEntry()` panggil Repository

#### 2.5. Activity
- [ ] Implementasi `EntryEditorActivity.java`
- [ ] Bind layout, observe ViewModel
- [ ] Handle FAB → buka di mode CREATE
- [ ] Handle intent extras → mode EDIT dengan entryId
- [ ] Tag input dengan ChipGroup + autocomplete (atau simple comma-separated dulu, polish nanti)
- [ ] Tombol Simpan: disabled bila mood belum dipilih
- [ ] Dialog konfirmasi "tutup tanpa simpan?" saat back

#### 2.6. Integrasi
- [ ] MainActivity sementara: tombol "Buka Editor" yang launch EntryEditorActivity
- [ ] Test: buat entri baru → cek di database (via Database Inspector Android Studio)
- [ ] Test: edit entri yang sudah ada
- [ ] Test: tutup tanpa simpan → dialog muncul

**Definisi selesai:** Bisa create dan edit entri lengkap (mood, refleksi, tag), data tersimpan persisten setelah apk di-restart.

**Demo-ready:** Sebagian. Apk bisa didemo dengan: "Ini layar input entri. Saya pilih mood, tulis sesuatu, simpan, kemudian saya bisa lihat datanya di database."

**Commit checkpoint:**
- `feat(entry): add EntryEditorActivity with mood picker`
- `feat(entry): integrate Repository for save/update`
- `style(entry): apply Embun visual design to editor screen`

---

### Fase 3: Vertical Slice — Beranda (Timeline)

**Tujuan:** Layar utama (S-03 Beranda) menampilkan list entri yang sudah di-create di Fase 2.

#### 3.1. Layout & RecyclerView
- [ ] Design Beranda di Stitch (S-03) sesuai prompt
- [ ] Translate ke `fragment_timeline.xml` dan `item_timeline.xml`
- [ ] Implementasi `TimelineAdapter.java` dengan ViewHolder pattern
- [ ] Setup RecyclerView dengan LinearLayoutManager + ItemAnimator default
- [ ] Bind data dummy dulu untuk verifikasi visual

#### 3.2. ViewModel & Fragment
- [ ] Implementasi `TimelineViewModel.java`
- [ ] LiveData `List<EntryWithTags>` dari Repository
- [ ] Implementasi `TimelineFragment.java`
- [ ] Observe LiveData → submitList ke adapter
- [ ] Handle empty state: tampilkan placeholder bila list kosong

#### 3.3. MainActivity Skeleton
- [ ] Implementasi `MainActivity.java` dengan Fragment container + Bottom Navigation
- [ ] Bottom nav menu 4 tab (untuk sekarang, hanya tab "Hari" yang fungsional)
- [ ] FAB di MainActivity yang launch EntryEditorActivity
- [ ] Test: create entri di editor → kembali ke Beranda → entri muncul di list

#### 3.4. Tap Card → Detail
- [ ] Sementara, tap card → langsung buka EntryEditorActivity dalam mode EDIT (Detail screen belum dibuat)
- [ ] Verifikasi flow: tap entri → edit → simpan → kembali, perubahan terlihat

**Definisi selesai:** Beranda menampilkan entri dari database, real-time update saat ada entri baru.

**Demo-ready:** Apk bisa didemo dengan flow lengkap: buka apk → lihat list entri → tambah entri → kembali ke list, entri baru muncul.

**Commit checkpoint:**
- `feat(timeline): add Beranda fragment with RecyclerView`
- `feat(main): add MainActivity with bottom navigation skeleton`
- `chore: wire timeline to EntryEditor flow`

---

### Fase 4: Detail Entri & Pencarian Dasar

**Tujuan:** S-08 Detail Entri dan S-09 Pencarian fungsional.

#### 4.1. Detail Entri
- [ ] Design S-08 di Stitch (optional, atau langsung implement berdasar pola dari Editor)
- [ ] Layout `activity_entry_detail.xml`
- [ ] `EntryDetailViewModel.java` — load entry by id
- [ ] `EntryDetailActivity.java`
- [ ] Toolbar dengan overflow menu: Edit, Hapus
- [ ] Edit → launch EntryEditorActivity mode EDIT
- [ ] Hapus → dialog konfirmasi → delete via Repository → finish activity
- [ ] Update Beranda flow: tap card → buka Detail, bukan langsung Edit

#### 4.2. Pencarian
- [ ] Layout `activity_search.xml` dengan SearchView + filter chips horizontal scroll
- [ ] `SearchViewModel.java` — combine 3 LiveData (keyword, selectedMood, selectedTag) → filtered result
- [ ] `SearchActivity.java`
- [ ] `SearchAdapter.java` (bisa reuse TimelineAdapter atau buat baru)
- [ ] Toolbar Beranda: ikon search → launch SearchActivity
- [ ] Empty state pencarian

**Definisi selesai:** CRUD entri penuh. Bisa create, read di Beranda dan Detail, update via Edit, delete dari Detail. Pencarian fungsional.

**Demo-ready:** Apk sudah punya **inti fungsionalitas Embun** — bisa didemo sebagai apk "alpha working version".

**Commit checkpoint:**
- `feat(detail): add EntryDetailActivity with edit/delete actions`
- `feat(search): add SearchActivity with mood and tag filters`

---

### Fase 5: Visualisasi — Kalender & Statistik

**Tujuan:** Dua fitur differentiator visual Embun.

#### 5.1. Kalender Heatmap
- [ ] Design S-04 di Stitch
- [ ] Implementasi `CalendarHeatmapView.java` sebagai custom View
  - Override `onDraw()` untuk gambar grid kalender
  - Method `setMonth(YearMonth)` dan `setMoodData(Map<Date, String>)`
  - Touch handler: tap cell → callback `onDateClicked(Date)`
- [ ] Layout `fragment_calendar.xml` dengan toolbar (chevron prev/next + month title) + CalendarHeatmapView + legend mood
- [ ] `CalendarViewModel.java` — observe entri per bulan dari Repository
- [ ] `CalendarFragment.java`
- [ ] Tap tanggal:
  - Tanggal punya entri → buka EntryDetailActivity
  - Tanggal kosong → buka EntryEditorActivity mode CREATE dengan tanggal pre-filled
- [ ] Aktifkan tab "Kalender" di bottom nav

#### 5.2. Statistik
- [ ] Design S-05 di Stitch
- [ ] Setup MPAndroidChart dependency, customize tampilan agar match Embun (warna palet sunset, no grid lines, no legend default)
- [ ] Layout `fragment_stats.xml` dengan hero section (mood dominan) + bar chart + count card
- [ ] `StatsViewModel.java` — observe mood distribution per bulan
- [ ] `StatsFragment.java`
- [ ] Aktifkan tab "Statistik" di bottom nav
- [ ] Empty state statistik (bulan tanpa entri)

**Definisi selesai:** Semua 4 tab bottom nav fungsional. Kalender heatmap menampilkan mood per tanggal. Statistik menampilkan distribusi mood bulanan.

**Demo-ready:** **Versi lengkap fungsional Embun.** Kalau waktu mepet di titik ini, ini sudah cukup untuk presentasi sukses.

**Commit checkpoint:**
- `feat(calendar): add monthly heatmap with custom view`
- `feat(stats): add monthly mood distribution with MPAndroidChart`

---

### Fase 6: Onboarding, Pengaturan, & Pemolesan UX

**Tujuan:** Layar-layar pendukung dan pengalaman awal pengguna.

#### 6.1. Splash Screen
- [ ] Implementasi splash menggunakan `androidx.core.splashscreen`
- [ ] Configure di `themes.xml` dengan brand color background + logo
- [ ] Splash menampilkan logo + tagline halus selama ~1.2 detik

#### 6.2. Onboarding
- [ ] Layout 3 page onboarding (ViewPager2 + 3 Fragment ringan)
- [ ] `OnboardingActivity.java`
- [ ] Logic: bila `PrefsHelper.isOnboardingCompleted()` → skip langsung ke Main
- [ ] Setelah tap "Mulai" → set flag → launch EntryEditorActivity mode CREATE
- [ ] Setelah tap "Lewati" → set flag → launch MainActivity

#### 6.3. Pengaturan
- [ ] Layout `fragment_settings.xml` dengan section: Tampilan, Data, Tentang
- [ ] `SettingsFragment.java`
- [ ] Tema mode: light / dark / system (bottom sheet picker)
- [ ] Hapus semua data: dua dialog konfirmasi → Repository.deleteAllData()
- [ ] Tentang: versi apk, kredit (dari BuildConfig)
- [ ] Aktifkan tab "Pengaturan" di bottom nav

#### 6.4. Empty States
- [ ] Buat empty state Beranda (belum ada entri sama sekali)
- [ ] Buat empty state Statistik (bulan kosong)
- [ ] Buat empty state Pencarian (tidak ada hasil)
- [ ] Ilustrasi minimal (bisa SVG sederhana, atau dari Stitch)

#### 6.5. Edge Case Handling
- [ ] EC-01: tap tanggal yang sudah ada entri di kalender → buka detail, bukan create duplikat
- [ ] EC-02: tombol simpan disabled tanpa mood
- [ ] EC-04: tag tanpa spasi (sanitize input)
- [ ] EC-05: tidak bisa pilih tanggal future
- [ ] Lihat semua edge case di `03_USER_FLOWS.md`

**Definisi selesai:** Apk lengkap, semua flow di `03_USER_FLOWS.md` ter-cover, edge case ditangani.

**Demo-ready:** **Versi siap presentasi.** Tampilan sudah polished, alur sudah lengkap.

**Commit checkpoint:**
- `feat(onboarding): add 3-screen first-launch onboarding`
- `feat(settings): add settings screen with theme switching`
- `fix: handle edge cases for entry creation`

---

### Fase 7: Polish — Animasi & Micro-interaction

**Tujuan:** Mengangkat dari "fungsional bagus" ke "terasa Embun".

> **Catatan jujur:** Fase ini paling rentan scope creep. Tetapkan **budget waktu maksimal 4 jam** untuk fase ini. Bila waktu sudah mepet ke deadline, **lewati** dan loncat ke Fase 8.

- [ ] Animasi pemilihan mood: scale + color transition (300ms spring)
- [ ] Animasi simpan entri: button shrink + loading + fade transition
- [ ] Animasi entri baru muncul di Beranda: fade-in + slight slide-up
- [ ] Transisi Activity: fade + slide halus (250ms), bukan default Android
- [ ] Transisi Fragment switch di bottom nav: cross-fade 200ms
- [ ] Pengaturan ripple color custom (warm, sesuai accent)
- [ ] Bottom nav: dot indicator custom (bukan pill default Material 3)
- [ ] (Opsional, kalau waktu cukup) Lottie animation untuk mood icon saat dipilih
- [ ] (Opsional) Animasi kalender transition antar bulan (slide horizontal)

**Definisi selesai:** Setiap interaksi terasa "lembut", durasi animasi tidak harsh, transisi tidak default.

**Demo-ready:** **Versi optimal untuk presentasi.** Layar terlihat hidup dan terasa intim.

**Commit checkpoint:**
- `style: add mood selection animations`
- `style: customize activity and fragment transitions`

---

### Fase 8: Testing, Bug Fixing, & Persiapan Demo

**Tujuan:** Stabilkan apk, siapkan presentasi.

#### 8.1. Manual Testing
- [ ] Test semua flow di `03_USER_FLOWS.md` (A sampai J) di emulator API 29
- [ ] Test di emulator API 33-34 (versi populer 2026)
- [ ] Test di perangkat fisik (Android pribadi)
- [ ] Test rotation handling (atau force portrait di Manifest)
- [ ] Test font scaling 130% accessibility
- [ ] Test dark mode di semua layar
- [ ] Test scenario "lewatkan hari": isi entri tanggal 1, 3, 5 → verifikasi kalender display correct
- [ ] Test edge cases EC-01 sampai EC-10

#### 8.2. Bug Fixing
- [ ] Catat semua bug yang ditemukan, fix satu per satu
- [ ] Verifikasi tidak ada memory leak (LeakCanary opsional)
- [ ] Cek log: tidak ada warning yang ngeganggu di Logcat

#### 8.3. Polish Final
- [ ] Update launcher icon dengan logo Embun (drawable + adaptive icon)
- [ ] Tampilan APK saat di home screen Android: ikon embun + label "Embun"
- [ ] Splash screen background + icon final
- [ ] Versi: `versionName = "1.0.0"`, `versionCode = 1`

#### 8.4. Persiapan Demo
- [ ] Buat APK release (debug-signed atau debug build cukup untuk presentasi)
- [ ] Test install APK di perangkat fresh (kosong storage, simulasi user baru)
- [ ] Siapkan **demo script**: urutan klik yang akan dilakukan saat presentasi (5-7 menit)
- [ ] Siapkan **dataset demo**: 15-20 entri sample di 1-2 bulan terakhir, supaya kalender dan statistik terlihat hidup
- [ ] Backup database dengan dataset demo (simpan APK + database file)
- [ ] **Bersihkan repo:** README di GitHub yang clean, link ke dokumentasi, screenshot apk di README
- [ ] Update semua dokumentasi `.md` bila ada deviasi dari implementasi akhir

**Definisi selesai:** Apk stabil, repo rapi, demo siap.

**Demo-ready:** **Final.** Siap presentasi.

**Commit checkpoint:**
- `fix: address bugs found in manual testing`
- `chore: prepare release v1.0.0 for demo`
- `docs: update README with screenshots and demo script`

---

## 4. Estimasi Waktu Kumulatif (Best-Effort, Bukan Janji)

| Fase | Estimasi | Kumulatif |
|---|---|---|
| 0. Setup | 2-3 jam | 3 jam |
| 1. Foundation | 4-6 jam | 9 jam |
| 2. Entry Editor | 4-6 jam | 15 jam |
| 3. Beranda | 3-5 jam | 20 jam |
| 4. Detail & Pencarian | 3-5 jam | 25 jam |
| 5. Kalender & Statistik | 5-8 jam | 33 jam |
| 6. Onboarding & Pengaturan | 4-6 jam | 39 jam |
| 7. Polish Animasi | 2-4 jam | 43 jam |
| 8. Testing & Demo | 3-5 jam | 48 jam |

**Total: ~40-50 jam kerja.**

Dengan vibe coding intensif (4-6 jam efektif per hari): **8-12 hari kalender**.

Dengan ZDIS sprint berjalan paralel (2-3 jam per hari untuk Embun): **2-3 minggu kalender**.

---

## 5. Aturan Saat Stuck

Setiap kali kamu stuck di sebuah masalah > 30 menit:

1. **Identifikasi tipe stuck:**
   - Build error → biasanya dependency / Gradle sync issue
   - Runtime crash → baca Logcat, cari NullPointerException atau Room error
   - UI tidak sesuai → bandingkan dengan `06_UI_DESIGN.md` token, cari mismatch
   - Logic salah → trace flow di `03_USER_FLOWS.md`, cek di mana implementation deviate

2. **Coba urutan ini:**
   - Restart Android Studio
   - Clean Project (Build → Clean Project) + Rebuild
   - Invalidate Caches (File → Invalidate Caches)
   - Sync Gradle Files
   - Cek lagi Logcat dari awal app launch

3. **Bila masih stuck:**
   - Screenshot error/log, paste ke Claude Desktop
   - Sertakan konteks: "Saya sedang di Fase X, file Y, error muncul saat Z"
   - Jangan minta Claude Desktop "fix everything" — minta diagnosis dulu, kemudian solusi step-by-step

4. **Hindari:**
   - Loncat ke fitur lain saat sedang stuck (menumpuk hutang teknis)
   - Copy-paste solusi Stack Overflow tanpa paham (kemungkinan besar bikin masalah baru)
   - Frustasi yang menyalahkan diri sendiri — bug di Android Java itu normal dan punya pola, bukan refleksi kemampuan

---

## 6. Aturan "Kalau Waktu Mepet"

Bila deadline tiba-tiba dipercepat atau kamu kehilangan hari karena alasan lain, ini urutan **yang boleh dikorbankan dari paling akhir ke paling awal:**

1. **Fase 7 (Polish Animasi)** — bisa dilewati sepenuhnya, apk tetap presentable
2. **Fase 6 sub-section 6.4 (Empty states)** — placeholder text minimal cukup
3. **Fase 5 sub-section 5.2 (Statistik)** — bila MPAndroidChart bermasalah, ganti dengan list angka sederhana
4. **Fase 4 sub-section 4.2 (Pencarian)** — bisa dipotong jadi hanya search teks tanpa filter
5. **Fase 6 sub-section 6.2 (Onboarding)** — bisa dilewati, langsung ke Beranda

**Yang TIDAK BOLEH dikorbankan:**
- Fase 0, 1, 2, 3 — foundation + Entry Editor + Beranda
- CRUD lengkap (Create, Read, Update, Delete entri)
- Tema visual Embun (palet, tipografi, spacing)

Bila ketujuh hal di atas tetap solid, Embun tetap bisa didemo dengan baik bahkan tanpa fitur-fitur tambahan.

---

## 7. Checklist Akhir Pra-Demo

H-1 sebelum presentasi, jalankan checklist ini:

- [ ] Apk install bersih di perangkat fisik (bukan emulator) — pastikan tidak crash di startup
- [ ] Database punya dataset demo yang masuk akal (mood beragam, entri di beberapa minggu terakhir)
- [ ] Test demo script dari awal sampai akhir, ukur waktu (target ≤ 7 menit)
- [ ] Perangkat fully charged + cable backup
- [ ] APK backup di Google Drive / cloud (untuk antisipasi perangkat reset)
- [ ] Slide presentasi (kalau diminta) sudah siap — outline:
  1. Slide 1: Embun + tagline + screenshot
  2. Slide 2: Filosofi (3 nilai inti)
  3. Slide 3: Demo live (skip slide, langsung ke apk)
  4. Slide 4: Tech stack singkat
  5. Slide 5: Apa yang dipotong & kenapa (untuk antisipasi pertanyaan)
- [ ] Tidur cukup, jangan SKS — Embun tentang istirahat, presentasinya jangan terbalik.

---

## 8. Setelah Presentasi (Opsional, Pasca-Tugas)

Bila Embun berhasil presentasi dan kamu mau lanjutkan sebagai project pribadi:

**Fitur "Pasca-Tugas" yang menarik (dari daftar OUT di `02_SCOPE.md`):**
- Export PDF bulanan
- Widget home screen
- Reminder notifikasi yang opt-in
- Tema warna alternatif (selain sunset)

**Tapi sebelum itu:** **kembali fokus ke ZDIS sprint.** Embun sudah selesai untuk tujuan akademiknya. Lanjut hanya bila ZDIS sudah di milestone yang sehat.

---

_Embun siap dibangun._
