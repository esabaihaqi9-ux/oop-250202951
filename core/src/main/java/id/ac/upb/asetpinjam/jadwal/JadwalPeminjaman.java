package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /** Urutan standar jadwal: waktu mulai, lalu waktu selesai, lalu id (agar hasil selalu deterministik). */
    private static final Comparator<Peminjaman> URUT_MULAI = Comparator
            .comparing(Peminjaman::getMulai)
            .thenComparing(Peminjaman::getSelesai)
            .thenComparing(Peminjaman::getId);

    /**
     * Minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     *
     * <p>Keputusan (docs/asumsi.md, A-01 dan A-07):
     * <ul>
     *   <li>Rentang waktu dianggap setengah terbuka [mulai, selesai). Selesai yang sama dengan mulai
     *       TIDAK bentrok (09:00-11:00 dan 11:00-13:00 boleh berurutan).</li>
     *   <li>Peminjaman berstatus DITOLAK atau DIBATALKAN tidak lagi menempati jadwal.</li>
     * </ul>
     * Dua rentang tumpang tindih bila masing-masing mulai sebelum yang lain selesai.
     */
    public boolean bentrok(Peminjaman baru) {
        return daftar.stream()
                .filter(JadwalPeminjaman::menempatiJadwal)
                .filter(ada -> ada.getAset().getKode().equals(baru.getAset().getKode()))
                .anyMatch(ada -> baru.getMulai().isBefore(ada.getSelesai())
                        && ada.getMulai().isBefore(baru.getSelesai()));
    }

    /** DITOLAK dan DIBATALKAN dianggap tidak pernah terjadi sehingga tidak memblokir jadwal. */
    private static boolean menempatiJadwal(Peminjaman p) {
        StatusPeminjaman s = p.getStatus();
        return s != StatusPeminjaman.DITOLAK && s != StatusPeminjaman.DIBATALKAN;
    }

    /** Minggu 7: semua peminjaman, diurutkan menaik menurut waktu mulai. Mengembalikan salinan baru. */
    public List<Peminjaman> semuaUrutMulai() {
        return daftar.stream().sorted(URUT_MULAI).collect(Collectors.toList());
    }

    /**
     * Minggu 7: peminjaman dikelompokkan menurut kode aset. Peta dan daftar di dalamnya adalah salinan;
     * tiap daftar terurut menurut waktu mulai.
     */
    public Map<String, List<Peminjaman>> perAset() {
        return daftar.stream()
                .sorted(URUT_MULAI)
                .collect(Collectors.groupingBy(
                        p -> p.getAset().getKode(),
                        LinkedHashMap::new,
                        Collectors.toList()));
    }

    /** Minggu 7: hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Minggu 9: periksa lalu tambahkan. Urutan pemeriksaan: bentrok dulu, lalu kuota laptop.
     * Bila ada pemeriksaan yang gagal, exception dilempar SEBELUM {@code daftar.add}, sehingga
     * jadwal tidak berubah.
     *
     * @throws PeminjamanBentrokException jika bentrok dengan peminjaman lain pada aset yang sama
     * @throws KuotaHabisException jika laptop dan peminjam sudah memegang {@link #kuotaLaptop()} laptop aktif
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset() instanceof Laptop && laptopAktif(baru) >= kuotaLaptop) {
            throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
        }
        daftar.add(baru);
    }

    /** Jumlah laptop aktif (DISETUJUI atau DIPINJAM) milik peminjam yang sama dengan {@code baru}. */
    private long laptopAktif(Peminjaman baru) {
        return daftar.stream()
                .filter(p -> p.getPeminjam().id().equals(baru.getPeminjam().id()))
                .filter(p -> p.getAset() instanceof Laptop)
                .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                        || p.getStatus() == StatusPeminjaman.DIPINJAM)
                .count();
    }
}