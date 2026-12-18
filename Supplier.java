/**
 * Menyimpan data supplier. Setiap supplier melayani satu kategori barang.
 */
public class Supplier {
    private String id;
    private String nama;
    private String kontak;
    private String alamat;
    private String idKategori;

    public Supplier(String id, String nama, String kontak, String alamat, String idKategori) {
        this.id = id;
        this.nama = nama;
        this.kontak = kontak;
        this.alamat = alamat;
        this.idKategori = idKategori;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getKontak() { return kontak; }
    public String getAlamat() { return alamat; }
    public String getIdKategori() { return idKategori; }

    public String toCsv() {
        return Database.gabung(id, nama, kontak, alamat, idKategori);
    }

    public static Supplier dariCsv(String[] f) {
        return new Supplier(f[0], f[1], f[2], f[3], f[4]);
    }
}