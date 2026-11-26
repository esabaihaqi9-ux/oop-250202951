# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan

Pada minggu kesembilan, saya mengerjakan materi Exception Handling pada program Aset Pinjam. Saya memperbaiki tiga exception, yaitu `PeminjamanBentrokException`, `KuotaHabisException`, dan `StatusTidakSahException`, agar dapat menerima data yang diperlukan dan menampilkan pesan kesalahan yang lebih jelas.

Saya juga mengerjakan metode `Peminjaman.ubahStatus` untuk mengatur perpindahan status peminjaman yang diperbolehkan. Selain itu, metode `JadwalPeminjaman.ajukan` saya gunakan untuk memeriksa bentrok jadwal dan kuota laptop sebelum data peminjaman ditambahkan.

Untuk memastikan program berjalan dengan baik, saya membuat `KeputusanMinggu09Test` dan menambahkan asumsi A-07 (lanjutan) serta A-08 pada file `docs/asumsi.md`.

## Keputusan desain

- Perpindahan status peminjaman menggunakan `EnumMap` yang berisi kumpulan status tujuan yang diperbolehkan.
- Status akhir peminjaman tidak bisa berpindah ke status lain.
- Pemeriksaan dilakukan sebelum status diubah atau data ditambahkan, supaya jika terjadi kesalahan, data tetap aman.
- Status `DIAJUKAN` tidak dihitung dalam kuota peminjaman sesuai asumsi A-07 lanjutan.
- Pemeriksaan bentrok dilakukan terlebih dahulu sebelum pemeriksaan kuota sesuai asumsi A-08.

## Kendala

Saat menjalankan pengujian, saya sempat mengalami kendala karena perintah Maven belum bisa dijalankan melalui PowerShell. Hal ini terjadi karena lokasi Maven belum masuk ke PATH.

Saya mengatasinya dengan menambahkan folder Maven ke PATH menggunakan perintah PowerShell, kemudian menjalankan kembali script pengujian `uji.ps1` dengan opsi minggu kesembilan.

Setelah itu, proses pengujian berhasil dijalankan. Seluruh 52 tes dari minggu 1 sampai minggu 9 berhasil dilewati tanpa ada kegagalan maupun error. Proses Maven juga berakhir dengan status `BUILD SUCCESS`.

## Penggunaan AI

- **Alat yang dipakai:** Claude (Anthropic).
- **Bagian yang dibantu AI:** Pembuatan tiga kelas exception, metode `Peminjaman.ubahStatus`, metode `JadwalPeminjaman.ajukan`, pengujian `KeputusanMinggu09Test`, entri asumsi A-07 (lanjutan) dan A-08, serta penyusunan catatan minggu kesembilan.
- **Prompt utama:** "Tolong bantu menuntun saya mengerjakan minggu ke 9 dan ajarkan saya step by step agar saya bisa memahaminya" disertai tautan repositori.

### Yang saya ubah atau tolak dari saran AI, dan alasannya

Saya memastikan pemeriksaan bentrok dilakukan sebelum pemeriksaan kuota, sesuai keputusan desain A-08. Saya juga mempertahankan aturan bahwa status `DIAJUKAN` tidak dihitung dalam kuota peminjaman.

Menurut saya, urutan pemeriksaan ini penting agar program memberikan alasan penolakan yang sesuai dan tidak mengubah data peminjaman ketika pengajuan gagal.

### Satu hal yang saya pahami lebih baik sekarang

Saya lebih memahami bahwa Exception Handling digunakan untuk menangani kesalahan agar program tidak berjalan dengan kondisi yang salah. Saya juga belajar bahwa pemeriksaan harus dilakukan sebelum data diubah, sehingga ketika terjadi exception, data peminjaman tetap aman dan konsisten.

### Kesimpulan
Pada minggu kesembilan, saya telah mempelajari dan menerapkan Exception Handling pada program Aset Pinjam. Saya memahami cara menangani kesalahan menggunakan exception, mengatur perpindahan status peminjaman, serta melakukan pemeriksaan bentrok dan kuota sebelum data ditambahkan.

Dari pengerjaan ini, saya belajar bahwa validasi sangat penting agar program tidak mengalami kesalahan dan data tetap konsisten. Setelah menjalankan pengujian minggu 1 sampai minggu 9, seluruh 52 tes berhasil dengan 0 kegagalan dan 0 error. Dengan demikian, fitur yang dikerjakan pada minggu kesembilan dapat berjalan sesuai dengan aturan yang telah ditentukan.