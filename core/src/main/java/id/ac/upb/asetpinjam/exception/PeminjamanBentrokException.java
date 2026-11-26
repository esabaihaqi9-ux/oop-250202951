package id.ac.upb.asetpinjam.exception;

/** Minggu 9: jadwal peminjaman bentrok. Pesan menyebut kode aset yang bentrok. */
public class PeminjamanBentrokException extends AsetPinjamException {

    private final String kodeAset;

    public PeminjamanBentrokException(String kodeAset) {
        super("Jadwal bentrok: aset " + kodeAset + " sudah dipinjam pada rentang waktu tersebut");
        this.kodeAset = kodeAset;
    }

    public String getKodeAset() {
        return kodeAset;
    }
}