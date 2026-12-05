package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Membuat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     *
     * @throws IllegalArgumentException jika jenis null, jumlah atribut salah, kapasitas bukan angka bulat,
     *     atau tingkat risiko bukan nama enum yang dikenal. Validasi lain (kode/nama kosong, kapasitas
     *     tidak positif, dan sebagainya) tetap dilakukan oleh konstruktor kelas aset masing-masing.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("jenis aset tidak boleh null");
        }
        String[] data = atribut == null ? new String[0] : atribut;

        return switch (jenis) {
            case RUANG -> {
                pastikanJumlah(jenis, data, 1);
                yield new Ruang(kode, nama, ubahKeInt(data[0], "kapasitas"));
            }
            case LAPTOP -> {
                pastikanJumlah(jenis, data, 2);
                yield new Laptop(kode, nama, data[0], data[1]);
            }
            case ALAT_LAB -> {
                pastikanJumlah(jenis, data, 2);
                yield new AlatLab(kode, nama, data[0], ubahKeRisiko(data[1]));
            }
        };
    }

    private static void pastikanJumlah(JenisAset jenis, String[] data, int diharapkan) {
        if (data.length != diharapkan) {
            throw new IllegalArgumentException(
                    jenis + " membutuhkan " + diharapkan + " atribut, tetapi diberi " + data.length);
        }
    }

    private static int ubahKeInt(String nilai, String namaField) {
        if (nilai == null) {
            throw new IllegalArgumentException(namaField + " tidak boleh null");
        }
        try {
            return Integer.parseInt(nilai);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat: '" + nilai + "'", e);
        }
    }

    private static TingkatRisiko ubahKeRisiko(String nilai) {
        if (nilai == null) {
            throw new IllegalArgumentException("tingkatRisiko tidak boleh null");
        }
        try {
            return TingkatRisiko.valueOf(nilai);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("tingkatRisiko tidak dikenal: '" + nilai + "'", e);
        }
    }
}