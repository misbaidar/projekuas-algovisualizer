# AlgoVisualizer

**Visualisasi Struktur Data dan Algoritma berbasis Java dengan tampilan retro arcade**

AlgoVisualizer membantu memahami cara kerja algoritma dan struktur data melalui animasi langkah demi langkah. Setiap algoritma dijalankan **utuh di backend Java**, lalu setiap perubahan kondisi pentingnya direkam sebagai snapshot. Browser memutar snapshot tersebut dan menyorot baris kode Java yang sedang dijelaskan.

---

## Daftar Isi

- [Fitur](#fitur)
- [Teknologi](#teknologi)
- [Persyaratan](#persyaratan)
- [Menjalankan Aplikasi](#menjalankan-aplikasi)
- [Halaman Aplikasi](#halaman-aplikasi)
- [Cara Menggunakan](#cara-menggunakan)
- [Menu Algoritma](#menu-algoritma)
- [Endpoint API](#endpoint-api)
- [Struktur Proyek](#struktur-proyek)
- [Alur Sistem](#alur-sistem)
- [Perintah Maven](#perintah-maven)
- [Konfigurasi](#konfigurasi)
- [Pengujian](#pengujian)
- [Deploy Gratis tanpa Docker](#deploy-gratis-tanpa-docker)
- [Pemecahan Masalah](#pemecahan-masalah)
- [Dokumentasi Tambahan](#dokumentasi-tambahan)

---

## Fitur

- Enam materi struktur data dan algoritma: Insertion Sort, Set, Singly Linked List, Binary Search Tree, Hash Table, dan Graf BFS.
- Dua mode data untuk setiap menu: **PRESET** dan **MANUAL**.
- Validasi input di browser **dan** di server.
- Visualisasi langkah demi langkah dengan snapshot.
- Kontrol pemutar: reset, sebelumnya, putar/jeda, berikutnya, dan kecepatan `0.5x`–`2x`.
- Highlight baris kode Java yang sedang dijelaskan (`activeLine`).
- Terminal log berbahasa Indonesia untuk setiap langkah.
- Tampilan dark neon bertema retro arcade.
- Tidak memerlukan Node.js atau proses build frontend terpisah.
- Tidak memerlukan database; semua state hidup di memori selama satu request.

---

## Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa backend | Java 17 |
| Framework | Spring Boot 3.3.5 (`spring-boot-starter-web`) |
| Build tool | Apache Maven (Maven Wrapper disertakan) |
| Server | Embedded Tomcat |
| Frontend | HTML5, CSS, Vanilla JavaScript, SVG, Tailwind CDN |
| API | REST JSON |
| Pengujian | JUnit 5 melalui `spring-boot-starter-test` |
| Pengembangan | Spring Boot DevTools dan LiveReload |

---

## Persyaratan

Pastikan perangkat telah memiliki:

- JDK 17 atau yang lebih baru
- Git (opsional, untuk menyalin repositori)
- Browser modern
- Terminal PowerShell, Command Prompt, atau terminal IDE

Tidak diperlukan Node.js atau npm karena frontend disajikan langsung oleh Spring Boot.

Periksa instalasi Java:

```bash
java -version
```

---

## Menjalankan Aplikasi

### Windows

Menjalankan aplikasi biasa:

```powershell
.\mvnw.cmd spring-boot:run
```

Mode pengembangan (Spring Boot + sinkronisasi aset frontend):

```powershell
.\scripts\dev.cmd
```

Skrip [dev.cmd](scripts/dev.cmd) memanggil [dev.ps1](scripts/dev.ps1), yang:

- Menyalin HTML, CSS, dan JavaScript ke `target/classes/static` setiap 500 ms.
- Menghapus berkas di `target/classes/static` yang sudah tidak ada di sumbernya.
- Menjalankan `mvnw.cmd spring-boot:run` di jendela terminal yang sama.
- Menghentikan server saat skrip dihentikan.

Setelah server menyala, buka:

```text
http://localhost:8080
```

Untuk menghentikan server dan watcher, tekan `Ctrl+C`.

### Linux atau macOS

```bash
./mvnw spring-boot:run
```

Skrip `scripts/dev.ps1` hanya untuk Windows (PowerShell). Setelah server menyala, buka `http://localhost:8080` dan tekan `Ctrl+C` untuk berhenti.

### Jika Port 8080 Sudah Digunakan

Windows:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=18080"
```

Linux atau macOS:

```bash
./mvnw spring-boot:run "-Dspring-boot.run.arguments=--server.port=18080"
```

Kemudian buka `http://localhost:18080`.

---

## Halaman Aplikasi

| Alamat | Isi |
|---|---|
| `/` | Aplikasi utama: navigasi menu, panel input, pemutar, kanvas visualisasi, terminal log, dan Java code tracer. |
| `/kelompok-system-map.html` | **Peta sistem** untuk anggota kelompok: arsitektur, alur request, kontrak snapshot, cara kerja playback, ringkasan enam algoritma, dan batas sistem. |
| `/diagrams.html` | Halaman panduan versi lama dengan materi serupa dalam bentuk lebih ringkas. |

Halaman `/kelompok-system-map.html` dan `/diagrams.html` sengaja **tidak ditautkan** dari antarmuka utama dan harus dibuka dengan mengetik alamatnya. Keduanya hanya halaman statis biasa, bukan halaman privat: siapa pun yang mengetahui URL dapat membukanya selama server berjalan.

---

## Cara Menggunakan

1. Jalankan aplikasi dan buka `http://localhost:8080`.
2. Pilih salah satu dari enam menu.
3. Pilih mode **PRESET** atau **MANUAL**.
4. Untuk mode manual, masukkan data sesuai batas dan format yang ditampilkan; pada menu beropsi, pilih operasi atau simpul awal.
5. Tekan **SIMULATE**.
6. Gunakan kontrol pemutar:

| Tombol | Fungsi |
|---|---|
| `RESET` | Kembali ke langkah pertama |
| `PREV` | Mundur satu langkah |
| `PLAY / PAUSE` | Memutar atau menjeda animasi |
| `NEXT` | Maju satu langkah |
| Speed | Mengubah kecepatan `0.5x` sampai `2x` |

Panel kiri menampilkan visualisasi, legenda warna, dan deskripsi langkah pada terminal log. Panel kanan menampilkan kode Java beserta nomor baris dan penanda baris yang sedang dijelaskan.

Catatan: kode pada panel tracer adalah **kode pembelajaran** yang dipetakan manual ke snapshot melalui `CodeLibrary`. Ini bukan debugger JVM; algoritma nyata dijalankan oleh service, lalu snapshot diselaraskan dengan nomor baris kode tersebut.

---

## Menu Algoritma

| No | Menu (ID) | Preset | Input manual | Opsi |
|---:|---|---|---|---|
| 1 | Insertion Sort (`insertion-sort`) | `34, 12, 45, 9, 27, 18` | Maks. 10 angka, `1–99` | — |
| 2 | Set / Himpunan (`set`) | `A, B, A, C, B, D` | Maks. 8 item teks/angka, dipisah koma | — |
| 3 | Singly Linked List (`linked-list`) | `10, 25, 40, 55` | Maks. 7 angka, `1–99` | `APPEND`, `PREPEND`, `DELETE` |
| 4 | Binary Search Tree (`bst`) | `50, 30, 70, 20, 40, 60, 80` | Maks. 9 angka, `1–99` | `INSERT`, `SEARCH` |
| 5 | Hash Table (`hash-table`) | `15, 22, 8, 19, 29` | Maks. 6 key, `0–99` | `INSERT`, `SEARCH` |
| 6 | Graf BFS (`graph-bfs`) | Edge `A-B, A-C, B-D, C-E, D-F, E-F` | Maks. 6 edge format `A-B`, simpul `A–F` | Simpul awal `A–F` |

Catatan:

- **Set** menyimpan item unik sesuai urutan kedatangan; duplikat ditolak dan dicatat pada `rejected`.
- **Linked List** `APPEND` menambah di ekor, `PREPEND` menaruh setiap nilai di depan (urutan input jadi terbalik), dan `DELETE` menambahkan seluruh input lalu menghapus node terakhir.
- **BST** dan **Hash Table** mode `SEARCH` memakai nilai/key terakhir dari input sebagai target, setelah seluruh input dimasukkan.
- **Hash Table** memiliki tujuh bucket dengan `hash = key % 7`. Collision ditangani dengan separate chaining: entri baru disambung di ekor rantai bucket yang sama, bukan pindah slot. Setiap key otomatis diberi value `A–F` sesuai urutan input.
- **Graf BFS** bersifat tak berarah dan memakai queue serta visited set. Simpul awal harus ada pada graf; jika tidak, server menolak request.
- Mode `PRESET` mengabaikan isi `data`; data preset ditentukan service masing-masing.

---

## Endpoint API

### Daftar Menu

```http
GET /api/menus
```

Mengembalikan array metadata enam menu: `no`, `id`, `title`, `category`, `status`, `preset`, `input` (`type`, `maxItems`, `minValue`, `maxValue`, `placeholder`, `hint`), dan `option` bila menu memiliki pilihan operasi. Frontend memakai respons ini untuk membangun navigasi dan form, sehingga tidak ada daftar menu yang di-hardcode di JavaScript.

### Menjalankan Simulasi

```http
POST /api/simulate/{menu}
Content-Type: application/json
```

Body:

```json
{
  "mode": "MANUAL",
  "data": [34, 12, 45, 9, 27, 18],
  "options": {
    "operation": "INSERT",
    "start": "A"
  }
}
```

- `mode`: `PRESET` atau `MANUAL` (default `PRESET`).
- `data`: daftar angka atau teks; diabaikan saat mode `PRESET`.
- `options`: opsional, berisi `operation` (linked list, BST, hash table) atau `start` (graf BFS).

Contoh dengan curl:

```bash
curl -X POST http://localhost:8080/api/simulate/insertion-sort \
  -H "Content-Type: application/json" \
  -d '{"mode":"PRESET","data":[]}'
```

Contoh dengan PowerShell:

```powershell
$body = @{
    mode = "PRESET"
    data = @()
} | ConvertTo-Json

Invoke-RestMethod `
    -Uri "http://localhost:8080/api/simulate/insertion-sort" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body
```

ID menu yang tersedia: `insertion-sort`, `set`, `linked-list`, `bst`, `hash-table`, `graph-bfs`.

Respons berhasil (`SimulationResponse`):

```json
{
  "menu": "insertion-sort",
  "sourceCode": "public class InsertionSort { ... }",
  "codeLanguage": "java",
  "snapshots": [
    {
      "stepNumber": 1,
      "activeLine": 5,
      "description": "Inisialisasi: n = 6 elemen. Bagian terurut dimulai dari indeks 0.",
      "state": { "array": [34, 12, 45, 9, 27, 18], "sortedUntil": 1, "length": 6 },
      "pointers": {},
      "highlightedIds": []
    }
  ],
  "meta": { "algorithm": "Insertion Sort", "mode": "PRESET" }
}
```

### Penanganan Error

| Kondisi | Status | Body |
|---|---|---|
| Mode, jumlah data, rentang nilai, operasi, edge, atau simpul awal tidak valid | `400` | `{ "error": "..." }` |
| ID menu tidak dikenal | `501` | `{ "error": "Menu '...' masih LOCKED (COMING SOON)..." }` |

Validasi browser hanya untuk umpan balik cepat; validasi server tetap menjadi pemeriksaan utama karena API dapat dipanggil langsung tanpa UI.

---

## Struktur Proyek

```text
.
├── pom.xml
├── mvnw
├── mvnw.cmd
├── README.md
├── docs/
│   ├── spec.md
│   └── plan.md
├── scripts/
│   ├── dev.cmd
│   └── dev.ps1
└── src/
    ├── main/
    │   ├── java/com/algovisualizer/
    │   │   ├── AlgoVisualizerApplication.java
    │   │   ├── controller/
    │   │   │   └── SimulationController.java
    │   │   ├── dto/
    │   │   │   └── SimulateRequest.java
    │   │   ├── model/
    │   │   │   ├── SimulationResponse.java
    │   │   │   └── StepSnapshot.java
    │   │   ├── service/
    │   │   │   ├── SnapshotRecorder.java
    │   │   │   ├── SortingService.java
    │   │   │   ├── SetService.java
    │   │   │   ├── LinkedListService.java
    │   │   │   ├── BstService.java
    │   │   │   ├── HashTableService.java
    │   │   │   └── GraphBfsService.java
    │   │   └── source/
    │   │       └── CodeLibrary.java
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── kelompok-system-map.html
    │           ├── diagrams.html
    │           ├── css/
    │           │   └── style.css
    │           └── js/
    │               ├── api.js
    │               ├── app.js
    │               ├── player.js
    │               ├── tracer.js
    │               └── renderers/
    │                   ├── sort-renderer.js
    │                   ├── set-renderer.js
    │                   ├── linked-list-renderer.js
    │                   ├── bst-renderer.js
    │                   ├── hash-renderer.js
    │                   └── graph-renderer.js
    └── test/java/com/algovisualizer/service/
        └── SortingServiceTest.java
```

Folder `target/` adalah hasil build Maven dan akan ditimpa setiap kali build dijalankan. Jangan mengedit berkas di dalamnya.

---

## Alur Sistem

```text
Browser
  -> GET /api/menus            (navigasi + batas input)
  -> POST /api/simulate/{menu} (mode, data, options)
  -> SimulationController      (memilih service, memetakan error)
  -> service algoritma         (validasi + eksekusi penuh)
  -> SnapshotRecorder          (state, pointers, highlight, activeLine)
  -> SimulationResponse        (sourceCode + snapshots + meta, satu respons JSON)
  -> app.js + player.js        (indeks snapshot, timer browser)
  -> renderer + tracer.js      (kanvas, terminal log, baris kode aktif)
```

Poin penting:

- Simulasi bersifat sinkron dan stateless. Tidak ada streaming, WebSocket, database, atau riwayat simulasi.
- Seluruh snapshot dikirim dalam satu respons; tombol playback hanya mengubah indeks di browser.
- Setiap service membentuk `state` sesuai kebutuhannya, sehingga tiap renderer membaca bentuk state yang berbeda.

---

## Perintah Maven

| Perintah | Fungsi |
|---|---|
| `.\mvnw.cmd spring-boot:run` | Menjalankan aplikasi dari source |
| `.\scripts\dev.cmd` | Menjalankan aplikasi + sinkronisasi aset frontend |
| `.\mvnw.cmd test` | Menjalankan pengujian otomatis |
| `.\mvnw.cmd package` | Membuat JAR di `target/algovisualizer-1.0.0.jar` |
| `java -jar target\algovisualizer-1.0.0.jar` | Menjalankan hasil build |
| `.\mvnw.cmd clean package` | Build bersih dari awal |

Ganti `.\mvnw.cmd` dengan `./mvnw` pada Linux atau macOS.

---

## Konfigurasi

Konfigurasi utama ada di [src/main/resources/application.properties](src/main/resources/application.properties):

```properties
spring.application.name=algovisualizer
server.port=${PORT:8080}
server.error.whitelabel.enabled=true
spring.devtools.restart.enabled=true
spring.devtools.livereload.enabled=true
```

- `server.port` memakai variabel lingkungan `PORT` bila tersedia, dan `8080` saat dijalankan lokal.
- DevTools memantau perubahan kelas Java dan mengaktifkan LiveReload pada port `35729`.
- LiveReload tidak berjalan pada JAR hasil `package`, karena DevTools dinonaktifkan pada build produksi.

---

## Pengujian

```bash
./mvnw test
```

Pengujian otomatis saat ini mencakup **Insertion Sort** melalui `SortingServiceTest`, yang memeriksa snapshot pergeseran dan hasil akhir array. Service lain belum memiliki pengujian otomatis; verifikasi manual dapat dilakukan lewat UI atau dengan memanggil `POST /api/simulate/{menu}`.

---

## Deploy Gratis tanpa Docker

Proyek ini dapat di-deploy ke Railway langsung dari GitHub tanpa membuat `Dockerfile`. Railway mendeteksi Java dari `pom.xml` dan menggunakan Railpack untuk membangun aplikasi.

1. Pastikan perubahan proyek sudah di-push ke repository GitHub.
2. Buat proyek baru di [Railway](https://railway.com/) dan pilih **Deploy from GitHub repo**.
3. Pilih repository AlgoVisualizer. Railway akan mendeteksi dan membangun aplikasi Spring Boot secara otomatis.
4. Di pengaturan service, tambahkan variable `RAILPACK_JDK_VERSION` dengan nilai `17`.
5. Setelah deploy berhasil, buka **Settings → Networking → Generate Domain** untuk mendapatkan URL publik.

Konfigurasi port aplikasi menggunakan `PORT` dari platform, dan tetap memakai port `8080` saat dijalankan secara lokal.

Paket gratis Railway mencakup kredit penggunaan bulanan, bukan layanan yang selalu aktif tanpa batas. Service dapat tidur saat tidak digunakan, dan batas resource maupun kredit dapat berubah. Periksa [detail paket Railway](https://railway.com/pricing) sebelum deploy.

---

## Pemecahan Masalah

### `java` atau JDK tidak ditemukan

Pastikan JDK 17 atau lebih baru sudah terpasang dan konfigurasi `JAVA_HOME` sudah benar.

```bash
java -version
```

### Port 8080 sedang digunakan

Jalankan aplikasi pada port lain seperti `18080`, atau hentikan aplikasi yang menggunakan port 8080. Variabel lingkungan `PORT` juga dapat dipakai:

```bash
PORT=18080 ./mvnw spring-boot:run
```

### Halaman tidak muncul

Pastikan server sudah selesai dijalankan, lalu akses `http://localhost:8080`. Jika muncul pesan **"Tidak bisa menghubungi server"** di halaman, berarti permintaan API gagal: periksa terminal apakah Spring Boot masih berjalan.

### Perubahan frontend tidak muncul

Saat memakai `.\scripts\dev.cmd`, edit file di `src/main/resources/static`, lalu refresh browser:

- Tekan `Ctrl+F5`, atau
- Buka Developer Tools browser dan aktifkan opsi disable cache.

Pastikan terminal `dev.cmd` masih berjalan tanpa error. Tanpa skrip ini, aset statis hanya tersalin saat Maven memproses resource (misalnya `spring-boot:run` atau `package` berikutnya).

### Perubahan Java tidak berjalan

Simpan file Java, tunggu DevTools memulai ulang aplikasi, lalu refresh browser. Jika restart tidak terjadi, hentikan dan jalankan ulang `.\scripts\dev.cmd`.

### Build gagal

Coba build bersih:

```powershell
.\mvnw.cmd clean package
```

### Request API ditolak

- `400`: pesan `error` menjelaskan input yang salah, misalnya jumlah data melebihi batas, nilai di luar rentang, atau edge duplikat.
- `501`: ID menu pada URL tidak dikenal.

---

## Dokumentasi Tambahan

- [Spesifikasi proyek](docs/spec.md)
- [Rencana pengembangan](docs/plan.md)
- Peta sistem: `http://localhost:8080/kelompok-system-map.html`
