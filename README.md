# AlgoVisualizer

**Visualisasi Struktur Data dan Algoritma berbasis Java dengan tampilan retro arcade**

AlgoVisualizer membantu pengguna memahami cara kerja algoritma dan struktur data melalui animasi langkah demi langkah. Setiap proses dijalankan oleh backend Java, kemudian tampilannya diputar sebagai snapshot melalui antarmuka web.

---

## Daftar Isi

- [Fitur](#fitur)
- [Teknologi](#teknologi)
- [Persyaratan](#persyaratan)
- [Menjalankan Aplikasi](#menjalankan-aplikasi)
- [Cara Menggunakan](#cara-menggunakan)
- [Menu Algoritma](#menu-algoritma)
- [Endpoint API](#endpoint-api)
- [Struktur Proyek](#struktur-proyek)
- [Perintah Maven](#perintah-maven)
- [Konfigurasi](#konfigurasi)
- [Pemecahan Masalah](#pemecahan-masalah)
- [Dokumentasi Tambahan](#dokumentasi-tambahan)

---

## Fitur

- Enam materi struktur data dan algoritma
- Data preset dan input manual
- Visualisasi step-by-step
- Tombol reset, sebelumnya, putar/jeda, dan berikutnya
- Pengaturan kecepatan dari `0.5x` sampai `2x`
- Highlight baris Java yang sedang dieksekusi
- Terminal log berbahasa Indonesia
- Tampilan dark neon bertema retro arcade
- Tidak memerlukan Node.js atau proses build frontend terpisah

---

## Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa backend | Java 17 |
| Framework | Spring Boot 3.3.5 |
| Build tool | Apache Maven |
| Server | Embedded Tomcat |
| Frontend | HTML5, CSS, Vanilla JavaScript |
| API | REST JSON |
| Pengembangan | Spring Boot DevTools dan LiveReload |

---

## Persyaratan

Pastikan perangkat telah memiliki:

- JDK 17 atau yang lebih baru
- Git
- Terminal PowerShell, Command Prompt, atau terminal IDE

Tidak diperlukan Node.js atau npm karena frontend disajikan langsung oleh Spring Boot.

Periksa instalasi Java:

```powershell
java -version
```

---

## Menjalankan Aplikasi

### Windows

Untuk menjalankan aplikasi biasa:

```powershell
.\mvnw.cmd spring-boot:run
```

Untuk mulai pengembangan, jalankan skrip berikut:

```powershell
.\scripts\dev.cmd
```

Skrip [dev.cmd](scripts/dev.cmd) memulai Spring Boot sekaligus memantau folder frontend:

- HTML, CSS, dan JavaScript disalin otomatis ke `target/classes/static`.
- Perubahan frontend dapat dilihat dengan **refresh browser**.
- Spring Boot DevTools memproses perubahan Java yang terdeteksi.
- LiveReload aktif pada port `35729`.

Setelah server menyala, buka:

```text
http://localhost:8080
```

Untuk menghentikan server dan watcher, tekan `Ctrl+C`.

### Linux atau macOS

```bash
./mvnw spring-boot:run
```

Setelah server menyala, buka browser:

```text
http://localhost:8080
```

Untuk menghentikan server, tekan `Ctrl+C`.

### Jika Port 8080 Sudah Digunakan

#### Windows

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=18080"
```

#### Linux atau macOS

```bash
./mvnw spring-boot:run "-Dspring-boot.run.arguments=--server.port=18080"
```

Kemudian buka:

```text
http://localhost:18080
```

---

## Cara Menggunakan

1. Jalankan aplikasi.
2. Buka `http://localhost:8080`.
3. Pilih salah satu dari enam menu.
4. Pilih mode **PRESET** atau **MANUAL**.
5. Untuk mode manual, masukkan data sesuai batas dan format yang ditampilkan.
6. Pilih operasi atau simpul awal bila menu menyediakan opsi tersebut.
7. Tekan **SIMULATE**.
8. Gunakan kontrol pemutar:

| Tombol | Fungsi |
|---|---|
| `RESET` | Kembali ke langkah pertama |
| `PREV` | Mundur satu langkah |
| `PLAY / PAUSE` | Memutar atau menjeda animasi |
| `NEXT` | Maju satu langkah |
| Speed | Mengubah kecepatan `0.5x` sampai `2x` |

Panel kiri menampilkan visualisasi dan deskripsi langkah. Panel kanan menampilkan kode Java beserta baris yang sedang aktif.

---

## Menu Algoritma

| No | Menu | Preset | Batas Input Manual | Opsi |
|---:|---|---|---|---|
| 1 | Insertion Sort | `34, 12, 45, 9, 27, 18` | Maks. 10 angka, `1–99` | — |
| 2 | Set / Himpunan | `A, B, A, C, B, D` | Maks. 8 item | — |
| 3 | Singly Linked List | `10, 25, 40, 55` | Maks. 7 angka, `1–99` | `APPEND`, `PREPEND`, `DELETE` |
| 4 | Binary Search Tree | `50, 30, 70, 20, 40, 60, 80` | Maks. 9 angka, `1–99` | `INSERT`, `SEARCH` |
| 5 | Hash Table | `15, 22, 8, 19, 29` | Maks. 6 key, `0–99` | `INSERT`, `SEARCH` |
| 6 | Graf BFS | `A-B, A-C, B-D, C-E, D-F, E-F` | Maks. 6 edge, simpul `A–F` | Simpul awal |

Catatan:

- Mode **SEARCH** pada BST dan Hash Table menggunakan angka terakhir dari input sebagai target.
- Hash Table memiliki tujuh bucket dan menggunakan rumus `hash = key % 7`.
- Collision ditangani melalui separate chaining.
- Graf bersifat tak berarah dan BFS menggunakan queue serta visited set.

---

## Endpoint API

### Melihat Daftar Menu

```http
GET /api/menus
```

### Menjalankan Simulasi

```http
POST /api/simulate/{menu}
Content-Type: application/json
```

Contoh request:

```json
{
  "mode": "MANUAL",
  "data": [34, 12, 45, 9, 27, 18],
  "options": {}
}
```

Contoh pemanggilan dengan PowerShell:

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

ID menu:

- `insertion-sort`
- `set`
- `linked-list`
- `bst`
- `hash-table`
- `graph-bfs`

Respons berhasil berisi kode sumber Java, daftar snapshot, dan metadata simulasi.

---

## Struktur Proyek

```text
src/main/java/com/algovisualizer/
├── AlgoVisualizerApplication.java
├── controller/
│   └── SimulationController.java
├── dto/
│   └── SimulateRequest.java
├── model/
│   ├── SimulationResponse.java
│   └── StepSnapshot.java
├── service/
│   ├── SortingService.java
│   ├── SetService.java
│   ├── LinkedListService.java
│   ├── BstService.java
│   ├── HashTableService.java
│   ├── GraphBfsService.java
│   └── SnapshotRecorder.java
└── source/
    └── CodeLibrary.java

src/main/resources/
├── application.properties
└── static/
    ├── index.html
    ├── css/style.css
    └── js/
        ├── api.js
        ├── app.js
        ├── player.js
        ├── tracer.js
        └── renderers/

scripts/
├── dev.cmd
└── dev.ps1
```

Alur utama aplikasi:

```text
Browser
  -> request REST
  -> SimulationController
  -> service algoritma
  -> SnapshotRecorder
  -> SimulationResponse
  -> playback engine dan renderer frontend
```

---

## Perintah Maven

Menjalankan aplikasi biasa:

```powershell
.\mvnw.cmd spring-boot:run
```

Menjalankan aplikasi dengan sinkronisasi file frontend:

```powershell
.\scripts\dev.cmd
```

Membuat package:

```powershell
.\mvnw.cmd package
```

Menjalankan package:

```powershell
java -jar target\algovisualizer-1.0.0.jar
```

Menjalankan test:

```powershell
.\mvnw.cmd test
```

Membersihkan dan membuat ulang build:

```powershell
.\mvnw.cmd clean package
```

---

## Konfigurasi

Konfigurasi utama terletak pada:

[src/main/resources/application.properties](src/main/resources/application.properties)

Pengaturan default:

```properties
spring.application.name=algovisualizer
server.port=8080
server.error.whitelabel.enabled=true
spring.devtools.restart.enabled=true
spring.devtools.livereload.enabled=true
```

---

## Pemecahan Masalah

### `java` atau JDK tidak ditemukan

Pastikan JDK 17 atau lebih baru sudah terpasang dan konfigurasi `JAVA_HOME` sudah benar.

```powershell
java -version
```

### Port 8080 sedang digunakan

Jalankan aplikasi pada port lain seperti `18080`, atau hentikan aplikasi yang saat ini menggunakan port 8080.

### Halaman tidak muncul

Pastikan server sudah selesai dijalankan, kemudian akses:

```text
http://localhost:8080
```

### Perubahan frontend tidak muncul

Saat menggunakan `.\scripts\dev.cmd`, edit file dalam `src/main/resources/static`, lalu refresh browser:

- Tekan `Ctrl+F5`
- Atau buka Developer Tools browser dan aktifkan opsi disable cache

Pastikan terminal `dev.cmd` masih berjalan dan tidak menampilkan error.

### Perubahan Java tidak berjalan

Pertama simpan file Java, tunggu DevTools memulai ulang aplikasi, lalu refresh browser. Jika restart tidak terjadi, hentikan dan jalankan ulang `.\scripts\dev.cmd`.

### Build gagal

Coba build bersih:

```powershell
.\mvnw.cmd clean package
```

Jangan mengedit file hasil generate di folder `target/`. Folder tersebut akan ditimpa oleh Maven.

---

## Dokumentasi Tambahan

- [Spesifikasi proyek](docs/spec.md)
- [Rencana pengembangan](docs/plan.md)
