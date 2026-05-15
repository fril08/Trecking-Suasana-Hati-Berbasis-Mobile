# Embun

> Apk mood tracker & jurnal refleksi harian — _sebuah jeda kecil di akhir hari._

---

## Tentang Proyek

**Embun** adalah aplikasi Android untuk mencatat suasana hati dan refleksi singkat setiap hari. Pengguna membuka apk sekali sehari, memilih mood, menulis 1–5 kalimat tentang harinya, lalu pelan-pelan menyadari pola perasaannya sendiri lewat kalender dan statistik bulanan.

Proyek ini adalah **tugas besar mata kuliah Mobile Programming** di Universitas Jenderal Achmad Yani. Dibuat menggunakan Android Studio dengan bahasa Java, basis data lokal Room (SQLite), dan diharapkan menampilkan kualitas UI yang membedakannya dari aplikasi sejenis.

---

## Identitas Singkat

| Atribut | Nilai |
|---|---|
| **Nama** | Embun |
| **Tagline** | Sebuah jeda kecil di akhir hari |
| **Platform** | Android (native) |
| **Bahasa** | Java |
| **IDE** | Android Studio (Narwhal) |
| **Database** | Room (SQLite, lokal) |
| **Min SDK** | API 29 (Android 10) |
| **Target / Compile SDK** | API 36 |
| **Arsitektur** | MVVM |
| **Tone Visual** | Petang / sunset — coral, peach, gradient lembut |
| **Bahasa UI** | Bahasa Indonesia |

---

## Cara Membaca Dokumentasi Ini

Dokumentasi dibaca berurutan dari atas ke bawah. Setiap file menjawab satu pertanyaan inti:

| File | Pertanyaan yang dijawab |
|---|---|
| [`01_VISION.md`](01_VISION.md) | Untuk apa Embun ada? Untuk siapa? Apa nilai inti yang dibawa? |
| [`02_SCOPE.md`](02_SCOPE.md) | Apa yang masuk dan apa yang tidak masuk ke versi tugas ini? |
| [`03_USER_FLOWS.md`](03_USER_FLOWS.md) | Bagaimana pengguna berinteraksi dengan apk ini? |
| [`04_DATA_MODEL.md`](04_DATA_MODEL.md) | Bagaimana data disimpan dan terhubung? |
| [`05_TECH_STACK.md`](05_TECH_STACK.md) | Library apa yang dipakai dan bagaimana proyek disusun? |
| [`06_UI_DESIGN.md`](06_UI_DESIGN.md) | Bagaimana Embun terlihat dan terasa? |
| [`07_STITCH_WORKFLOW.md`](07_STITCH_WORKFLOW.md) | Bagaimana alur Stitch AI → Claude Code? |
| [`08_BUILD_ORDER.md`](08_BUILD_ORDER.md) | Urutan implementasi dari hari pertama hingga selesai. |

---

## Konteks Tim

Tugas ini formalnya adalah tugas kelompok, namun dikerjakan secara mandiri oleh anggota yang menyusun dokumentasi ini. Anggota lain telah menyatakan tidak terlibat dalam pengembangan. Dokumentasi ini juga berperan sebagai catatan transparan tentang keputusan-keputusan desain dan implementasi yang diambil sepanjang pengembangan.

---

## Catatan untuk Claude Code

Dokumentasi ini adalah _single source of truth_. Bila ada konflik antara instruksi ad-hoc dan dokumentasi ini, **dokumentasi ini yang menang**. Bila ada yang ambigu, tanyakan sebelum menulis kode. Bila ingin mengubah arsitektur atau scope, sampaikan dulu sebagai usulan — jangan langsung dieksekusi.

---

_Dokumentasi terakhir diperbarui: Mei 2026._
