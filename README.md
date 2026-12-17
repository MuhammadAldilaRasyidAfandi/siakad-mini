# SIAKAD Mini

Aplikasi desktop sederhana (Java Swing) untuk mengelola data mahasiswa dan antrian layanan akademik. Project ini dibuat sebagai **project akhir mata kuliah Struktur Data**. Tujuannya memperlihatkan bagaimana **lima struktur data** bekerja bersama dalam satu aplikasi nyata: **array terurut, queue melingkar, stack, binary search tree, dan hash table**.

Kelima struktur data diimplementasikan langsung di paket `siakad.struktur`, tanpa memakai koleksi bawaan Java seperti `ArrayList`, `HashMap`, atau `Queue`.

## Tampilan

<p align="center"><img src="docs/gambar/01-data.png" alt="Halaman Data Mahasiswa" width="780"></p>
<p align="center"><em>Data Mahasiswa: pencarian rentang NIM dikerjakan oleh binary search tree.</em></p>

<p align="center"><img src="docs/gambar/02-antrian.png" alt="Halaman Antrian Layanan" width="780"></p>
<p align="center"><em>Antrian Layanan: dua loket berupa queue melingkar berkapasitas 5.</em></p>

<p align="center"><img src="docs/gambar/03-undo.png" alt="Halaman Riwayat dan Undo" width="780"></p>
<p align="center"><em>Riwayat dan Undo: isi stack, perubahan terbaru di puncak.</em></p>

<p align="center"><img src="docs/gambar/04-pohon.png" alt="Halaman Pohon Pencarian" width="780"></p>
<p align="center"><em>Pohon Pencarian: jalur pencarian NIM menyala kuning.</em></p>

<p align="center"><img src="docs/gambar/05-hash.png" alt="Halaman Tabel Hash" width="780"></p>
<p align="center"><em>Tabel Hash: slot yang dipakai operasi terakhir aplikasi (di sini terjadi tabrakan).</em></p>

## Fitur

- **Data Mahasiswa**: lihat, tambah, ubah IPK, hapus, dan cari mahasiswa berdasarkan NIM, nama, atau rentang NIM.
- **Antrian Layanan**: dua loket (Administrasi dan Dosen Wali), masing-masing menampung 5 orang. Panggil yang terdepan.
- **Riwayat dan Undo**: batalkan perubahan data terakhir.
- **Pohon Pencarian**: peragaan binary search tree (cari NIM, traversal, tambah, dan hapus node).
- **Tabel Hash**: peragaan hash table dengan dua teknik penanganan tabrakan, serta penanda slot yang dipakai operasi terakhir aplikasi.

## Lima struktur data dan perannya

| Struktur data | Kelas | Dipakai untuk | Kompleksitas |
|---|---|---|---|
| Array terurut | `DataArray` | Penyimpanan utama data (urut NIM, kapasitas 100). Binary search untuk pencarian NIM, linear search untuk pencarian nama. | Binary search O(log n); sisip dan hapus O(n) |
| Queue melingkar | `QueueCircular` | Dua loket antrian layanan (kapasitas 5 per loket). | insert dan remove O(1) |
| Stack (linked list) | `StackLinked` | Riwayat perubahan data untuk fitur Undo. | push dan pop O(1) |
| Binary Search Tree | `BinaryTree` | Pencarian rentang NIM, serta peragaan pencarian, traversal, dan hapus node. | find, insert, delete O(h); rentang O(h + k) |
| Hash Table (open addressing) | `HashOpenAddressing` | Menemukan data dari NIM saat tambah, ubah IPK, hapus, dan antrian. | Rata-rata O(1) |

Keterangan: n = jumlah data, h = tinggi pohon, k = jumlah hasil.

## Cara kerja

### Satu data, tiga struktur

Setiap mahasiswa disimpan di tiga struktur sekaligus: array terurut, binary search tree, dan hash table. Ketiganya hanya menyimpan **referensi** ke objek `Mahasiswa` yang sama, sehingga mengubah IPK pada satu objek langsung terlihat di ketiganya. Kelas `Siakad` menjaga agar ketiganya selalu sinkron: semua penambahan dan penghapusan data lewat method `sisipkan` dan `lepas`, jadi tampilan tidak pernah mengubah struktur data secara langsung.

### Array terurut (`DataArray`)

- Data selalu terurut menurut NIM.
- `binarySearch` membandingkan dengan elemen tengah lalu membuang separuh data di setiap langkah, sehingga O(log n). Untuk 100 data, paling banyak 7 langkah.
- `insert` mencari posisi lalu menggeser elemen yang lebih besar ke kanan, sedangkan `delete` menggeser elemen ke kiri.

### Queue melingkar (`QueueCircular`)

- Array berukuran 5 dengan penunjuk `front`, `rear`, dan jumlah item `nItems`.
- Setelah slot terakhir, `rear` kembali ke 0 (wrap-around) untuk memakai slot yang sudah kosong. Begitu juga `front`. Dengan cara ini isi array tidak perlu digeser, sehingga `insert` dan `remove` tetap O(1).
- Dua loket adalah dua objek `QueueCircular`.

### Stack dan Undo (`StackLinked`)

- Stack dibangun dari linked list. Setiap tambah, ubah IPK, atau hapus data dicatat sebagai objek `Aksi` lalu di-push.
- `Siakad.undo()` melihat aksi teratas dengan `peek`, melakukan kebalikannya (tambah dibatalkan dengan menghapus, hapus dengan menyisipkan lagi, ubah IPK dengan mengembalikan IPK lama), lalu `pop`.
- Undo hanya mencakup perubahan data, bukan antrian.

### Binary Search Tree (`BinaryTree`)

- Kunci pohon adalah NIM: NIM lebih kecil di cabang kiri, lebih besar di cabang kanan.
- `find` dan `insert` berupa satu perulangan, O(h).
- `delete` menangani tiga kasus: node tanpa anak, node dengan satu anak, dan node dengan dua anak (digantikan penerusnya, yaitu node terkecil di cabang kanan, lewat `getSuccessor`).
- `traverse` mendukung preorder, inorder (hasilnya terurut), dan postorder.
- `cariRentang(dari, sampai)` mencari semua NIM dalam rentang. Cabang yang pasti di luar rentang dilewati sehingga hanya sebagian node yang diperiksa.
- Jika data dimasukkan berurutan, pohon menjadi timpang dan pencarian menjadi O(n). Halaman Pohon Pencarian memberi peringatan untuk kondisi ini.

### Hash Table (`HashOpenAddressing`)

- Fungsi hash: `NIM mod ukuran tabel`. Ukuran tabel selalu bilangan prima.
- Tabrakan ditangani dengan open addressing, dengan dua teknik yang bisa dipilih di halaman Tabel Hash:
  - **Quadratic probing**: slot ke-i = `(h + i * i) mod ukuran`.
  - **Double hashing**: slot ke-i = `(h + i * h2) mod ukuran`, dengan `h2 = c - (NIM mod c)` dan `c` bilangan prima yang lebih kecil dari ukuran tabel.
- Modul praktikum meminta quadratic probing untuk NIM genap dan double hashing untuk NIM ganjil, sehingga keduanya disediakan.
- Penghapusan memakai penanda "bekas hapus" (tombstone) agar pencarian data lain tidak terputus.
- `Siakad` menjaga tabel terisi kurang dari separuh. Jika melebihi, tabel dibangun ulang dengan ukuran prima yang lebih besar.
- `Siakad` memakai tabel ini untuk menemukan data dari NIM pada tambah (cek NIM kembar), ubah IPK, hapus, dan antrian. Halaman Tabel Hash menampilkan slot yang dipakai operasi terakhir.

### Aturan aplikasi

- NIM harus unik, IPK harus antara 0 dan 4, dan kapasitas data maksimal 100 mahasiswa.
- Satu mahasiswa hanya boleh menunggu di satu loket.
- Mahasiswa yang sedang antri tidak bisa dihapus dari data.

## Antarmuka

- Bahasa sehari-hari, dengan satu kotak pesan berwarna di setiap halaman: Petunjuk, Berhasil, atau Belum berhasil.
- Kesalahan isian dijelaskan di dalam dialog, tepat pada bagian yang salah.
- Tombol Ubah IPK dan Hapus aktif setelah satu baris dipilih, dan Hapus meminta konfirmasi.
- Kontras warna teks minimal 4,5 : 1, setiap tombol punya tooltip, dan jendela bisa diperkecil sampai 960 x 620 tanpa ada tombol yang terpotong.

| Pintasan | Fungsi |
|---|---|
| Ctrl+1 sampai Ctrl+5 | Pindah ke halaman 1 sampai 5 |
| Ctrl+Z | Batalkan perubahan data terakhir |
| F1 | Buka bantuan |
| Alt + huruf bergaris bawah | Menekan tombol tersebut |

Di macOS, Ctrl diganti Command.

## Menjalankan

**Persyaratan:** JDK 8 atau lebih baru. Sudah dicoba di Java 8, 17, dan 21. (Perintah `mkdir out` diperlukan karena `javac` di Java 8 tidak membuat folder tujuan sendiri.)

**Windows (Command Prompt), dari folder project:**

```bat
mkdir out
dir /s /b src\*.java > sumber.txt
javac -encoding UTF-8 -d out @sumber.txt
java -cp out siakad.Main
```

**Linux atau macOS:**

```bash
mkdir -p out
find src -name "*.java" > sumber.txt
javac -encoding UTF-8 -d out @sumber.txt
java -cp out siakad.Main
```

**Membuat file JAR (opsional):**

```bash
jar cfe SIAKAD-Mini.jar siakad.Main -C out .
java -jar SIAKAD-Mini.jar
```

**Lewat IDE (NetBeans, IntelliJ, VS Code):** buat project dari sumber yang sudah ada, tandai folder `src` sebagai source root, lalu jalankan kelas `siakad.Main`.

## Struktur proyek

```
SIAKAD-Mini/
├── README.md
├── .gitignore
├── docs/gambar/              tangkapan layar untuk README
└── src/siakad/
    ├── Main.java             titik masuk aplikasi
    ├── Siakad.java           aturan aplikasi dan sinkronisasi tiga struktur
    ├── model/                Mahasiswa, Aksi (catatan untuk Undo)
    ├── struktur/             DataArray, QueueCircular, StackLinked,
    │                         BinaryTree, HashOpenAddressing
    └── gui/                  halaman, dialog, dan komponen gambar (Swing)
```

## Skenario uji manual

1. Isi Loket 1 sampai 5 orang, lalu coba masukkan orang ke-6: ditolak dengan pesan yang jelas.
2. Tambah mahasiswa dengan NIM yang sudah ada: ditolak, pesan menyebut nama pemilik NIM.
3. Hapus mahasiswa yang sedang antri: ditolak sampai antriannya dilayani.
4. Lakukan tiga perubahan data lalu klik Batalkan tiga kali: data kembali seperti semula.
5. Isi NIM dengan huruf atau IPK 5 di dialog Tambah Mahasiswa: kesalahan muncul di dalam dialog.

## Batasan dan pengembangan lanjut

- Data hanya tersimpan di memori. Saat aplikasi ditutup, data kembali ke 15 data contoh.
- Kapasitas array tetap 100 mahasiswa, dan Undo tidak mencakup antrian.
- Pengembangan yang mungkin: penyimpanan ke file atau database, kapasitas dinamis, antrian prioritas dengan heap, dan pohon seimbang seperti AVL.

## Pembuat

- Muhammad Aldila Rasyid Afandi (250605110037)
- Rasya Alfi Meylandri (250605110036)
- Bara Laxmana Putra Wijanarko (250605110031)

Project akhir mata kuliah Struktur Data, Teknik Informatika, Universitas Islam Negeri Maulana Malik Ibrahim Malang, 2026.
