/**
 * Menyimpan data satu jenis barang kantor.
 *
 * Jumlah unit dicatat per kondisi:
 *   baik       = unit berkondisi baik yang tersedia (bisa dipinjam)
 *   rusak      = unit rusak
 *   diperbaiki = unit yang sedang diperbaiki
 *   dipinjam   = unit yang sedang dipinjam
 *
 * Lokasi penyimpanan dicatat terpisah di class StokLokasi.
 */
public class Barang {
    public static final String BAIK = "Baik";
    public static final String RUSAK = "Rusak";
    public static final String DIPERBAIKI = "Diperbaiki";

    private String id;
    private String nama;
    private String idKategori;
    private int baik;
    private int rusak;
    private int diperbaiki;
    private int dipinjam;

    public Barang(String id, String nama, String idKategori,
                  int baik, int rusak, int diperbaiki, int dipinjam) {
        this.id = id;
        this.nama = nama;
        this.idKategori = idKategori;
        this.baik = baik;
        this.rusak = rusak;
        this.diperbaiki = diperbaiki;
        this.dipinjam = dipinjam;
    }

    // ---------- getter ----------
    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getIdKategori() { return idKategori; }
    public int getBaik() { return baik; }
    public int getRusak() { return rusak; }
    public int getDiperbaiki() { return diperbaiki; }
    public int getDipinjam() { return dipinjam; }

    /** Unit yang ada di tempat penyimpanan (semua kondisi, tidak termasuk yang dipinjam). */
    public int getTersimpan() { return baik + rusak + diperbaiki; }

    /** Seluruh unit termasuk yang sedang dipinjam. */
    public int getTotal() { return getTersimpan() + dipinjam; }

    public int getJumlah(String kondisi) {
        if (kondisi.equals(BAIK)) return baik;
        if (kondisi.equals(RUSAK)) return rusak;
        return diperbaiki;
    }

    /** Status ketersediaan: Tersedia / Dipinjam / Tdk tersedia / Kosong */
    public String getStatus() {
        if (baik > 0) return "Tersedia";
        if (dipinjam > 0) return "Dipinjam";
        if (getTersimpan() > 0) return "Tdk tersedia";
        return "Kosong";
    }

    // ---------- setter ----------
    public void setNama(String nama) { this.nama = nama; }
    public void setIdKategori(String idKategori) { this.idKategori = idKategori; }

    public void setJumlah(String kondisi, int jumlah) {
        if (kondisi.equals(BAIK)) baik = jumlah;
        else if (kondisi.equals(RUSAK)) rusak = jumlah;
        else diperbaiki = jumlah;
    }

    // ---------- operasi stok ----------
    public void tambahBaik(int jumlah) {
        baik += jumlah;
    }

    /** Barang keluar karena dipinjam: stok baik berkurang otomatis. */
    public void pinjam(int jumlah) {
        baik -= jumlah;
        dipinjam += jumlah;
    }

    /** Barang masuk kembali karena pengembalian. */
    public void kembalikan(int jumlah) {
        dipinjam -= jumlah;
        baik += jumlah;
    }

    // ---------- CSV ----------
    public String toCsv() {
        return Database.gabung(id, nama, idKategori, String.valueOf(baik),
                String.valueOf(rusak), String.valueOf(diperbaiki), String.valueOf(dipinjam));
    }

    public static Barang dariCsv(String[] f) {
        return new Barang(f[0], f[1], f[2], Integer.parseInt(f[3]),
                Integer.parseInt(f[4]), Integer.parseInt(f[5]), Integer.parseInt(f[6]));
    }
}