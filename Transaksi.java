import java.time.LocalDate;

/**
 * Mencatat satu transaksi barang: pembelian, peminjaman, atau pengembalian.
 *
 * Barang MASUK  = pembelian + pengembalian
 * Barang KELUAR = peminjaman
 */
public class Transaksi {
    public static final String PEMBELIAN = "Pembelian";
    public static final String PEMINJAMAN = "Peminjaman";
    public static final String PENGEMBALIAN = "Pengembalian";

    private String id;
    private String tipe;
    private String idBarang;
    private String namaBarang;
    private int jumlah;
    private LocalDate tanggal;
    private String keterangan; // nama supplier atau nama peminjam

    public Transaksi(String id, String tipe, String idBarang, String namaBarang,
                     int jumlah, LocalDate tanggal, String keterangan) {
        this.id = id;
        this.tipe = tipe;
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
        this.keterangan = keterangan;
    }

    public String getId() { return id; }
    public String getTipe() { return tipe; }
    public String getIdBarang() { return idBarang; }
    public String getNamaBarang() { return namaBarang; }
    public int getJumlah() { return jumlah; }
    public LocalDate getTanggal() { return tanggal; }
    public String getKeterangan() { return keterangan; }

    public boolean isMasuk() {
        return tipe.equals(PEMBELIAN) || tipe.equals(PENGEMBALIAN);
    }

    public boolean isKeluar() {
        return tipe.equals(PEMINJAMAN);
    }

    public String toCsv() {
        return Database.gabung(id, tipe, idBarang, namaBarang, String.valueOf(jumlah),
                tanggal.toString(), keterangan);
    }

    public static Transaksi dariCsv(String[] f) {
        return new Transaksi(f[0], f[1], f[2], f[3], Integer.parseInt(f[4]),
                LocalDate.parse(f[5]), f[6]);
    }
}