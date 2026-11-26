package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk keputusan minggu 9 (docs/asumsi.md, A-07 bagian kedua dan A-08).
 *
 * <p>Keputusan: DIAJUKAN tidak dihitung dalam kuota laptop; DITOLAK/DIBATALKAN tidak menempati
 * jadwal sehingga slotnya bisa diajukan lagi.
 */
class KeputusanMinggu09Test {

    private final int kuota = Varian.aktif().kuotaLaptop;

    @Test
    void laptopBerstatusDiajukanTidakDihitungDalamKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            // status tetap DIAJUKAN (belum disetujui)
            jadwal.tambah(pinjam("d" + i, budi, laptop("L-" + i), 8, 9));
        }
        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 8, 9)))
                .doesNotThrowAnyException();
    }

    @Test
    void laptopBerstatusDipinjamDihitungDalamKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("p" + i, budi, laptop("L-" + i), 8, 9);
            p.ubahStatus(StatusPeminjaman.DISETUJUI);
            p.ubahStatus(StatusPeminjaman.DIPINJAM);
            jadwal.tambah(p);
        }
        assertThatThrownBy(() -> jadwal.ajukan(pinjam("lebih", budi, laptop("L-LEBIH"), 8, 9)))
                .isInstanceOf(KuotaHabisException.class);
    }

    @Test
    void laptopYangSudahDikembalikanMelepasKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("p" + i, budi, laptop("L-" + i), 8, 9);
            p.ubahStatus(StatusPeminjaman.DISETUJUI);
            p.ubahStatus(StatusPeminjaman.DIPINJAM);
            p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
            jadwal.tambah(p);
        }
        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 10, 11)))
                .doesNotThrowAnyException();
    }

    @Test
    void slotPeminjamanDitolakBisaDiajukanLagi() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjaman ditolak = pinjam("t", peminjam("P1"), ruang("R-1"), 9, 11);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);
        assertThatCode(() -> jadwal.ajukan(pinjam("baru", peminjam("P2"), ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
    }

    @Test
    void diajukanTidakBolehLangsungDibatalkan() {
        // Aturan pasti nomor 6: DIAJUKAN hanya bisa ke DISETUJUI atau DITOLAK.
        Peminjaman p = pinjam("x", peminjam("P1"), ruang("R-1"), 8, 9);
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN")
                .hasMessageContaining("DIBATALKAN");
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }
}