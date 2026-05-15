# 05 — Tech Stack

> _Pilihan teknologi yang sedikit, tetapi setiap pilihan dipertanggungjawabkan._

---

## 1. Tujuan Dokumen Ini

Dokumen ini mengunci **stack teknologi, struktur proyek, dan konvensi kode** Embun. Bila Claude Code generate kode dengan library di luar dokumen ini, klarifikasi dulu sebelum diterima. Bila ingin tambah dependency baru, harus lolos tes serupa dengan tes scope di `02_SCOPE.md`.

---

## 2. Lingkungan Pengembangan

| Komponen | Versi/Pilihan |
|---|---|
| **IDE** | Android Studio Narwhal (atau lebih baru) |
| **Bahasa** | Java 17 |
| **Build system** | Gradle (Kotlin DSL diperbolehkan walau bahasa kode Java) |
| **Min SDK** | API 29 (Android 10) |
| **Target SDK** | API 36 |
| **Compile SDK** | API 36 |
| **JDK** | 17 (bundled Android Studio) |

**Alasan Java 17:** API 36 mendukungnya, sintaks `var`, switch expression, dan text block sangat mempercepat coding tanpa harus pindah ke Kotlin.

**Alasan Min SDK 29:** mencakup ~95% perangkat Android aktif (Mei 2026), kompatibel dengan API modern seperti `Notification Channels` dan `Scoped Storage` tanpa banyak branching.

---

## 3. Arsitektur: MVVM

Embun menggunakan **Model–View–ViewModel** dengan separasi lapisan yang ketat.

```
┌─────────────────────────────────────────────────────────────┐
│                         UI LAYER                            │
│  Activity / Fragment / Adapter / View                       │
│  - Observasi LiveData                                       │
│  - Render UI, handle user input                             │
│  - TIDAK akses Repository / DAO langsung                    │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                    VIEWMODEL LAYER                          │
│  ViewModel + LiveData/MutableLiveData                       │
│  - State holder untuk UI                                    │
│  - Memanggil Repository                                     │
│  - TIDAK pegang reference ke View / Context Activity        │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                   REPOSITORY LAYER                          │
│  Repository class (singleton)                               │
│  - Abstraksi sumber data                                    │
│  - Menggabungkan beberapa DAO bila perlu                    │
│  - Menyediakan transaction                                  │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                       DATA LAYER                            │
│  Room: Entity / DAO / Database                              │
│  SharedPreferences: simple settings (tema, onboarding flag) │
└─────────────────────────────────────────────────────────────┘
```

**Aturan ketat:**
1. View **tidak boleh** akses Repository atau DAO langsung
2. ViewModel **tidak boleh** import package View (`android.view`, `android.widget`)
3. ViewModel **tidak boleh** simpan reference ke Activity/Fragment (memory leak)
4. Repository **tidak boleh** akses View atau ViewModel

---

## 4. Dependency List

Semua library dengan justifikasi. Bila ada library di luar daftar ini muncul di kode, harus didiskusikan dulu.

### 4.1. AndroidX Core (Wajib)

| Library | Versi (target) | Fungsi |
|---|---|---|
| `androidx.appcompat:appcompat` | 1.7.x | Activity, Material theme support |
| `androidx.core:core` | 1.13.x | Ktx-style helpers |
| `androidx.core:core-splashscreen` | 1.0.x | Splash screen modern (Android 12+ compat) |
| `androidx.constraintlayout:constraintlayout` | 2.2.x | Layout utama |
| `androidx.fragment:fragment` | 1.8.x | Fragment untuk bottom nav screens |
| `androidx.activity:activity` | 1.9.x | Activity helpers |

### 4.2. Lifecycle & ViewModel

| Library | Fungsi |
|---|---|
| `androidx.lifecycle:lifecycle-viewmodel` | ViewModel base class |
| `androidx.lifecycle:lifecycle-livedata` | LiveData |
| `androidx.lifecycle:lifecycle-runtime` | Lifecycle observer |
| `androidx.lifecycle:lifecycle-common-java8` | Anotasi Java |

### 4.3. Room Database (Wajib)

| Library | Fungsi |
|---|---|
| `androidx.room:room-runtime` | Runtime Room |
| `androidx.room:room-compiler` (annotationProcessor) | Code generation |

### 4.4. Material Design 3

| Library | Fungsi |
|---|---|
| `com.google.android.material:material` 1.12.x | Material Components 3 (theme, button, FAB, dialog, bottom nav) |

### 4.5. Navigasi Internal

| Library | Fungsi |
|---|---|
| `androidx.navigation:navigation-fragment` | Navigation Component (untuk bottom nav switching) |
| `androidx.navigation:navigation-ui` | Helpers UI navigation |

### 4.6. RecyclerView

| Library | Fungsi |
|---|---|
| `androidx.recyclerview:recyclerview` 1.3.x | Timeline list & search results |

### 4.7. Chart (Statistik)

| Library | Fungsi |
|---|---|
| `com.github.PhilJay:MPAndroidChart` v3.1.0 | Bar chart, pie chart untuk halaman statistik |

**Catatan:** MPAndroidChart bisa terasa "berat" untuk apk kecil — alternatifnya adalah custom-drawn bar chart pakai Canvas. Bila ingin lebih minimal, ganti ke approach custom Canvas. Diputuskan tetap pakai MPAndroidChart untuk **hemat waktu**, tapi kustomisasi tampilan harus disesuaikan dengan tone Embun (palet sunset, tipografi serif, tanpa grid garis tebal).

### 4.8. Animasi (Opsional, untuk Polish)

| Library | Fungsi |
|---|---|
| `com.airbnb.android:lottie` 6.x | Animasi mood icon (opsional, hanya bila waktu cukup) |

**Lottie adalah _nice to have_, bukan must.** Bila waktu mepet, ganti pakai static drawable.

### 4.9. Testing (Opsional untuk Tugas)

| Library | Fungsi |
|---|---|
| `junit:junit` 4.13 | Unit test |
| `androidx.test.ext:junit` | Instrumented test |
| `androidx.test.espresso:espresso-core` | UI test (opsional) |

**Catatan:** Testing tidak wajib untuk tugas ini, tetapi setidaknya **1 unit test sederhana** untuk Repository disarankan — sebagai bukti pemahaman best practice di presentasi.

---

## 5. Library yang DITOLAK (dan Alasannya)

| Library | Alasan ditolak |
|---|---|
| Retrofit / OkHttp | Tidak ada network call. Embun fully offline. |
| Glide / Picasso | Tidak ada image loading dari URL. |
| Firebase | Bertentangan dengan janji privasi (no cloud). |
| Hilt / Dagger | Overkill untuk scope apk kecil. Singleton manual cukup. |
| RxJava | Overkill. LiveData + ExecutorService cukup. |
| Kotlin Coroutines | Apk pakai Java, tidak relevan. |
| Jetpack Compose | Apk pakai XML view system, sesuai kurikulum kuliah. |
| Timber | Logger custom tidak diperlukan. `Log.d()` standar cukup. |

---

## 6. Struktur Folder Proyek

```
app/
├── src/main/
│   ├── java/com/embun/app/
│   │   ├── EmbunApplication.java         # Application class
│   │   │
│   │   ├── data/                         # Data layer
│   │   │   ├── EmbunDatabase.java
│   │   │   ├── entity/
│   │   │   │   ├── Entry.java
│   │   │   │   ├── Tag.java
│   │   │   │   └── EntryTagCrossRef.java
│   │   │   ├── dao/
│   │   │   │   ├── EntryDao.java
│   │   │   │   ├── TagDao.java
│   │   │   │   └── EntryTagDao.java
│   │   │   ├── pojo/
│   │   │   │   ├── EntryWithTags.java
│   │   │   │   └── MoodCount.java
│   │   │   └── repository/
│   │   │       └── EntryRepository.java
│   │   │
│   │   ├── ui/                           # UI layer
│   │   │   ├── main/
│   │   │   │   └── MainActivity.java
│   │   │   ├── splash/
│   │   │   │   └── SplashActivity.java
│   │   │   ├── onboarding/
│   │   │   │   ├── OnboardingActivity.java
│   │   │   │   └── OnboardingPageFragment.java
│   │   │   ├── timeline/                 # S-03 Beranda
│   │   │   │   ├── TimelineFragment.java
│   │   │   │   ├── TimelineViewModel.java
│   │   │   │   └── TimelineAdapter.java
│   │   │   ├── calendar/                 # S-04 Kalender
│   │   │   │   ├── CalendarFragment.java
│   │   │   │   ├── CalendarViewModel.java
│   │   │   │   └── CalendarHeatmapView.java   # Custom view
│   │   │   ├── stats/                    # S-05 Statistik
│   │   │   │   ├── StatsFragment.java
│   │   │   │   └── StatsViewModel.java
│   │   │   ├── settings/                 # S-06 Pengaturan
│   │   │   │   └── SettingsFragment.java
│   │   │   ├── entry/                    # S-07 Create/Edit
│   │   │   │   ├── EntryEditorActivity.java
│   │   │   │   ├── EntryEditorViewModel.java
│   │   │   │   └── MoodPickerView.java        # Custom view
│   │   │   ├── detail/                   # S-08 Detail
│   │   │   │   ├── EntryDetailActivity.java
│   │   │   │   └── EntryDetailViewModel.java
│   │   │   └── search/                   # S-09 Pencarian
│   │   │       ├── SearchActivity.java
│   │   │       ├── SearchViewModel.java
│   │   │       └── SearchAdapter.java
│   │   │
│   │   └── util/                         # Utility
│   │       ├── DateUtils.java
│   │       ├── MoodPalette.java          # Mapping mood ↔ warna
│   │       ├── PrefsHelper.java          # SharedPreferences wrapper
│   │       └── ThreadUtils.java
│   │
│   ├── res/
│   │   ├── layout/                       # XML layouts
│   │   ├── values/
│   │   │   ├── strings.xml               # Semua text Indonesia
│   │   │   ├── colors.xml                # Palet sunset
│   │   │   ├── themes.xml                # Material 3 theme + Embun custom
│   │   │   ├── dimens.xml                # Spacing system
│   │   │   └── styles.xml                # Reusable text styles
│   │   ├── values-night/                 # Dark theme overrides
│   │   ├── drawable/                     # Vector drawables
│   │   ├── font/                         # Custom font files
│   │   ├── mipmap-*/                     # Launcher icon
│   │   └── navigation/                   # Nav graph XML
│   │
│   └── AndroidManifest.xml
│
├── build.gradle (atau build.gradle.kts)
└── proguard-rules.pro
```

**Aturan struktur:**
- Folder per fitur (`timeline/`, `calendar/`, `entry/`, dst), BUKAN per tipe class (`activities/`, `viewmodels/`, dst). Alasan: ketika kerja di fitur Timeline, semua file relevan ada di satu folder
- Setiap folder fitur isinya max: Activity/Fragment + ViewModel + (Adapter atau Custom View)
- `util/` hanya untuk helper yang lintas-fitur, jangan jadi tempat dumping

---

## 7. Konvensi Penamaan

| Tipe | Konvensi | Contoh |
|---|---|---|
| Class | PascalCase | `EntryEditorActivity` |
| Method | camelCase, kata kerja awal | `saveEntry()`, `loadByDate()` |
| Variable | camelCase | `currentMood`, `entryList` |
| Constant | UPPER_SNAKE_CASE | `MAX_TAG_COUNT`, `DEFAULT_MOOD` |
| Resource ID layout | snake_case dengan prefix tipe | `btn_save`, `tv_title`, `rv_entries` |
| Layout file | `<tipe>_<nama>.xml` | `activity_entry_editor.xml`, `item_timeline.xml` |
| Drawable | `<tipe>_<nama>.xml` | `ic_mood_senang.xml`, `bg_card_entry.xml` |
| String key | snake_case berdasarkan konteks | `tv_empty_state_title`, `btn_save_entry` |

**Prefix Resource ID standar:**
- `btn_` untuk Button / MaterialButton
- `tv_` untuk TextView
- `et_` untuk EditText / TextInputEditText
- `iv_` untuk ImageView
- `rv_` untuk RecyclerView
- `cv_` untuk CardView / MaterialCardView
- `cl_` untuk ConstraintLayout
- `fab_` untuk FloatingActionButton
- `chip_` untuk Chip / ChipGroup
- `ic_` untuk drawable ikon
- `bg_` untuk drawable background

---

## 8. Konvensi Bahasa di Kode vs UI

- **Kode (class name, method, variable):** Bahasa Inggris
- **String resource yang ditampilkan ke pengguna:** Bahasa Indonesia
- **Komentar di kode:** Bahasa Inggris (untuk konsistensi dengan ekosistem Android global)
- **Commit message:** Bahasa Inggris (Conventional Commits style: `feat:`, `fix:`, `chore:`)
- **Dokumen `.md`:** Bahasa Indonesia (ini dokumen untuk tim/diri sendiri, harus terasa familiar)

---

## 9. Standar Threading

- **Operasi DB write:** wajib di `ExecutorService` di Repository
- **Operasi DB read:** pakai LiveData (otomatis di background oleh Room)
- **Update UI:** wajib di main thread (via `Handler(Looper.getMainLooper())` atau observer LiveData)

Pattern standar Repository write:
```java
private final ExecutorService executor = Executors.newSingleThreadExecutor();

public void saveEntry(Entry entry, List<String> tagNames) {
    executor.execute(() -> {
        // operations here
    });
}
```

---

## 10. Pengaturan SharedPreferences

Beberapa nilai sederhana disimpan di SharedPreferences (bukan Room), via wrapper `PrefsHelper`:

| Key | Tipe | Default | Tujuan |
|---|---|---|---|
| `onboarding_completed` | boolean | `false` | Skip onboarding setelah pertama kali |
| `theme_mode` | int | `MODE_NIGHT_FOLLOW_SYSTEM` | Tema gelap/terang/sistem |
| `last_open_timestamp` | long | `0` | Tracking last open (untuk analytics minimal lokal, bila perlu) |

---

## 11. Versi & Build

### versionCode & versionName
- Awal: `versionCode = 1`, `versionName = "0.1.0"`
- Increment `versionCode` setiap APK build untuk demo
- `versionName` ikut Semantic Versioning: `MAJOR.MINOR.PATCH`

### Build Variants
- Hanya `debug` dan `release` (default)
- Release build untuk demo dengan ProGuard minimal (hanya shrink resources)

### Application ID
- `com.embun.app` (singkat, lowercase, tanpa kata reserved Java)

---

## 12. Catatan Khusus untuk Vibe Coding

### Urutan Setup Project (dari nol)
1. **Create new Android Studio project**, template "Empty Views Activity", Java, Min SDK 29
2. **Set up Gradle dependency** sekaligus untuk semua library di atas
3. **Sync Gradle**, pastikan build sukses
4. **Buat package structure** sesuai struktur folder di section 6
5. **Buat `EmbunApplication`** dan register di Manifest
6. **Implement Data Layer** sesuai `04_DATA_MODEL.md`
7. **Buat Repository** + executor
8. **Buat ViewModel skeleton** untuk semua layar
9. **Buat layout XML skeleton** untuk semua layar (placeholder dulu, polish setelah)
10. **Hubungkan satu fitur end-to-end** (rekomendasi: Timeline) sebagai proof of concept arsitektur
11. **Lanjut ke fitur lain** satu per satu

Detail urutan ada di `08_BUILD_ORDER.md`.

### Permintaan Khas ke Claude Code

Bila meminta kode ke Claude Code, pola permintaan yang efektif:
> _"Generate `EntryEditorActivity.java` dan `EntryEditorViewModel.java` sesuai struktur di `05_TECH_STACK.md`. Fitur sesuai F-01 dan F-02 di `02_SCOPE.md`. Layout XML mengikuti panduan di `06_UI_DESIGN.md`. Gunakan Java 17, AndroidX, MVVM."_

Bila Claude Code generate kode dengan deviation:
- Library di luar daftar → tanya dulu sebelum accept
- Pattern non-MVVM → minta refactor
- Bahasa Inggris untuk string yang user-facing → ganti ke Indonesia
