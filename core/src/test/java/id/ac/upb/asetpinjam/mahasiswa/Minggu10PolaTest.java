package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri minggu 10: pola Factory, pola Strategy, dan batas waktu bentrok (A-01).
 * Keputusan tambahan factory dicatat di docs/asumsi.md (A-09).
 */
class Minggu10PolaTest {

    @Test
    void factoryRuangMenyimpanKodeNamaDanKapasitas() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-9", "Aula Utama", "120");

        assertThat(a).isInstanceOf(Ruang.class);
        assertThat(a.getKode()).isEqualTo("R-9");
        assertThat(a.getNama()).isEqualTo("Aula Utama");
        assertThat(((Ruang) a).getKapasitas()).isEqualTo(120);
        assertThat(a.getJenis()).isEqualTo(JenisAset.RUANG);
    }

    @Test
    void factoryLaptopMenyimpanSpesifikasiDanNomorInventaris() {
        Aset a = AsetFactory.buat(JenisAset.LAPTOP, "L-3", "Laptop Lab", "Ryzen 7/16GB", "INV-303");

        assertThat(a).isInstanceOf(Laptop.class);
        assertThat(((Laptop) a).getSpesifikasi()).isEqualTo("Ryzen 7/16GB");
        assertThat(((Laptop) a).getNomorInventaris()).isEqualTo("INV-303");
    }

    @Test
    void factoryAlatLabMemetakanSetiapTingkatRisiko() {
        for (TingkatRisiko risiko : TingkatRisiko.values()) {
            Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Osiloskop", "Lab Elektro", risiko.name());

            assertThat(a).isInstanceOf(AlatLab.class);
            assertThat(((AlatLab) a).getLaboratorium()).isEqualTo("Lab Elektro");
            assertThat(((AlatLab) a).getTingkatRisiko()).isEqualTo(risiko);
        }
    }

    @Test
    void factoryMenolakJenisNull() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X-1", "Apa saja", "1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakJumlahAtributYangSalah() {
        // RUANG butuh 1, LAPTOP butuh 2, ALAT_LAB butuh 2: uji kurang dan lebih untuk tiap jenis
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "10", "lebih"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5", "INV-1", "lebih"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", "TINGGI", "lebih"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakKapasitasYangBukanAngkaPositif() {
        for (String salah : List.of("0", "-5", "8.5", "", "banyak")) {
            assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", salah))
                    .as("kapasitas '%s' harus ditolak", salah)
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void factoryMenolakTingkatRisikoYangBukanNamaEnumPersis() {
        // A-09: nama enum dibaca persis (huruf besar), tanpa normalisasi
        for (String salah : List.of("tinggi", "SANGAT-TINGGI", "")) {
            assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", salah))
                    .as("risiko '%s' harus ditolak", salah)
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void factoryTetapMeneruskanValidasiKodeKosongDariKonstruktorAset() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, " ", "Aula", "10"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", " ", "INV-1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMenolakAturanNull() {
        assertThatThrownBy(() -> new LayananDenda(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMeneruskanAsetDanHariKeStrategi() {
        List<Object> dipanggil = new ArrayList<>();
        Aset aset = ruang("R-1");
        LayananDenda layanan = new LayananDenda((a, hari) -> {
            dipanggil.add(a);
            dipanggil.add(hari);
            return 123L;
        });

        assertThat(layanan.hitung(aset, 4)).isEqualTo(123L);
        assertThat(dipanggil).containsExactly(aset, 4);
    }

    @Test
    void menggantiStrategiMengubahHasilTanpaMengubahLayanan() {
        Aset aset = ruang("R-1");
        long flat30 = new LayananDenda(new DendaFlat()).hitung(aset, 30);
        long progresif30 = new LayananDenda(new DendaProgresif()).hitung(aset, 30);

        assertThat(flat30).isEqualTo(aset.hitungDenda(30));
        assertThat(progresif30).isGreaterThan(flat30);
        // 7 hari pertama kedua strategi sama (A-03)
        assertThat(new LayananDenda(new DendaProgresif()).hitung(aset, 7))
                .isEqualTo(new LayananDenda(new DendaFlat()).hitung(aset, 7));
    }

    @Test
    void layananDendaMemakaiTarifVarianMilikSaya() {
        Aset aset = ruang("R-1");
        // Ruang: multiplier 1, jadi denda 3 hari = 3 x tarif varian
        assertThat(new LayananDenda(new DendaFlat()).hitung(aset, 3))
                .isEqualTo(3L * Varian.aktif().dendaPerHari);
    }

    @Test
    void batasWaktuBentrokSelesaiSamaDenganMulaiTidakBentrok() {
        // A-01: rentang [mulai, selesai). 09:00-11:00 lalu 11:00-13:00 pada aset sama tidak bentrok
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        jadwal.tambah(pinjam("a", peminjam("P1"), ruang("R-1"), 9, 11));

        assertThat(jadwal.bentrok(pinjam("b", peminjam("P2"), ruang("R-1"), 11, 13))).isFalse();
        assertThat(jadwal.bentrok(pinjam("c", peminjam("P2"), ruang("R-1"), 10, 12))).isTrue();
    }
}
