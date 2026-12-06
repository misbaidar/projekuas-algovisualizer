# AlgoVisualizer — Visualisasi Struktur Data & Algoritma

Aplikasi web untuk memvisualisasikan langkah demi langkah enam struktur data & algoritma dengan tema **Dark & Neon Pixel Art**. Backend Spring Boot menjalankan algoritma secara utuh lalu merekam setiap perubahan state (*Snapshot Pattern*); frontend statis memutar snapshot itu lewat playback engine, terminal log, dan Java code tracer.

## Menjalankan

Prasyarat: **JDK 17+**. Node.js tidak diperlukan.

```bash
# Windows (Git Bash / CMD)
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Buka `http://localhost:8080`.

Jika port 8080 sedang dipakai aplikasi lain:

```bash
./mvnw spring-boot:run "-Dspring-boot.run.arguments=--server.port=18080"
```

Hentikan server dengan `Ctrl+C`.

## Daftar Menu

| No | Menu | Preset | Input manual | Opsi |
| --- | --- | --- | --- | --- |
| 1 | Insertion Sort | `34, 12, 45, 9, 27, 18` | maks 10 angka (1–99) | — |
| 2 | Set / Himpunan | `A, B, A, C, B, D` | maks 8 item teks/angka | — |
| 3 | Singly Linked List | `10, 25, 40, 55` | maks 7 node (1–99) | `APPEND` / `PREPEND` / `DELETE` |
| 4 | Binary Search Tree | `50, 30, 70, 20, 40, 60, 80` | maks 9 node (1–99) | `INSERT` / `SEARCH` |
| 5 | Hash Table (Separate Chaining) | key `15, 22, 8, 19, 29` | maks 6 key (0–99) | `INSERT` / `SEARCH` |
| 6 | Graf BFS | edge `A-B, A-C, B-D, C-E, D-F, E-F` | maks 6 edge `A-B` | simpul awal `A–F` |

Catatan tiap menu:

- **Menu 4 & 5**: mode `SEARCH` memakai nilai/angka **terakhir** sebagai target.
- **Menu 5**: tabel 7 bucket, `h = key % 7`. Collision menyambung entri baru di ekor rantai bucket yang sama (bukan pindah slot). Setiap key otomatis diberi value `A–F` sehingga tampil sebagai pasangan `key → value`.
- **Menu 6**: graf tak berarah dari daftar edge; BFS memakai `Queue` + `Visited` dan menampilkan urutan penelusuran serta depth tiap simpul.

## Playback

`RESET`, `PREV`, `PLAY / PAUSE`, `NEXT`, dan slider kecepatan `0.5x–2x`. Panel kanan menyorot baris Java yang sedang dieksekusi (`activeLine`) dan panel kiri menampilkan visual state + deskripsi langkah dalam Bahasa Indonesia.

## API

```http
GET  /api/menus                  -> 6 menu + status (READY/LOCKED) + preset + batas input
POST /api/simulate/{menu}
     body: { "mode": "PRESET" | "MANUAL", "data": [...],
             "options": { "operation": "INSERT", "start": "A" } }
     200 : { menu, sourceCode, codeLanguage: "java", snapshots: [...], meta: {...} }
     400 : { "error": "..." }    // validasi input
```

`menu` yang tersedia: `insertion-sort`, `set`, `linked-list`, `bst`, `hash-table`, `graph-bfs`.

## Struktur Singkat

```text
src/main/java/com/algovisualizer/
├── controller/SimulationController.java   # /api/menus + /api/simulate/{menu}
├── service/                               # satu service per menu + SnapshotRecorder
└── source/CodeLibrary.java                # kode Java yang ditampilkan, nomor baris sinkron
src/main/resources/static/
├── index.html                             # layout + playback bar
├── css/style.css                          # design system pixel art + gaya per menu
└── js/
    ├── app.js, api.js, player.js, tracer.js
    └── renderers/                         # sort, set, linked-list, bst, hash, graph
```

Dokumen spesifikasi dan rencana ada di `docs/spec.md` dan `docs/plan.md`.
