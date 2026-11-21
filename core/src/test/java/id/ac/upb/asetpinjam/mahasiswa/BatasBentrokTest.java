package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.jam;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk keputusan A-01 dan A-07 (docs/asumsi.md).
 *
 * <p>Keputusan: rentang waktu setengah terbuka [mulai, selesai). Selesai yang sama dengan mulai
 * TIDAK bentrok. Peminjaman DITOLAK atau DIBATALKAN tidak menempati jadwal.
 */
class BatasBentrokTest {

    private JadwalPeminjaman jadwal;

    @BeforeEach
    void siapkan() {
        jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        // Jadwal dasar: R-1 dipakai 09:00-11:00
        jadwal.tambah(pinjam("dasar", peminjam("P1"), ruang("R-1"), 9, 11));
    }

    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        // 09:00-11:00 lalu 11:00-13:00 pada aset yang sama: berurutan, bukan bentrok
        Peminjaman sesudah = pinjam("x", peminjam("P2"), ruang("R-1"), 11, 13);
        assertThat(jadwal.bentrok(sesudah)).isFalse();
    }

    @Test
    void mulaiSamaDenganSelesaiYangLainTidakBentrok() {
        // arah sebaliknya: yang baru selesai tepat saat yang lama mulai (07:00-09:00)
        Peminjaman sebelum = pinjam("x", peminjam("P2"), ruang("R-1"), 7, 9);
        assertThat(jadwal.bentrok(sebelum)).isFalse();
    }

    @Test
    void tumpangTindihSatuMenitBentrok() {
        // 10:59 masih berada di dalam 09:00-11:00, jadi bentrok
        Peminjaman baru = new Peminjaman("x", peminjam("P2"), ruang("R-1"),
                LocalDateTime.of(2026, 3, 2, 10, 59), jam(13));
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    @Test
    void rentangIdentikBentrok() {
        Peminjaman sama = pinjam("x", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(sama)).isTrue();
    }

    @Test
    void membungkusRentangLamaBentrok() {
        // yang baru lebih panjang dan membungkus yang lama
        Peminjaman luas = pinjam("x", peminjam("P2"), ruang("R-1"), 8, 12);
        assertThat(jadwal.bentrok(luas)).isTrue();
    }

    @Test
    void bedaHariTidakBentrokMeskiJamSama() {
        Peminjaman besok = new Peminjaman("x", peminjam("P2"), ruang("R-1"),
                jam(9).plusDays(1), jam(11).plusDays(1));
        assertThat(jadwal.bentrok(besok)).isFalse();
    }

    @Test
    void peminjamanDitolakTidakMenempatiJadwal() {
        Peminjaman ditolak = pinjam("t", peminjam("P3"), ruang("R-2"), 9, 11);
        ditolak.setStatusDariPenyimpanan(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman baru = pinjam("x", peminjam("P2"), ruang("R-2"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void peminjamanDibatalkanTidakMenempatiJadwal() {
        Peminjaman batal = pinjam("b", peminjam("P3"), ruang("R-3"), 9, 11);
        batal.setStatusDariPenyimpanan(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(batal);

        Peminjaman baru = pinjam("x", peminjam("P2"), ruang("R-3"), 10, 12);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void peminjamanDisetujuiTetapMenempatiJadwal() {
        Peminjaman setuju = pinjam("s", peminjam("P3"), ruang("R-4"), 9, 11);
        setuju.setStatusDariPenyimpanan(StatusPeminjaman.DISETUJUI);
        jadwal.tambah(setuju);

        Peminjaman baru = pinjam("x", peminjam("P2"), ruang("R-4"), 10, 12);
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    @Test
    void urutanMulaiSamaDiurutkanMenurutSelesaiLaluId() {
        // tie-break semuaUrutMulai: mulai sama -> selesai lebih awal dulu -> id
        jadwal.tambah(pinjam("b", peminjam("P2"), ruang("R-5"), 13, 15));
        jadwal.tambah(pinjam("a", peminjam("P2"), ruang("R-6"), 13, 15));
        jadwal.tambah(pinjam("c", peminjam("P2"), ruang("R-7"), 13, 14));

        assertThat(jadwal.semuaUrutMulai())
                .extracting(Peminjaman::getId)
                .containsExactly("dasar", "c", "a", "b");
    }
}