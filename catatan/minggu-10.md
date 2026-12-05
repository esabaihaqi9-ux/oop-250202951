# Catatan Minggu 10: Design Pattern dan Testing

## Yang Saya Kerjakan

Pada minggu kesepuluh, saya mengerjakan materi Design Pattern dan Testing pada program Aset Pinjam. Saya melengkapi dua kelas, yaitu `AsetFactory` yang menerapkan pola Factory dan `LayananDenda` yang menerapkan pola Strategy. Tujuannya agar proses pembuatan objek aset dan perhitungan denda menjadi lebih terstruktur serta mudah dikembangkan.

Pada kelas `AsetFactory`, saya mengerjakan metode `buat` yang digunakan untuk membuat objek `Ruang`, `Laptop`, atau `AlatLab` berdasarkan `JenisAset`. Dengan adanya factory, proses pembuatan objek dapat dilakukan melalui satu tempat tanpa harus memanggil konstruktor masing-masing kelas secara langsung.

Pada kelas `LayananDenda`, saya membuat konstruktor yang menerima `AturanDenda` dan metode `hitung` yang meneruskan proses perhitungan ke aturan tersebut. Dengan begitu, aturan `DendaFlat` dan `DendaProgresif` dapat digunakan secara bergantian tanpa harus mengubah isi kelas `LayananDenda`.

Untuk memastikan program berjalan dengan baik, saya juga membuat kelas pengujian `Minggu10PolaTest` yang berisi 13 tes buatan sendiri. Jumlah tersebut sudah memenuhi syarat minimal 8 tes. Selain itu, saya menambahkan asumsi A-09 pada file `docs/asumsi.md`.

## Keputusan Desain

Beberapa keputusan desain yang saya terapkan selama pengerjaan minggu kesepuluh adalah sebagai berikut.

1. Pada `AsetFactory.buat`, saya menggunakan `switch` berdasarkan `JenisAset`. Setiap jenis aset memiliki urutan atribut yang berbeda, yaitu:
   - `Ruang` menerima atribut `[kapasitas]`.
   - `Laptop` menerima atribut `[spesifikasi, nomorInventaris]`.
   - `AlatLab` menerima atribut `[laboratorium, tingkatRisiko]`.

2. Jumlah atribut diperiksa terlebih dahulu sebelum nilainya diproses dan diberikan ke konstruktor. Hal ini dilakukan agar kesalahan jumlah masukan dapat langsung ditolak menggunakan `IllegalArgumentException` dengan pesan yang jelas.

3. Validasi kode, nama, dan kapasitas positif tidak diulang di factory karena sudah dilakukan oleh konstruktor masing-masing kelas aset. Dengan demikian, aturan validasi tidak dibuat dua kali.

4. Masukan dari factory diproses sesuai asumsi A-09. Kapasitas tidak di-trim dan tingkat risiko harus sama persis dengan nama enum `TingkatRisiko`, misalnya `TINGGI`, bukan `tinggi`.

5. Pada `LayananDenda`, aturan denda disimpan dalam field `final` dan tidak boleh bernilai `null`. Tujuannya agar strategi perhitungan denda selalu tersedia sejak objek dibuat.

6. Pada pengujian batas bentrok, saya menggunakan rentang waktu `[mulai, selesai)` sesuai asumsi A-01. Dengan aturan ini, peminjaman pukul 09.00–11.00 dan 11.00–13.00 pada aset yang sama tidak dianggap bentrok karena waktunya hanya bersinggungan pada batas akhir dan awal.

## Kendala

Selama pengerjaan minggu kesepuluh, saya mengalami beberapa kendala ketika menjalankan pengujian program.

Pertama, perintah `mvn` tidak dikenali di terminal VS Code karena lokasi Maven belum masuk ke PATH terminal. Untuk mengatasinya, saya menambahkan lokasi Maven ke PATH pada sesi PowerShell menggunakan perintah:

`$env:Path += ";$env:USERPROFILE\.maven\maven-3.10.0\bin"`

Setelah itu, saya mencoba kembali perintah `mvn -version` dan Maven berhasil dikenali dengan versi 3.10.0.

Kedua, file `Minggu10PolaTest.java` sempat tersimpan di folder `asetpinjam/`, padahal deklarasi package yang digunakan adalah `id.ac.upb.asetpinjam.mahasiswa`. Akibatnya, muncul garis merah pada bagian package dan terdapat 13 masalah pada tab Problems. Saya mengatasinya dengan memindahkan file ke folder `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` agar lokasi file sesuai dengan deklarasi package.

Ketiga, ketika menjalankan skrip `uji.ps1`, PowerShell menolak menjalankan file karena pengaturan Execution Policy. Saya mengatasinya dengan menggunakan perintah:

`powershell -ExecutionPolicy Bypass -File .\scripts\uji.ps1 -Minggu 10`

Dengan cara tersebut, skrip pengujian dapat dijalankan tanpa harus mengubah pengaturan keamanan PowerShell secara permanen.

Selain itu, skrip pengujian otomatis hanya menjalankan tes yang sudah memiliki tag minggu. Karena tes buatan sendiri di folder `mahasiswa/` tidak masuk dalam kelompok tersebut, saya menjalankannya secara terpisah menggunakan perintah:

`mvn -B -ntp -f core/pom.xml test "-Dtest=Minggu10PolaTest"`

Setelah semua kendala berhasil diatasi, pengujian dapat berjalan dengan baik.

### Hasil Pengujian

Berdasarkan hasil pengujian menggunakan Maven, diperoleh hasil sebagai berikut:

| Jenis Pengujian | Total Tes | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| Pengujian minggu 1–10 | 59 | 0 | 0 | 0 |
| Minggu10PolaTest | 13 | 0 | 0 | 0 |

Kedua proses pengujian berakhir dengan status `BUILD SUCCESS`. Artinya, seluruh tes yang dijalankan berhasil tanpa kegagalan maupun error.

## Penggunaan AI

- **Alat yang dipakai:** Claude (Anthropic).
- **Bagian yang dibantu AI:** Pembuatan metode `AsetFactory.buat`, konstruktor dan metode `hitung` pada `LayananDenda`, pengujian `Minggu10PolaTest`, penambahan asumsi A-09, serta penyusunan catatan dan laporan minggu kesepuluh.
- **Prompt utama:** "tolong arahkan saya dan tuntun mengerjakan minggu ke 10 step by stepnya" disertai tautan repositori.

### Yang Saya Ubah atau Tolak dari Saran AI, dan Alasannya

Saya mempertahankan keputusan bahwa factory tidak melakukan normalisasi masukan karena sudah disesuaikan dengan asumsi A-09. Saya juga tetap menyerahkan validasi kode, nama, dan kapasitas positif kepada konstruktor masing-masing kelas aset.

Menurut saya, aturan validasi sebaiknya berada di satu tempat saja. Jika factory ikut melakukan pemeriksaan yang sama, aturan tersebut bisa berbeda dengan validasi pada konstruktor dan membuat kode lebih sulit dirawat. Masukan yang salah format juga lebih baik ditolak dengan pesan yang jelas daripada ditebak atau diubah secara otomatis oleh program.

### Satu Hal yang Saya Pahami Lebih Baik Sekarang

Setelah mengerjakan materi minggu kesepuluh, saya lebih memahami perbedaan antara Factory dan Strategy.

Factory digunakan untuk menyembunyikan proses pembuatan objek. Jadi, pemanggil cukup menentukan jenis aset yang ingin dibuat tanpa harus mengetahui proses pembuatan objek secara langsung.

Sementara itu, Strategy digunakan untuk memisahkan cara melakukan suatu proses. Dalam program ini, aturan perhitungan denda dapat diganti antara `DendaFlat` dan `DendaProgresif` tanpa harus mengubah kelas `LayananDenda`.

Saya juga belajar bahwa pengujian sangat berguna untuk memastikan keputusan desain benar-benar berjalan sesuai aturan. Contohnya, asumsi A-01 dan A-09 tidak hanya ditulis dalam dokumentasi, tetapi juga diperiksa melalui pengujian setiap kali kode mengalami perubahan.

## Kesimpulan

Pada minggu kesepuluh, saya telah mempelajari dan menerapkan pola Factory dan Strategy pada program Aset Pinjam. Saya juga membuat 13 tes sendiri untuk memeriksa proses pembuatan aset, penggunaan aturan denda, dan beberapa kondisi masukan.

Dari pengerjaan ini, saya menjadi lebih memahami bahwa desain yang memisahkan tanggung jawab dapat membuat kode lebih mudah dikembangkan, diganti, dan diuji.

Berdasarkan hasil pengujian menggunakan Maven, seluruh 13 tes buatan sendiri berhasil dijalankan dengan 0 kegagalan dan 0 error. Pengujian keseluruhan dari minggu 1 sampai minggu 10 juga berhasil dengan total 59 tes, 0 kegagalan, dan 0 error. Kedua pengujian berakhir dengan status `BUILD SUCCESS`.

Dengan demikian, pengerjaan minggu kesepuluh telah selesai dan hasil pengujian menunjukkan bahwa fitur yang dikerjakan dapat berjalan sesuai dengan pengujian yang telah dibuat.