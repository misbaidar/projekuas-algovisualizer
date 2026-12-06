# Plan Pengerjaan Proyek AlgoVisualizer

Rencana eksekusi untuk aplikasi **Visualisasi Struktur Data & Algoritma** berbasis Spring Boot dengan tema Dark & Neon Pixel Art, disusun dari `docs/spec.md`. Proyek dikerjakan dalam 6 tahap berurutan, dan setiap tahap berakhir dengan **gate konfirmasi** sebelum tahap berikutnya dimulai.

## 1. Ringkasan & Prinsip Eksekusi

| Aspek | Keputusan |
| --- | --- |
| Backend | Java 17+, Spring Boot 3.x, Maven, `spring-boot-starter-web` |
| Frontend | SPA statis di `src/main/resources/static/` (HTML5 + Tailwind CDN + Vanilla JS + SVG) |
| Tanpa Node.js | Semua aset disajikan Spring; cukup `mvn spring-boot:run` |
| Pola inti | **Snapshot Pattern** — backend menjalankan algoritma penuh, merekam tiap perubahan state |
| Gaya visual | Dark & Neon Pixel Art (zero radius, hard shadow, font arcade) |
| Ritme kerja | 1 tahap = 1 modul selesai + 1 gate konfirmasi |

**Aturan keras:**

1. Tidak ada pengerjaan menu 2–6 sebelum Tahap 1 disetujui.
2. Komponen bersama (snapshot model, controller, playback engine, code tracer, design system) dibangun **sekali** di Tahap 1; tahap 2–6 hanya menambah *service* + *renderer*.
3. Setiap menu wajib punya dua mode: **Data Preset** dan **Input Manual**, dengan validasi batas maksimal di backend *dan* frontend.

## 2. Struktur Folder Target

```text
ProjekUAS/
├── pom.xml
├── docs/
│   ├── spec.md
│   └── plan.md
└── src/
    ├── main/
    │   ├── java/com/algovisualizer/
    │   │   ├── AlgoVisualizerApplication.java
    │   │   ├── model/
    │   │   │   ├── StepSnapshot.java
    │   │   │   └── SimulationResponse.java
    │   │   ├── controller/
    │   │   │   └── SimulationController.java
    │   │   ├── service/
    │   │   │   ├── SnapshotRecorder.java
    │   │   │   ├── SortingService.java
    │   │   │   ├── SetService.java
    │   │   │   ├── LinkedListService.java
    │   │   │   ├── BstService.java
    │   │   │   ├── HashTableService.java
    │   │   │   └── GraphBfsService.java
    │   │   ├── source/
    │   │   │   └── CodeLibrary.java
    │   │   └── dto/
    │   │       └── SimulateRequest.java
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── css/style.css
    │           └── js/
    │               ├── app.js
    │               ├── api.js
    │               ├── player.js
    │               ├── tracer.js
    │               └── renderers/
    │                   ├── sortRenderer.js
    │                   ├── setRenderer.js
    │                   ├── linkedListRenderer.js
    │                   ├── bstRenderer.js
    │                   ├── hashRenderer.js
    │                   └── graphRenderer.js
    └── test/java/com/algovisualizer/service/
```

## 3. Kontrak Data Inti

### 3.1 `StepSnapshot`

```java
public class StepSnapshot {
    private int stepNumber;                 // urutan mulai 1
    private int activeLine;                 // nomor baris kode Java (1-based)
    private String description;             // Bahasa Indonesia
    private Object state;                   // bentuk bergantung menu
    private Map<String, Object> pointers;   // i, j, key, head, curr, front, ...
    private List<Object> highlightedIds;    // elemen/node yang disorot
}
```

### 3.2 `SimulationResponse`

```java
public class SimulationResponse {
    private String menu;          // "insertion-sort", "set", ...
    private String sourceCode;    // kode Java yang tampil di panel kanan
    private String codeLanguage;  // selalu "java"
    private List<StepSnapshot> snapshots;
    private Map<String, Object> meta;  // preset, batas input, info tabel
}
```

### 3.3 Bentuk `state` per Menu

| Menu | `state` | `pointers` | `highlightedIds` |
| --- | --- | --- | --- |
| Insertion Sort | `{ array: int[], sortedUntil: int }` | `i`, `j`, `key` | indeks aktif |
| Set | `{ queue: String[], set: String[], rejected: String[] }` | `currentItem` | nilai item |
| Linked List | `{ nodes: [{id,data,nextId}], head, size }` | `head`, `curr`, `prev` | id node |
| BST | `{ nodes: [{id,value,left,right,depth}], root }` | `curr` | id node |
| Hash Table | `{ size: 7, buckets: [{index, chain:[{id,key,value}]}], hash, index, collisions }` | `key`, `hash`, `index`, `curr` |
| Graph BFS | `{ nodes: [...], edges: [[a,b]], visited: [], queue: [] }` | `front`, `current` | id node/edge |

### 3.4 API

```http
GET  /api/menus        -> 6 menu + status (READY/LOCKED) + preset + batas input
POST /api/simulate/{menu}
     body: { "mode": "PRESET" | "MANUAL", "data": [ ... ],
             "options": { "operation": "INSERT" | "SEARCH", "start": "A" } }
     200 : SimulationResponse
     400 : { "error": "..." }
```

Menu yang belum diimplementasikan tetap terdaftar di `/api/menus` dengan status `LOCKED`, sehingga frontend tidak perlu diubah saat tahap berikutnya aktif.

## 4. Design System (Tahap 1, dipakai semua tahap)

**Font:** `Press Start 2P` (judul, tombol), `VT323`/`Silkscreen` (body, label), `JetBrains Mono` (panel kode).

| Token | Nilai | Pemakaian |
| --- | --- | --- |
| `--bg` | `#090A0F` | background + grid radial 16px |
| `--surface` | `#111625` | panel/card |
| `--cyan` | `#00F5D4` | elemen aktif/fokus |
| `--magenta` | `#FF2A85` | perbandingan/collision/ditolak |
| `--green` | `#39FF14` | selesai/terurut/ditemukan/visited |
| `--yellow` | `#FFE600` | key, pointer, baris kode aktif |
| `--text` / `--muted` | `#E2E8F0` / `#94A3B8` | teks utama / sekunder |

**Aturan styling:** `border-radius: 0 !important`; border `2–3px` solid; `box-shadow: 4px 4px 0 #000` + opsional neon glow; tombol `active:translate-x-[2px] active:translate-y-[2px]`; transisi maksimal `120ms`.

**Layout `index.html`:**

1. **Header** — judul arcade + indikator status.
2. **Nav 6 menu** — tab retro; menu 2–6 `LOCKED / COMING SOON`.
3. **Control bar** — toggle `PRESET | MANUAL`, field input + validasi, tombol `SIMULATE`.
4. **Player bar** — `|< RESET`, `< PREV`, `PLAY/PAUSE`, `NEXT >`, slider `0.5x–2x`.
5. **Split 50:50** — kiri: kanvas visualisasi + **Terminal Log**; kanan: **Java Code Tracer** (nomor baris, penanda `▶`, highlight neon pada `activeLine`).

## 5. Rincian Tahap

### TAHAP 1 — Fondasi + Menu 1 (Insertion Sort) — 1–2 hari

**Backend**
- `pom.xml`: Spring Boot 3.x parent, Java 17, `spring-boot-starter-web`, `spring-boot-starter-test`.
- `AlgoVisualizerApplication.java` + `application.properties` (port 8080).
- Model: `StepSnapshot`, `SimulationResponse`, `SimulateRequest`.
- `SnapshotRecorder` — util `record(line, description, state, pointers, highlights)`.
- `SimulationController` — `/api/menus`, `/api/simulate/{menu}` (menu lain -> 501/LOCKED).
- `SortingService` — Insertion Sort dengan pencatatan: ambil `key`, bandingkan `j`, geser, tempatkan; validasi maks 10 angka, rentang 1–99.
- `CodeLibrary` — kode Java Insertion Sort dengan penomoran baris **sinkron** dengan `activeLine`.

**Frontend**
- `index.html` + `style.css`: design system penuh, nav 6 menu (2–6 LOCKED), control bar, player bar, split workspace, terminal log, code tracer.
- `player.js`: playback engine (`snapshots`, `index`, `playing`, `speed`); timer adaptif `baseDelay / speed`, auto-stop di akhir, `prev/next` menghentikan play, `reset` ke langkah 1.
- `tracer.js`: render `sourceCode` per baris, tandai baris aktif, auto-scroll.
- `sortRenderer.js`: bar chart pixel; muted = belum terurut, kuning = `key`, magenta = dibandingkan, hijau = terurut; pointer `i`/`j` di bawah batang.
- Input: preset `[34, 12, 45, 9, 27, 18]` atau CSV manual dengan validasi (≤10, 1–99, hanya angka).

**Kriteria selesai**
- `mvn spring-boot:run` naik tanpa error, halaman terbuka di `http://localhost:8080`.
- Preset dan manual menghasilkan snapshot benar; langkah terakhir array terurut.
- Play/Pause/Next/Prev/Reset + slider kecepatan berfungsi; highlight kode cocok dengan `activeLine`.
- Validasi manual menolak >10 angka / nilai di luar 1–99.
- **Gate:** berhenti, minta konfirmasi + hasil pengujian.

### TAHAP 2 — Menu 2: Set / Himpunan — 0,5–1 hari

- `SetService`: set sebagai array manual (`String[] data` + `size`); iterasi item, cek `contains` (pemindaian linear) -> simpan di `data[size]` atau tolak; snapshot per perbandingan + snapshot ringkasan.
- `state`: `queue`, `set` (urutan penyisipan), `rejected`.
- Renderer: antrean item kiri -> wadah set kanan; animasi tolak magenta.
- Preset `["A","B","A","C","B","D"]`; manual maks 8 item, dipisah koma, trim spasi.
- **Gate:** konfirmasi.

### TAHAP 3 — Menu 3: Singly Linked List — 1 hari

- `LinkedListService`: `insertFirst`, `insertLast`, `delete`, snapshot per langkah termasuk perpindahan `curr`.
- `state`: node `{id, data, nextId}` + `head`; renderer kotak `DATA | NEXT` + panah SVG + label `HEAD`/`CURR`.
- Preset `10 -> 25 -> 40 -> 55`; manual maks 7 node + pilihan operasi.
- **Gate:** konfirmasi.

### TAHAP 4 — Menu 4: Binary Search Tree — 1–1,5 hari

- `BstService`: `insert` (`<` kiri, `>` kanan) dan `search`; snapshot per perbandingan + jalur.
- Layout node dihitung dari level/indeks in-order agar tidak tumpang tindih; edge SVG menyala mengikuti jalur.
- Preset `[50,30,70,20,40,60,80]`; manual maks 9 node; opsi `INSERT` / `SEARCH`.
- **Gate:** konfirmasi.

### TAHAP 5 — Menu 5: Hash Table — Separate Chaining — 0,75–1 hari

- `HashTableService`: ukuran tetap 7, `h = key % 7`; setiap bucket berisi rantai `Node(key, value)`. Collision -> entri baru disambung di ekor rantai bucket yang sama (bukan pindah slot), `collisions` dihitung per penyambungan.
- Value tiap entri diberi label `A–F` sesuai urutan input (form hanya menerima angka sebagai key), sehingga simulasi menampilkan pasangan `key → value`.
- Snapshot: hitung hash, cek bucket, collision, penelusuran rantai (`curr.next`), penyambungan (`curr.next = node`), serta `SEARCH` yang menelusuri rantai sampai `curr.key == key` / `curr == null`.
- Renderer: kotak kalkulasi `key % 7 = h`, tabel bucket 0–6 berisi rantai `15:"A" → 22:"B" → null`, bucket aktif kuning, collision magenta, node ditemukan hijau.
- Preset `[15,22,8,19,29]`; manual maks 6 key; opsi `INSERT` / `SEARCH`.
- **Gate:** konfirmasi.

### TAHAP 6 — Menu 6: Graf BFS — 1–1,5 hari

- `GraphBfsService`: adjacency list (`LinkedHashMap`), `Queue`, `visited`, `order`; snapshot per enqueue/dequeue/visit dan per edge yang dilewati.
- Preset edge `A-B, A-C, B-D, C-E, D-F, E-F` dengan simpul mulai `A`; manual: daftar edge (`A-B, …`, maks 6) + pilihan simpul awal `A–F`, validasi format/duplikat/self-loop.
- Renderer: graf SVG (simpul heksagon) kiri; panel `Queue` (FRONT → REAR), `Visited`, dan `Order` kanan; visited hijau, current kuning, edge aktif kuning, edge pohon BFS hijau.
- Tahap akhir: ringkasan + README cara menjalankan.

## 8a. Status Implementasi

| Tahap | Menu | Status | Catatan |
| --- | --- | --- | --- |
| 1 | Insertion Sort | Selesai | Preset + manual maks 10 angka |
| 2 | Set / Himpunan | Selesai | Duplikat ditolak |
| 3 | Singly Linked List | Selesai | APPEND / PREPEND / DELETE |
| 4 | Binary Search Tree | Selesai | INSERT / SEARCH, layout in-order |
| 5 | Hash Table | Selesai | **Separate chaining** + pasangan key/value `A–F`, INSERT / SEARCH |
| 6 | Graf BFS | Selesai | Queue + Visited + Order, simpul awal dapat dipilih |

## 6. Strategi Verifikasi per Tahap

| Level | Cara cek |
| --- | --- |
| Backend | `mvn -q compile`, lalu `curl` ke `/api/simulate/{menu}` — periksa `activeLine`, urutan `stepNumber`, state akhir |
| Data | Satu kelas uji per service: hasil akhir == algoritma Java referensi |
| Frontend | Jalankan aplikasi, cek halaman terbuka tanpa error konsol, mainkan player, cocokkan highlight kode |
| Integrasi | Satu skenario preset + satu skenario manual per menu |

## 7. Risiko & Mitigasi

| Risiko | Dampak | Mitigasi |
| --- | --- | --- |
| `activeLine` tidak cocok dengan kode tampil | Fitur inti salah sorot | Konstanta baris di `CodeLibrary` + uji jumlah baris |
| Layout SVG BST/graph tumpang tindih | Visual tidak terbaca | Posisi dihitung dari struktur, bukan statis |
| State mutable bocor ke snapshot | Semua langkah terlihat sama | Deep copy array/node sebelum disimpan |
| Snapshot besar | Response lambat | Batas input sudah kecil (≤10) |
| Tailwind CDN diblokir offline | Tampilan rusak | Komponen kritis juga didefinisikan di `style.css` |

## 8. Definition of Done

1. Enam menu aktif dengan Preset + Manual + validasi batas.
2. Tiap langkah menampilkan visual state, pointer, highlight, deskripsi Bahasa Indonesia, dan baris kode tersorot.
3. Satu implementasi playback engine dipakai semua menu.
4. Tema pixel art konsisten (tanpa radius, hard shadow, palet neon).
5. Berjalan dengan `mvn spring-boot:run` di `http://localhost:8080`.
6. README singkat: cara menjalankan + daftar menu.
