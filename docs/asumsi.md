# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok (minggu 7)
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: tidak bentrok. Rentang waktu diperlakukan setengah terbuka `[mulai, selesai)`: waktu selesai tidak ikut
  dihitung sebagai waktu terpakai. Dua rentang bentrok hanya jika `baru.mulai < ada.selesai` dan `ada.mulai < baru.selesai`.
- Alasan: dalam praktik peminjaman ruang, kelas yang selesai pukul 11:00 dan kelas berikutnya yang mulai pukul 11:00
  memang berurutan. Jika dianggap bentrok, aset tidak pernah bisa dipakai beruntun tanpa jeda buatan. Aturan bisnis
  nomor 4 juga hanya menyebut "jelas tumpang tindih". Rumus ini simetris, sehingga hasilnya sama
  meski dua peminjaman ditukar posisinya.
- Dampak ke kode: `JadwalPeminjaman.bentrok(...)`.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok`,
  `BatasBentrokTest.mulaiSamaDenganSelesaiYangLainTidakBentrok`, `BatasBentrokTest.tumpangTindihSatuMenitBentrok`.

## A-07: peminjaman DITOLAK atau DIBATALKAN pada jadwal (minggu 7, sebagian)
- Pertanyaan: apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal? (Bagian kedua pertanyaan,
  yaitu apakah DIAJUKAN dihitung dalam kuota laptop, belum diputuskan: dibahas di minggu 9.)
- Keputusan: tidak menempati jadwal. `bentrok` mengabaikan peminjaman berstatus DITOLAK dan DIBATALKAN. Status lain
  (DIAJUKAN, DISETUJUI, DIPINJAM, TERLAMBAT, DIKEMBALIKAN) tetap dihitung.
- Alasan: peminjaman yang ditolak atau dibatalkan tidak pernah terjadi, sehingga slot waktunya seharusnya bisa dipakai
  orang lain. Jika tetap memblokir, satu pembatalan akan mengunci aset tanpa alasan.
- Dampak ke kode: `JadwalPeminjaman.bentrok(...)` dan metode privat `menempatiJadwal(...)`.
- Tes yang membuktikan: `BatasBentrokTest.peminjamanDitolakTidakMenempatiJadwal`,
  `BatasBentrokTest.peminjamanDibatalkanTidakMenempatiJadwal`,
  `BatasBentrokTest.peminjamanDisetujuiTetapMenempatiJadwal`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-02: normalisasi kode dan nama aset (minggu 2)
- Pertanyaan: apakah kode dan nama aset dinormalisasi (trim, huruf besar) saat disimpan?
- Keputusan: tidak. Nilai disimpan apa adanya. Yang ditolak hanya null, kosong, atau berisi spasi saja (`isBlank()`).
- Alasan: kode aset kelak dipakai sebagai kunci pencarian (minggu 8 dan seterusnya) dan disimpan ke database (minggu 11).
  Mengubah isinya diam-diam bisa membuat kode yang dimasukkan pengguna berbeda dengan yang tersimpan. Normalisasi lebih
  tepat dilakukan di lapisan input, bukan di dalam model.
- Dampak ke kode: `Aset.pastikanTidakKosong(...)` hanya memvalidasi dan mengembalikan nilai asli.
- Tes yang membuktikan: `AsetKodeNamaTest.kodeDisimpanApaAdanyaTanpaNormalisasi`.

## A-03: rumus denda progresif (minggu 5)
- Pertanyaan: bagaimana denda dihitung agar makin berat bila makin lama terlambat?
- Keputusan: 7 hari pertama sama dengan denda flat. Mulai hari ke-8, tiap hari tambahan dihitung dua kali lipat.
  Rumus: `progresif(h) = flat(h) + max(0, h - 7) x flat(1)`.
- Alasan: keterlambatan singkat tetap diperlakukan sama dengan denda flat, sedangkan keterlambatan panjang
  (aset tidak tersedia bagi peminjam lain) dikenai beban lebih besar. Rumus ini memakai `hitungDenda`, sehingga
  multiplier jenis aset dan tarif varian ikut otomatis. Tidak pernah di bawah flat, tidak turun saat hari bertambah,
  dan pada hari ke-30 lebih mahal dari flat.
- Dampak ke kode: `DendaProgresif.hitung(...)`.
- Tes yang membuktikan: `Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal`.

## A-04: struktur data dan urutan jadwal (minggu 7)
- Pertanyaan: struktur data apa yang dipakai `JadwalPeminjaman`, dan bagaimana urutan jika waktu mulai sama?
- Keputusan: data tetap disimpan dalam satu `List<Peminjaman>`. `perAset()` dihitung dari list itu saat dipanggil
  (`groupingBy` ke `LinkedHashMap`), bukan disimpan sebagai `Map` terpisah. Urutan: waktu mulai, lalu waktu selesai,
  lalu id.
- Alasan: satu sumber data berarti `tambah`, `hapus`, dan `bentrok` tidak perlu menjaga dua struktur tetap sinkron.
  Pada skala tugas ini (jadwal di memori, jumlah kecil), menelusuri list sudah cukup. `Map` akan layak dipertimbangkan
  jika jadwal sangat besar dan `bentrok` sering dipanggil. Tie-break dengan selesai dan id membuat urutan selalu sama
  untuk data yang sama.
- Dampak ke kode: `JadwalPeminjaman.semuaUrutMulai()`, `JadwalPeminjaman.perAset()`, konstanta `URUT_MULAI`.
- Tes yang membuktikan: `BatasBentrokTest.urutanMulaiSamaDiurutkanMenurutSelesaiLaluId`.

## A-07 (lanjutan): DIAJUKAN dan kuota laptop (minggu 9)
- Pertanyaan: apakah peminjaman berstatus DIAJUKAN dihitung dalam kuota laptop?
- Keputusan: tidak. Kuota hanya menghitung laptop berstatus DISETUJUI atau DIPINJAM milik peminjam yang sama,
  sesuai aturan pasti minggu 9. Status DIAJUKAN, DITOLAK, DIBATALKAN, TERLAMBAT, dan DIKEMBALIKAN tidak dihitung.
- Alasan: pengajuan belum tentu disetujui. Jika DIAJUKAN dihitung, peminjam yang mengajukan banyak laptop sekaligus
  akan terkunci sebelum ada keputusan petugas. Laptop yang sudah DIKEMBALIKAN harus melepaskan kuota agar bisa
  dipinjam lagi.
- Dampak ke kode: `JadwalPeminjaman.ajukan(...)` dan metode privat `laptopAktif(...)`.
- Tes yang membuktikan: `KeputusanMinggu09Test.laptopBerstatusDiajukanTidakDihitungDalamKuota`,
  `KeputusanMinggu09Test.laptopBerstatusDipinjamDihitungDalamKuota`,
  `KeputusanMinggu09Test.laptopYangSudahDikembalikanMelepasKuota`,
  `KeputusanMinggu09Test.slotPeminjamanDitolakBisaDiajukanLagi`.

## A-08: pesan exception dan urutan pemeriksaan `ajukan` (minggu 9)
- Pertanyaan: bagaimana pesan exception disusun, dan mana yang diperiksa lebih dulu, bentrok atau kuota?
- Keputusan: pesan memuat data yang dibutuhkan pemanggil (kode aset; id peminjam dan kuota; status asal dan
  tujuan), dan nilai itu juga tersedia lewat getter. `ajukan` memeriksa bentrok dulu, baru kuota. Semua pemeriksaan
  selesai sebelum `daftar.add`, sehingga jadwal tidak berubah jika gagal. `ubahStatus` juga memeriksa dulu sebelum
  mengubah `status`.
- Alasan: kegagalan harus atomik (objek tetap konsisten). Bentrok bersifat milik aset, kuota milik peminjam;
  bentrok diperiksa lebih dulu karena tidak bergantung pada riwayat peminjam.
- Dampak ke kode: tiga kelas exception, `Peminjaman.ubahStatus`, `JadwalPeminjaman.ajukan`.
- Tes yang membuktikan: `Minggu09ExceptionTest` (tes dosen) dan `KeputusanMinggu09Test.diajukanTidakBolehLangsungDibatalkan`.

## A-09: masukan `AsetFactory.buat` dibaca apa adanya (minggu 10)
- Pertanyaan: apakah atribut berupa teks (kapasitas, tingkat risiko) dinormalisasi, misalnya di-trim atau huruf kecil diterima ("tinggi")?
- Keputusan: tidak. Kapasitas harus berupa bilangan bulat persis (`Integer.parseInt`), jadi " 80", "8.5", dan "" ditolak. Tingkat risiko
  harus sama persis dengan nama enum `TingkatRisiko` (huruf besar), jadi "tinggi" ditolak. Semua kegagalan menjadi `IllegalArgumentException`.
- Alasan: konsisten dengan A-02 (nilai tidak diubah diam-diam di dalam model). Masukan yang salah format lebih baik ditolak
  jelas daripada ditebak. Normalisasi lebih tepat dilakukan di lapisan input (formulir atau API).
- Dampak ke kode: `AsetFactory.buat(...)` beserta metode privat `ubahKeInt` dan `ubahKeRisiko`. Validasi lain (kode/nama kosong,
  kapasitas nol atau negatif, spesifikasi kosong) tetap milik konstruktor `Ruang`, `Laptop`, dan `AlatLab`.
- Tes yang membuktikan: `Minggu10PolaTest.factoryMenolakKapasitasYangBukanAngkaPositif`,
  `Minggu10PolaTest.factoryMenolakTingkatRisikoYangBukanNamaEnumPersis`,
  `Minggu10PolaTest.factoryTetapMeneruskanValidasiKodeKosongDariKonstruktorAset`.