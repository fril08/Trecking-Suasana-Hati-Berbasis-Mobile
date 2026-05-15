# 04 — Data Model

> _Struktur data adalah tulang. UI adalah kulit. Kedua-duanya harus rapi._

---

## 1. Tujuan Dokumen Ini

Dokumen ini mengunci **struktur database** Embun: tabel, kolom, tipe data, relasi, dan operasi query yang dibutuhkan. Implementasi Room (Entity, DAO, Database) di Java akan mengikuti dokumen ini secara harfiah.

**Database engine:** SQLite (via Room).
**Lokasi:** internal storage perangkat (tidak ada akses eksternal).
**Nama database file:** `embun.db`

---

## 2. Daftar Tabel

Embun memiliki **3 tabel** utama:

| Tabel | Fungsi |
|---|---|
| `entries` | Menyimpan satu entri per tanggal (mood + refleksi) |
| `tags` | Master list tag yang pernah dipakai (untuk autocomplete) |
| `entry_tag_cross_ref` | Tabel junction relasi many-to-many antara entries dan tags |

---

## 3. Struktur Tabel Detail

### 3.1. Tabel `entries`

Menyimpan satu entri jurnal per tanggal.

| Kolom | Tipe | Constraint | Keterangan |
|---|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | ID unik entri |
| `entry_date` | TEXT | UNIQUE NOT NULL | Tanggal entri, format `YYYY-MM-DD` |
| `mood` | TEXT | NOT NULL | Salah satu dari 7 mood (lihat enum di bawah) |
| `reflection` | TEXT | NULLABLE | Teks refleksi, boleh kosong |
| `created_at` | INTEGER | NOT NULL | Unix timestamp saat entri pertama dibuat |
| `updated_at` | INTEGER | NOT NULL | Unix timestamp saat terakhir diubah |

**Catatan penting:**
- `entry_date` adalah `UNIQUE` — ini menegakkan aturan "satu entri per tanggal" di level database
- `entry_date` disimpan sebagai TEXT format ISO (`YYYY-MM-DD`), bukan timestamp, supaya query per bulan/per tanggal mudah dengan `LIKE 'YYYY-MM-%'`
- `reflection` boleh `NULL` atau string kosong (sesuai EC-03)
- `created_at` dan `updated_at` untuk tracking, bukan ditampilkan ke pengguna

**Index tambahan:**
- Index pada `entry_date` (otomatis dari UNIQUE constraint)
- Index pada `mood` (untuk filter pencarian by mood)

#### Enum Mood (string yang valid):
```
"senang"    -- Coral terang
"tenang"    -- Peach lembut
"biasa"     -- Krem netral
"lelah"     -- Mauve redup
"cemas"     -- Ungu pucat
"sedih"     -- Biru senja
"marah"     -- Merah bata
```

Validasi enum dilakukan di lapisan kode (ViewModel/Repository), bukan di SQL — karena SQLite tidak mendukung CHECK enum di Room dengan baik di semua versi.

---

### 3.2. Tabel `tags`

Master list semua tag yang pernah dipakai. Tabel ini ada agar pencarian dan autocomplete cepat.

| Kolom | Tipe | Constraint | Keterangan |
|---|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | ID unik tag |
| `name` | TEXT | UNIQUE NOT NULL | Nama tag, lowercase, tanpa spasi (contoh: `kampus`, `pai`) |
| `usage_count` | INTEGER | NOT NULL DEFAULT 0 | Berapa kali tag ini dipakai di entries |

**Aturan:**
- Tag disimpan lowercase otomatis (`#Kampus` → `kampus`)
- Spasi diganti underscore (`tugas akhir` → `tugas_akhir`) — tetapi UI menyarankan one-word
- `usage_count` di-update setiap insert/delete cross_ref (untuk sorting autocomplete: tag yang paling sering dipakai muncul duluan)

---

### 3.3. Tabel `entry_tag_cross_ref`

Junction table untuk relasi many-to-many: satu entri dapat punya banyak tag, satu tag dapat dipakai di banyak entri.

| Kolom | Tipe | Constraint | Keterangan |
|---|---|---|---|
| `entry_id` | INTEGER | NOT NULL, FOREIGN KEY → entries.id | |
| `tag_id` | INTEGER | NOT NULL, FOREIGN KEY → tags.id | |

**Primary key komposit:** (`entry_id`, `tag_id`) — mencegah duplikat
**Cascade behavior:**
- ON DELETE CASCADE pada `entry_id` → bila entri dihapus, cross_ref hilang otomatis
- ON DELETE CASCADE pada `tag_id` → bila tag dihapus, cross_ref hilang otomatis

---

## 4. Relasi Antar Tabel

```
┌──────────────┐         ┌────────────────────────┐         ┌──────────────┐
│   entries    │ 1 ──── *│ entry_tag_cross_ref    │* ───── 1│     tags     │
│              │         │                        │         │              │
│ id (PK)      │         │ entry_id (FK)          │         │ id (PK)      │
│ entry_date   │         │ tag_id (FK)            │         │ name         │
│ mood         │         │                        │         │ usage_count  │
│ reflection   │         │ PK: (entry_id, tag_id) │         │              │
│ created_at   │         └────────────────────────┘         └──────────────┘
│ updated_at   │
└──────────────┘
```

**Hubungan:**
- Satu `Entry` punya 0..n `Tag` (lewat cross_ref)
- Satu `Tag` dipakai di 0..n `Entry` (lewat cross_ref)
- Bila Entry dihapus → semua cross_ref-nya hilang (CASCADE)
- Tag yang tidak terpakai (`usage_count = 0`) **tidak dihapus otomatis** — biarkan tetap ada untuk autocomplete history. Tag akan dihapus hanya dari menu "hapus semua data".

---

## 5. Room Implementation

### 5.1. Java Entity Classes

#### `Entry.java`
```java
@Entity(
    tableName = "entries",
    indices = {@Index(value = "entry_date", unique = true)}
)
public class Entry {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "entry_date")
    public String entryDate;  // format: "YYYY-MM-DD"

    @ColumnInfo(name = "mood")
    public String mood;

    @ColumnInfo(name = "reflection")
    public String reflection;  // nullable

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;
}
```

#### `Tag.java`
```java
@Entity(
    tableName = "tags",
    indices = {@Index(value = "name", unique = true)}
)
public class Tag {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "usage_count")
    public int usageCount;
}
```

#### `EntryTagCrossRef.java`
```java
@Entity(
    tableName = "entry_tag_cross_ref",
    primaryKeys = {"entry_id", "tag_id"},
    foreignKeys = {
        @ForeignKey(
            entity = Entry.class,
            parentColumns = "id",
            childColumns = "entry_id",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = Tag.class,
            parentColumns = "id",
            childColumns = "tag_id",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index("entry_id"),
        @Index("tag_id")
    }
)
public class EntryTagCrossRef {
    @ColumnInfo(name = "entry_id")
    public long entryId;

    @ColumnInfo(name = "tag_id")
    public long tagId;
}
```

### 5.2. POJO untuk Hasil Query Gabungan

#### `EntryWithTags.java`
Digunakan saat menampilkan entri lengkap dengan tag-tagnya.
```java
public class EntryWithTags {
    @Embedded
    public Entry entry;

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = @Junction(
            value = EntryTagCrossRef.class,
            parentColumn = "entry_id",
            entityColumn = "tag_id"
        )
    )
    public List<Tag> tags;
}
```

---

## 6. DAO (Data Access Object)

Embun memiliki **3 DAO** sesuai 3 tabel.

### 6.1. `EntryDao`

Operasi pada tabel entries.

| Method | Return | Tujuan |
|---|---|---|
| `insert(Entry entry)` | `long` (id baru) | Tambah entri baru |
| `update(Entry entry)` | `int` (rows affected) | Update entri (untuk edit) |
| `delete(Entry entry)` | `int` | Hapus entri |
| `deleteAll()` | `int` | Hapus semua entri (untuk fitur "hapus semua data") |
| `getById(long id)` | `LiveData<Entry>` | Ambil satu entri by id |
| `getByDate(String date)` | `LiveData<Entry>` | Ambil entri di tanggal tertentu (untuk cek duplikat / edit hari ini) |
| `getByDateOnce(String date)` | `Entry` (sync) | Versi blocking untuk cek cepat di background thread |
| `getAll()` | `LiveData<List<EntryWithTags>>` | Semua entri descending by date (untuk timeline beranda) |
| `getByMonth(String yearMonth)` | `LiveData<List<Entry>>` | Semua entri di bulan tertentu, format `YYYY-MM` (untuk kalender & statistik) |
| `searchByKeyword(String keyword)` | `LiveData<List<EntryWithTags>>` | Cari di kolom reflection dengan `LIKE %keyword%` |
| `filterByMood(String mood)` | `LiveData<List<EntryWithTags>>` | Semua entri dengan mood tertentu |
| `countByMonth(String yearMonth)` | `LiveData<Integer>` | Total entri di bulan tertentu (untuk statistik) |
| `getMoodDistribution(String yearMonth)` | `LiveData<List<MoodCount>>` | Distribusi mood di bulan tertentu, GROUP BY mood (untuk chart) |

#### POJO Tambahan: `MoodCount`
```java
public class MoodCount {
    public String mood;
    public int count;
}
```

### 6.2. `TagDao`

| Method | Return | Tujuan |
|---|---|---|
| `insert(Tag tag)` | `long` | Tambah tag baru |
| `update(Tag tag)` | `int` | Update tag (untuk increment usage_count) |
| `deleteAll()` | `int` | Hapus semua tag (untuk hapus semua data) |
| `getByName(String name)` | `Tag` (sync) | Cek apakah tag dengan nama tertentu sudah ada |
| `getAll()` | `LiveData<List<Tag>>` | Semua tag, untuk autocomplete |
| `getAllSortedByUsage()` | `LiveData<List<Tag>>` | Tag diurutkan dari yang paling sering dipakai |
| `incrementUsage(long tagId)` | `void` (UPDATE statement) | Increment usage_count |
| `decrementUsage(long tagId)` | `void` | Decrement usage_count |

### 6.3. `EntryTagDao`

| Method | Return | Tujuan |
|---|---|---|
| `insert(EntryTagCrossRef ref)` | `long` | Tambah relasi tag ke entri |
| `delete(EntryTagCrossRef ref)` | `int` | Hapus relasi |
| `deleteByEntry(long entryId)` | `int` | Hapus semua relasi untuk entri tertentu (untuk replace tags saat edit) |
| `filterEntriesByTag(long tagId)` | `LiveData<List<EntryWithTags>>` | Semua entri yang punya tag tertentu (untuk filter pencarian) |

---

## 7. Database Class

```java
@Database(
    entities = {Entry.class, Tag.class, EntryTagCrossRef.class},
    version = 1,
    exportSchema = true
)
public abstract class EmbunDatabase extends RoomDatabase {
    public abstract EntryDao entryDao();
    public abstract TagDao tagDao();
    public abstract EntryTagDao entryTagDao();

    private static volatile EmbunDatabase INSTANCE;

    public static EmbunDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (EmbunDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        EmbunDatabase.class,
                        "embun.db"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
```

**Catatan:**
- `exportSchema = true` — menyimpan schema JSON di folder `app/schemas` (berguna untuk migrasi di masa depan)
- Migration belum dibuat di versi tugas. Bila ada perubahan schema di tengah pengembangan, _destroy and recreate_ saja (`.fallbackToDestructiveMigration()` di builder).

---

## 8. Repository Pattern (Lapisan di Atas DAO)

Repository memisahkan ViewModel dari DAO langsung, supaya logic seperti "tambah entri + tambah tag + tambah cross_ref" terbungkus rapi.

### `EntryRepository`
Operasi utama:
- `saveEntry(Entry entry, List<String> tagNames)` — transaction yang:
  1. Insert atau Update entry
  2. Untuk setiap tagName: cek apakah Tag sudah ada → bila tidak, insert baru → increment usage_count
  3. Hapus cross_ref lama untuk entri ini (bila edit)
  4. Insert cross_ref baru
- `deleteEntry(Entry entry)` — transaction yang:
  1. Untuk setiap tag terkait: decrement usage_count
  2. Delete entry (cross_ref hilang via CASCADE)
- `deleteAllData()` — transaction yang menghapus semua tabel
- Wrapper untuk semua getter LiveData

Semua transaction menggunakan `@Transaction` annotation atau `RoomDatabase.runInTransaction()`.

---

## 9. Aturan Threading

- **Semua operasi write (insert/update/delete) WAJIB di background thread.** Pakai `Executors.newSingleThreadExecutor()` di Repository atau `ExecutorService` yang diinjeksi.
- **Operasi read LiveData boleh dipanggil di main thread** — Room sudah menanganinya.
- **Operasi read sync (`getByDateOnce`, `getByName`)** harus dipanggil di background thread.

Pelanggaran threading akan membuat Room crash di runtime — ini bagus, akan ketahuan saat testing.

---

## 10. Sample Query SQL (Untuk Referensi DAO)

Beberapa query non-trivial yang akan dipakai di DAO, ditulis di sini supaya developer paham logikanya:

### Distribusi Mood per Bulan
```sql
SELECT mood, COUNT(*) as count
FROM entries
WHERE entry_date LIKE :yearMonth || '-%'
GROUP BY mood
ORDER BY count DESC;
```

### Pencarian Refleksi by Keyword
```sql
SELECT * FROM entries
WHERE reflection LIKE '%' || :keyword || '%'
ORDER BY entry_date DESC;
```

### Entri di Bulan Tertentu
```sql
SELECT * FROM entries
WHERE entry_date LIKE :yearMonth || '-%'
ORDER BY entry_date ASC;
```

### Total Entri di Bulan Tertentu
```sql
SELECT COUNT(*) FROM entries
WHERE entry_date LIKE :yearMonth || '-%';
```

---

## 11. Catatan untuk Vibe Coding

Saat Claude Code generate kode database layer:
1. **Buat semua Entity class dulu** — semua 3 entity sekaligus, supaya import-an dan relasi tidak break
2. **Build project** — pastikan Room annotation processor jalan tanpa error
3. **Buat DAO satu per satu** — mulai dari `EntryDao` karena paling besar
4. **Buat POJO** (`EntryWithTags`, `MoodCount`) sebelum DAO method yang menggunakannya
5. **Buat Database class terakhir** — setelah semua entity dan DAO siap
6. **Tes manual** dengan inserting dummy data via debug menu, sebelum lanjut ke UI

Kesalahan paling umum saat generate Room code:
- Lupa annotation `@Embedded` atau `@Relation`
- Salah `parentColumns` / `childColumns` di `ForeignKey`
- Method DAO return type tidak match query (misal: `LiveData<Entry>` padahal query return `List`)
- Lupa annotation `@Transaction` di method yang punya `@Relation`

Bila ada error di compile, baca pesan error Room dengan teliti — biasanya sangat eksplisit.
