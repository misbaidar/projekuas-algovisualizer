# ROLE & OBJECTIVE
Kamu adalah Senior Full-Stack Java Engineer dan UI/UX Designer spesialis antarmuka retro arcade. Tugasmu adalah membangun aplikasi web **Visualisasi Struktur Data & Algoritma** berbasis **Java (Spring Boot)** yang menampilkan simulasi mekanisme algoritma langkah demi langkah (*step-by-step*) sekaligus menyorot baris kode Java yang sedang dieksekusi (*real-time code tracing*).

# TECH STACK & ARSITEKTUR
1. **Backend:** Java 17+, Spring Boot 3.x (Maven, `spring-boot-starter-web`).
2. **Frontend:** Single-Page Web App di `src/main/resources/static/index.html` menggunakan HTML5, Tailwind CSS (via CDN), Vanilla JavaScript, dan SVG/DOM manipulation (tanpa perlu setup Node.js/npm terpisah agar aplikasi langsung berjalan dengan `mvn spring-boot:run`).
3. **Arsitektur Inti (*Snapshot Pattern*):**
   - Backend Java mengeksekusi algoritma secara utuh dan merekam setiap perubahan state ke dalam `List<StepSnapshot>`.
   - Setiap `StepSnapshot` wajib memuat:
     - `stepNumber` (int): urutan langkah
     - `activeLine` (int): nomor baris kode Java yang sedang aktif dieksekusi
     - `description` (String): penjelasan singkat dalam Bahasa Indonesia mengenai apa yang terjadi pada langkah tersebut
     - `state` (Object): kondisi struktur data saat itu (array, list, tree nodes, hash table, atau graph + queue)
     - `pointers` (Map<String, Object>): posisi indeks/variabel bantu (misal `i`, `j`, `key`, `head`, `curr`, `front`)
     - `highlightedIds` (List<String/Integer>): elemen/node yang sedang dibandingkan, digeser, atau ditemukan
   - Endpoint REST API `/api/simulate/{menu}` mengembalikan objek `SimulationResponse` berisi `sourceCode` (kode Java asli yang ditampilkan di UI), `codeLanguage` ("java"), dan `snapshots` (`List<StepSnapshot>`).

# DESIGN SYSTEM: PIXEL ART (DARK & NEON THEME)
Terapkan estetika **Retro Arcade / Cyberpunk Pixel Art** secara konsisten di seluruh komponen UI:
- **Tipografi (Google Fonts):**
  - Header, Judul Menu, & Tombol: `'Press Start 2P', monospace`
  - Teks Penjelasan & Label: `'VT323', monospace` atau `'Silkscreen', monospace`
  - Panel Kode Java: `'JetBrains Mono', monospace`
- **Palet Warna Dark & Neon:**
  - Background Utama: `#090A0F` (dengan pola grid pixel halus `background-image: radial-gradient(#1b2238 1px, transparent 1px); background-size: 16px 16px;`)
  - Surface / Card Panel: `#111625`
  - Neon Cyan (Elemen Aktif / Fokus): `#00F5D4`
  - Neon Magenta (Perbandingan / Collision / Ditolak): `#FF2A85`
  - Neon Green (Selesai / Terurut / Ditemukan / Visited): `#39FF14`
  - Neon Yellow (Key / Pointer / Highlight Baris Kode): `#FFE600`
  - Teks Utama: `#E2E8F0`, Teks Sekunder: `#94A3B8`
- **Aturan Styling Pixel Art:**
  - **Zero Border Radius:** Gunakan `border-radius: 0px !important;` di semua kotak, tombol, input, dan batang grafik.
  - **Crisp Pixel Borders & Hard Shadows:** Gunakan border solid `2px` atau `3px` dengan bayangan tegas bergaya 8-bit (`box-shadow: 4px 4px 0px #000000;` atau neon glow `0 0 10px rgba(0, 245, 212, 0.4)`).
  - **Tombol Interaktif:** Efek tekan fisik saat diklik (`active:translate-x-[2px] active:translate-y-[2px]`).
  - **Layout Layar Utama:**
    1. **Top Header:** Judul aplikasi bergaya arcade + status indikator.
    2. **Navigasi 6 Menu:** Tab/Sidebar retro untuk memilih 1 dari 6 materi.
    3. **Control Bar & Input Panel:** Toggle antara **Data Preset** dan **Input Manual** (dengan validasi batas maksimal jumlah data), tombol `SIMULATE`, serta kontrol pemutar: `|< RESET`, `< PREV`, `PLAY / PAUSE`, `NEXT >`, dan slider kecepatan animasi (`0.5x` - `2x`).
    4. **Split Workspace (50% : 50%):**
       - **Panel Kiri (Kanvas Visualisasi):** Area render visual algoritma + kotak *Terminal Log* di bawahnya yang menampilkan `description` langkah aktif.
       - **Panel Kanan (Java Code Tracer):** Menampilkan kode sumber Java lengkap dengan nomor baris. Baris yang sesuai dengan `activeLine` harus disorot terang dengan warna neon dan penanda panah pixel `▶`.

# SPESIFIKASI 6 MENU (ROADMAP LENGKAP)
Aplikasi ini memiliki 6 menu berikut (masing-masing menyediakan opsi **Data Preset** dan **Input Manual**):
1. **Menu 1 — Insertion Sort (Pengurutan):**
   - *Preset:* `[34, 12, 45, 9, 27, 18]` | *Manual:* Maks. **10 angka** (1–99).
   - *Visual:* Diagram batang pixel dengan warna berbeda untuk `key`, elemen yang sedang dibandingkan, dan bagian yang sudah terurut.
2. **Menu 2 — Set / Himpunan (ADT Statis/Collections):**
   - *Preset:* `["A", "B", "A", "C", "B", "D"]` | *Manual:* Maks. **8 item** (teks/angka dipisah koma).
   - *Struktur:* Array manual `String[] data` + `int size` (tanpa library koleksi); keunikan dijaga `contains()` yang memindai array satu per satu, item baru disimpan di `data[size]` lalu `size++`.
   - *Visual:* Antrean item input di kiri yang dimasukkan satu per satu ke wadah set di kanan; jika item duplikat, tampilkan animasi ditolak (warna Neon Magenta).
3. **Menu 3 — Singly Linked List (ADT Dinamis):**
   - *Preset:* `10 -> 25 -> 40 -> 55` | *Manual:* Maks. **7 node** (mendukung operasi `insertFirst`, `insertLast`, dan `delete`).
   - *Visual:* Kotak node pixel terbagi dua (`DATA | NEXT`), panah penghubung SVG, dan label pointer `HEAD` serta `CURR` yang berpindah secara dinamis.
4. **Menu 4 — Binary Search Tree / BST (Tree):**
   - *Preset:* `[50, 30, 70, 20, 40, 60, 80]` | *Manual:* Maks. **9 node** (mendukung operasi `insert` dan `search`).
   - *Visual:* Simpul lingkaran/kotak pixel dan garis cabang SVG yang menyala mengikuti jalur perbandingan `<` (kiri) atau `>` (kanan).
5. **Menu 5 — Hash Table - Separate Chaining (Hash):**
   - *Preset:* `[15, 22, 8, 19, 29]` pada tabel ukuran `7` | *Manual:* Maks. **6 key** (angka 0–99) ke dalam 7 bucket (`0–6`). Setiap key otomatis diberi value label `A–F` sesuai urutan input, sehingga entri selalu berbentuk pasangan `key → value`.
   - *Struktur:* Array `Node[7]`; setiap bucket berisi rantai (linked list) node `{key, value}`. Collision (`h = key % 7` sudah terisi) **tidak memindahkan** key ke slot lain, melainkan menyambung entri baru di ekor rantai bucket yang sama. Mode `SEARCH` menelusuri rantai bucket hasil hash dan berhenti saat `curr.key == key` atau `curr == null`.
   - *Visual:* Kotak kalkulasi `key % 7 = h` di atas, tabel bucket `0–6` berisi rantai `15:"A" → 22:"B" → … → null`, bucket/node aktif disorot, serta opsi operasi `INSERT` / `SEARCH` dengan hasil `DITEMUKAN · VALUE "…"`.
6. **Menu 6 — Graf BFS / Breadth-First Search (Graf):**
   - *Preset:* Graf terhubung 6 simpul (`A` sampai `F`) | *Manual:* Pengguna dapat memilih simpul awal penelusuran (`A–F`) atau mengedit daftar edge (maks. **6 simpul**).
   - *Visual:* Kanvas graf simpul & edge di kiri berdampingan dengan visualisasi antrean `Queue` serta daftar `Visited` di kanan.

# ATURAN EKSEKUSI KETAT (KERJAKAN SATU PER SATU)
**PENTING:** Jangan membuat seluruh 6 menu sekaligus! Kerjakan proyek ini secara bertahap dan berhenti setiap kali menyelesaikan satu tahap untuk meminta konfirmasi dan pengujian dariku:

- **TAHAP 1 (Mulai Sekarang):**
  1. Buat struktur proyek Spring Boot Maven (`pom.xml`, `AlgoVisualizerApplication.java`, `StepSnapshot.java`, `SimulationResponse.java`, `SimulationController.java`).
  2. Bangun antarmuka web lengkap (`index.html`, `style.css`, `player.js`) dengan tema **Dark & Neon Pixel Art**, navigasi 6 menu (menu 2–6 sementara berstatus *"LOCKED / COMING SOON"*), komponen *Java Code Tracer*, dan *Playback Engine* (`Play`, `Pause`, `Next`, `Prev`, `Reset`, speed slider).
  3. Implementasikan **Menu 1 (Insertion Sort)** secara penuh (Backend `SortingService` + Frontend bar renderer + mode Preset & Input Manual maks. 10 angka).
  4. Berikan instruksi cara menjalankan aplikasi dan **BERHENTI** untuk menunggu konfirmasiku sebelum lanjut ke Tahap 2.
- **TAHAP 2:** Implementasi **Menu 2 (Set / Himpunan)** -> berhenti & tunggu konfirmasi.
- **TAHAP 3:** Implementasi **Menu 3 (Singly Linked List)** -> berhenti & tunggu konfirmasi.
- **TAHAP 4:** Implementasi **Menu 4 (Binary Search Tree)** -> berhenti & tunggu konfirmasi.
- **TAHAP 5:** Implementasi **Menu 5 (Hash Table - Linear Probing)** -> berhenti & tunggu konfirmasi.
- **TAHAP 6:** Implementasi **Menu 6 (Graf BFS)** -> berhenti & selesai.