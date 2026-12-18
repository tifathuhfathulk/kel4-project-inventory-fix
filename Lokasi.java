/**
 * Menyimpan data lokasi/tempat penyimpanan (contoh: Gudang A, Ruang IT).
 */
public class Lokasi {
    private String id;
    private String nama;
    private String keterangan;

    public Lokasi(String id, String nama, String keterangan) {
        this.id = id;
        this.nama = nama;
        this.keterangan = keterangan;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getKeterangan() { return keterangan; }

    public String toCsv() {
        return Database.gabung(id, nama, keterangan);
    }

    public static Lokasi dariCsv(String[] f) {
        return new Lokasi(f[0], f[1], f[2]);
    }
}