/**
 * Menyimpan data kategori barang (contoh: Elektronik, Alat Tulis).
 */
public class Kategori {
    private String id;
    private String nama;

    public Kategori(String id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String toCsv() {
        return Database.gabung(id, nama);
    }

    public static Kategori dariCsv(String[] f) {
        return new Kategori(f[0], f[1]);
    }
}