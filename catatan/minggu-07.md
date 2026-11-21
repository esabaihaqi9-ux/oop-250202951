# Catatan Minggu 07: Koleksi

## 1. Yang Saya Kerjakan

Pada minggu ketujuh, saya melengkapi kelas `JadwalPeminjaman` dengan empat metode yang menggunakan koleksi Java, yaitu:

1. `bentrok(Peminjaman baru)`: digunakan untuk memeriksa apakah peminjaman baru memiliki waktu yang bertabrakan dengan peminjaman lain pada aset yang sama.
2. `semuaUrutMulai()`: digunakan untuk menampilkan seluruh peminjaman berdasarkan waktu mulai dari yang paling awal menggunakan `Comparator`.
3. `perAset()`: digunakan untuk mengelompokkan data peminjaman berdasarkan kode aset menggunakan `Map<String, List<Peminjaman>>`.
4. `hapus(String id)`: digunakan untuk menghapus data peminjaman berdasarkan ID dan mengembalikan nilai `true` jika data berhasil dihapus.

Selain itu, saya juga membuat pengujian sendiri pada file `mahasiswa/BatasBentrokTest.java` yang berisi 10 tes. Pengujian tersebut digunakan untuk memastikan aturan batas waktu bentrok dan status peminjaman berjalan sesuai dengan ketentuan. Saya juga menambahkan beberapa asumsi baru, yaitu A-01, A-04, dan A-07 pada file `docs/asumsi.md`.

## 2. Keputusan Desain

Dalam mengerjakan minggu ketujuh, saya membuat beberapa keputusan desain sebagai berikut:

- **Batas waktu (A-01).** Saya menggunakan konsep rentang waktu setengah terbuka `[mulai, selesai)`. Artinya, peminjaman pukul 09.00–11.00 dan 11.00–13.00 pada aset yang sama tidak dianggap bentrok karena waktu selesai peminjaman pertama sama dengan waktu mulai peminjaman berikutnya.
- **Status peminjaman (A-07).** Peminjaman dengan status DITOLAK atau DIBATALKAN tidak dihitung sebagai jadwal yang terpakai. Sementara itu, status lainnya tetap diperhitungkan dalam pemeriksaan bentrok.
- **Struktur data (A-04).** Saya menggunakan satu `List<Peminjaman>` sebagai tempat penyimpanan utama. Data untuk metode `perAset()` dibuat dari list tersebut setiap kali dipanggil agar tidak perlu menyimpan dua struktur data yang harus selalu disinkronkan.
- **Urutan data.** Saya menggunakan `Comparator` untuk mengurutkan peminjaman berdasarkan waktu mulai, waktu selesai, kemudian ID. Dengan begitu, hasil pengurutan menjadi lebih konsisten.
- **Identitas aset.** Pemeriksaan aset yang sama dilakukan menggunakan `getKode()`, bukan membandingkan objek aset secara langsung, karena kode aset digunakan sebagai identitas aset.
- **Keamanan data.** Metode `semuaUrutMulai()` dan `perAset()` mengembalikan salinan data agar isi jadwal tidak dapat diubah secara langsung oleh pemanggil.

## 3. Pilihan Koleksi: List, Map, atau Set

Pada minggu ini saya mempelajari dan menggunakan beberapa jenis koleksi Java.

- **List:** Saya memilih `List` untuk menyimpan data peminjaman karena data perlu dipertahankan dalam urutan tertentu dan dapat ditelusuri untuk melakukan pemeriksaan bentrok maupun penghapusan.
- **Map:** Saya menggunakan `Map` pada metode `perAset()` karena data perlu dikelompokkan berdasarkan kode aset. Saya memilih `LinkedHashMap` agar urutan data tetap mengikuti urutan jadwal.
- **Set:** Saya tidak menggunakan `Set` karena kebutuhan program tidak mengharuskan penghapusan data duplikat. Selain itu, kelas `Peminjaman` belum mendefinisikan `equals()` dan `hashCode()` sehingga penggunaan `Set` belum memberikan manfaat yang diperlukan.

## 4. Kendala

Selama mengerjakan Minggu 07, saya mengalami beberapa kendala ketika menjalankan pengujian program. Kendala pertama muncul saat menjalankan script `uji.ps1` melalui PowerShell. Muncul pesan error bahwa eksekusi script dinonaktifkan oleh sistem karena pengaturan Execution Policy Windows.

Untuk mengatasinya, saya menggunakan perintah `powershell -ExecutionPolicy Bypass -File .\scripts\uji.ps1 -Minggu 7` agar script dapat dijalankan tanpa harus mengubah pengaturan Execution Policy secara permanen.

Setelah itu, muncul kendala kedua, yaitu perintah `mvn` tidak dikenali oleh PowerShell karena lokasi instalasi Maven belum terbaca pada PATH di terminal yang digunakan. Saya mengatasinya dengan menambahkan lokasi folder Maven ke PATH sementara menggunakan perintah:

`$env:Path += ";$env:USERPROFILE\.maven\maven-3.10.0\bin"`

Setelah kedua kendala tersebut berhasil diatasi, saya menjalankan kembali pengujian Minggu 07.

Selain kendala saat pengujian, saya juga perlu memahami aturan pemeriksaan waktu bentrok agar peminjaman yang waktunya berurutan tidak dianggap bertabrakan. Saya mengatasinya dengan menggunakan konsep rentang waktu setengah terbuka `[mulai, selesai)`. Saya juga mempelajari penggunaan `Comparator` untuk mengurutkan data berdasarkan beberapa kondisi, serta penggunaan `Map` untuk mengelompokkan data peminjaman berdasarkan kode aset.

## 5. Hasil Pengujian

Setelah menyelesaikan implementasi Minggu 07, saya menjalankan pengujian menggunakan script resmi dari repository dengan perintah:

`powershell -ExecutionPolicy Bypass -File .\scripts\uji.ps1 -Minggu 7`

Hasil pengujian menunjukkan bahwa seluruh tes dari Minggu 01 sampai Minggu 07 berhasil dijalankan.

Rincian hasil pengujian:

- Minggu 01: 5 tes berhasil.
- Minggu 02: 6 tes berhasil.
- Minggu 03: 8 tes berhasil.
- Minggu 04: 8 tes berhasil.
- Minggu 05: 5 tes berhasil.
- Minggu 06: 3 tes berhasil.
- Minggu 07: 8 tes berhasil.

Total terdapat 43 tes yang dijalankan dengan hasil 43 berhasil, 0 gagal, 0 error, dan 0 dilewati.

Pada pengujian tersebut, Maven menampilkan status `BUILD SUCCESS`. Dengan demikian, implementasi program sampai Minggu 07 berhasil melewati seluruh pengujian resmi yang dijalankan.

**Status pengujian lokal: Berhasil (BUILD SUCCESS).**

Catatan: Saya juga menjalankan pengujian tambahan `BatasBentrokTest` secara langsung menggunakan JUnit dan mendapatkan hasil 10 tes berhasil. Pengujian tambahan tersebut terpisah dari 43 tes resmi yang dijalankan melalui script.

## 6. Penggunaan AI

- **Alat yang digunakan:** Claude (Anthropic).
- **Bagian yang dibantu AI:** Saya menggunakan AI untuk membantu implementasi metode `bentrok`, `semuaUrutMulai`, `perAset`, dan `hapus` pada kelas `JadwalPeminjaman`. AI juga membantu memberikan draf pengujian pada `BatasBentrokTest`, entri asumsi A-01, A-04, dan A-07 pada `docs/asumsi.md`, serta penyusunan catatan mingguan.
- **Prompt utama:** "Bantu saya mengerjakan dan mengarahkan cara mengerjakan minggu 7 dan arahkan saya satu persatu", disertai tautan repository GitHub.
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Saya tetap menggunakan konsep rentang waktu setengah terbuka `[mulai, selesai)` karena menurut saya cara tersebut lebih tepat untuk jadwal peminjaman. Dengan aturan ini, dua peminjaman yang waktunya berurutan tidak dianggap bentrok. Saya juga mempertahankan penggunaan satu `List<Peminjaman>` sebagai penyimpanan utama agar pengelolaan data lebih sederhana.
- **Satu hal yang saya pahami lebih baik sekarang:** Saya menjadi lebih memahami perbedaan penggunaan `List`, `Map`, dan `Set` dalam Java. Saya juga memahami bahwa `Comparator` dapat digunakan untuk mengurutkan objek berdasarkan beberapa atribut sekaligus.

## 7. Kesimpulan

Pada minggu ketujuh, saya mempelajari penggunaan Collection pada Java, terutama `List`, `Map`, dan `Set`. Saya memahami bahwa setiap jenis koleksi memiliki fungsi dan kegunaan yang berbeda sesuai kebutuhan program. Selain itu, saya juga belajar menggunakan `Comparator` untuk mengurutkan data berdasarkan beberapa atribut dan menerapkannya pada sistem peminjaman aset agar pengelolaan jadwal menjadi lebih teratur.