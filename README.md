<div align="center">

# Embun

**_Sebuah jeda kecil di akhir hari._**

Apk Android mood tracker & jurnal refleksi harian.
Tugas besar mata kuliah **Mobile Programming** — Universitas Jenderal Achmad Yani.

![version](https://img.shields.io/badge/version-1.0.0-E8896A?style=flat-square)
![platform](https://img.shields.io/badge/platform-Android-F4B895?style=flat-square)
![min SDK](https://img.shields.io/badge/minSdk-29-FAE3D4?style=flat-square&labelColor=3D2C28)
![language](https://img.shields.io/badge/language-Java%2017-3D2C28?style=flat-square)
![database](https://img.shields.io/badge/database-Room%20%2F%20SQLite-7A6B66?style=flat-square)

</div>

---

## Tentang

Embun adalah tempat berhenti satu menit di akhir hari. Pengguna membuka apk, memilih mood, menulis 1–5 kalimat tentang harinya, lalu menutup. Tidak ada streak. Tidak ada notifikasi memaksa. Tidak ada AI yang menggurui. Hanya tempat singkat untuk **mengakui hari, lalu kembali ke hidup.**

Tiga nilai inti yang mengarahkan setiap keputusan desain dan kode:

- **Tenang** — palet sunset hangat, animasi lambat, tanpa elemen mencolok
- **Singkat** — satu sesi 1–3 menit, UI yang sengaja tidak nyaman untuk dipakai lama
- **Jujur** — tidak ada gamifikasi, tidak ada validasi semu, tidak menagih kebiasaan

Lihat [docs/01_VISION.md](docs/01_VISION.md) untuk filosofi lengkap.

---

## Pratinjau

| Beranda (Timeline) | Detail Entri | Kalender Heatmap |
|:---:|:---:|:---:|
| <img src="screenshots/01_beranda.png" alt="Beranda Timeline" width="240" /> | <img src="screenshots/02_detail.png" alt="Detail Entri" width="240" /> | <img src="screenshots/03_kalender.png" alt="Kalender Heatmap" width="240" /> |

| Statistik | Pencarian | Pengaturan (Dark) |
|:---:|:---:|:---:|
| <img src="screenshots/04_statistik.png" alt="Statistik Bulanan" width="240" /> | <img src="screenshots/05_pencarian.png" alt="Pencarian dengan Filter" width="240" /> | <img src="screenshots/06_settings_dark.png" alt="Pengaturan Dark Mode" width="240" /> |

---

## Fitur

Sebelas fitur yang masuk scope versi tugas (lihat [docs/02_SCOPE.md](docs/02_SCOPE.md) untuk daftar lengkap berikut alasan apa yang **tidak** dibuat dan kenapa):

| Kode | Fitur | Catatan |
|---|---|---|
| F-01 | Mencatat entri harian | Mood + refleksi opsional + tag opsional |
| F-02 | Sistem mood | 7 preset: Senang, Tenang, Biasa, Lelah, Cemas, Sedih, Marah |
| F-03 | Membaca entri lama | Timeline RecyclerView dengan card per entri |
| F-04 | Sistem tag | Autocomplete dari history, satu kata tanpa spasi |
| F-05 | Edit & hapus entri | Konfirmasi ganda untuk delete, tidak ada undo |
| F-06 | Kalender heatmap bulanan | Custom view, dot mood per tanggal, tap → Detail / Editor |
| F-07 | Statistik bulanan | Mood dominan + distribusi bar chart + total entri |
| F-08 | Pencarian | Keyword + filter mood + filter tag (kombinasi AND) |
| F-09 | Onboarding singkat | 3 layar saat pertama buka, dapat di-skip |
| F-10 | Pengaturan minimal | Tema light/dark/system, hapus semua data, tentang |
| F-11 | Empty states | Ilustrasi tetes embun + pesan ramah di beranda, kalender, pencarian, statistik |

---

## Tech stack

- **Bahasa**: Java 17
- **IDE**: Android Studio Narwhal (2025.1.1)
- **Min SDK / Target / Compile**: 29 / 36 / 36
- **Arsitektur**: MVVM dengan ViewModel + LiveData + Repository
- **Database**: Room (SQLite, lokal, 3 tabel + junction many-to-many)
- **UI**: Material Components 3 + custom theme tokens (palet sunset, Lora/Inter typography fallback, 8dp grid spacing)
- **Navigasi**: Navigation Component dengan custom `NavOptions` untuk cross-fade antar tab
- **Custom views**: `MoodPickerView` (grid 4×2 dengan animasi scale), `CalendarHeatmapView` (canvas-drawn)
- **Charts**: MPAndroidChart untuk distribusi mood (di-strip chrome agar selaras dengan tone)
- **Splash**: `androidx.core.splashscreen`
- **Privasi**: 100% lokal, tidak ada network call, tidak ada akun, tidak ada cloud

Detail dan justifikasi setiap dependency di [docs/05_TECH_STACK.md](docs/05_TECH_STACK.md).

---

## Cara build

### Prasyarat

- Android Studio Narwhal (2025.1.1) atau lebih baru
- JDK 17 (atau JDK yang lebih baru — Gradle 8.13 + AGP 8.11 menerima JDK 21 dan 23)
- Android SDK Platform 36
- Emulator dengan API 29+ atau perangkat fisik Android 10+

### Setup

```bash
git clone https://github.com/IhsanfauzanR/Embun.git
cd Embun
```

Buka folder di Android Studio, **Trust project**, biarkan Gradle sync. Bila prompt SDK Platform 36 belum terinstal, terima permintaan auto-install.

### Build APK debug

```bash
./gradlew assembleDebug
```

APK akan ada di `app/build/outputs/apk/debug/app-debug.apk`.

### Run di emulator / perangkat

Di Android Studio: `Shift + F10`, atau pilih device target di toolbar lalu klik tombol Run.

### Verifikasi data tersimpan

`View → Tool Windows → App Inspection → Database Inspector` saat apk running. Pilih process `com.example.embun` → database `embun.db` → tabel `entries` / `tags` / `entry_tag_cross_ref`. Centang **Live updates** untuk auto-refresh.

---

## Dokumentasi

Embun lahir dari dokumentasi yang ketat — setiap keputusan punya alasan tertulis sebelum kode pertama dibuat. Berkas-berkas di bawah dibaca berurutan untuk memahami project secara menyeluruh:

| Berkas | Pertanyaan yang dijawab |
|---|---|
| [00_OVERVIEW.md](docs/00_OVERVIEW.md) | Apa itu Embun dan bagaimana cara membaca dokumentasi ini? |
| [01_VISION.md](docs/01_VISION.md) | Untuk apa Embun ada? Untuk siapa? Apa nilai intinya? |
| [02_SCOPE.md](docs/02_SCOPE.md) | Apa yang masuk dan apa yang TIDAK masuk ke versi tugas? |
| [03_USER_FLOWS.md](docs/03_USER_FLOWS.md) | Bagaimana pengguna berinteraksi dengan apk? (9 layar + 10 edge case) |
| [04_DATA_MODEL.md](docs/04_DATA_MODEL.md) | Bagaimana data disimpan dan terhubung? (3 tabel Room) |
| [05_TECH_STACK.md](docs/05_TECH_STACK.md) | Library apa yang dipakai dan bagaimana proyek disusun? |
| [06_UI_DESIGN.md](docs/06_UI_DESIGN.md) | Bagaimana Embun terlihat dan terasa? (token palet, tipografi, spacing) |
| [07_STITCH_WORKFLOW.md](docs/07_STITCH_WORKFLOW.md) | Alur Stitch AI untuk eksplorasi UI (opsional) |
| [08_BUILD_ORDER.md](docs/08_BUILD_ORDER.md) | Urutan implementasi 8 fase dari nol hingga selesai |
| [DEMO.md](docs/DEMO.md) | Skrip demo 7 menit + manual test checklist + dataset demo |

---

## Struktur kode

```
app/src/main/
├── java/com/example/embun/
│   ├── EmbunApplication.java       # Application class
│   ├── MainActivity.java           # Single-Activity shell + bottom nav host
│   ├── data/                       # Room schema, DAOs, Repository
│   │   ├── entity/                 # Entry, Tag, EntryTagCrossRef
│   │   ├── dao/                    # EntryDao, TagDao, EntryTagDao
│   │   ├── pojo/                   # EntryWithTags, MoodCount
│   │   └── repository/             # EntryRepository (transactional)
│   ├── ui/                         # MVVM per fitur
│   │   ├── timeline/               # S-03 Beranda
│   │   ├── entry/                  # S-07 Editor + MoodPickerView
│   │   ├── detail/                 # S-08 Detail
│   │   ├── search/                 # S-09 Pencarian
│   │   ├── calendar/               # S-04 Kalender + CalendarHeatmapView
│   │   ├── stats/                  # S-05 Statistik
│   │   ├── settings/               # S-06 Pengaturan
│   │   └── onboarding/             # S-02 Onboarding
│   └── util/                       # DateUtils, MoodPalette, PrefsHelper, ThreadUtils
└── res/                            # Layout, drawable, anim, values (theme)
```

---

## Demo

Untuk presentasi 5–7 menit, ikuti skrip terurut di [docs/DEMO.md](docs/DEMO.md):

1. Pra-demo checklist (H-1)
2. Manual testing per flow (A–J) dan edge case (EC-01..EC-10)
3. Dataset rekomendasi untuk membuat kalender & statistik terlihat hidup
4. Skrip presentasi menit-per-menit dengan talking points
5. Q&A teknis untuk pertanyaan umum

---

## Janji Embun

Sebagai apk yang menyentuh wilayah personal, Embun berjanji pada penggunanya:

1. **Data tidak akan keluar dari perangkat.** Tidak ada server, tidak ada akun, tidak ada cloud.
2. **Tidak akan menampilkan iklan, tidak akan menjual data.**
3. **Tidak akan menghakimi.** Setiap mood diperlakukan sama. Tidak ada warning, tidak ada saran "coba meditasi".
4. **Tidak akan memaksa kebiasaan.** Lewat satu hari atau seminggu — tidak apa-apa. Embun menunggu, tidak menagih.

---

## Konteks

Tugas ini formalnya merupakan tugas kelompok, namun dikerjakan secara mandiri oleh penyusun dokumentasi ini. Anggota lain telah menyatakan tidak terlibat dalam pengembangan. Dokumentasi yang menyertai kode ini berperan sebagai catatan transparan tentang setiap keputusan desain dan implementasi yang diambil sepanjang pengembangan.

---

<div align="center">

_Embun tidak akan ada lama. Tapi sebentar ia ada, dan itu cukup._

</div>
