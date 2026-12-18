/**
 * Mencatat berapa unit suatu barang yang disimpan di suatu lokasi.
 * Satu barang bisa punya beberapa StokLokasi (barang tersebar di banyak tempat).
 */
public class StokLokasi {
    private String idBarang;
    private String idLokasi;
    private int jumlah;

    public StokLokasi(String idBarang, String idLokasi, int jumlah) {
        this.idBarang = idBarang;
        this.idLokasi = idLokasi;
        this.jumlah = jumlah;
    }

    public String getIdBarang() { return idBarang; }
    public String getIdLokasi() { return idLokasi; }
    public int getJumlah() { return jumlah; }

    public void tambah(int n) { jumlah += n; }
    public void kurangi(int n) { jumlah -= n; }

    public String toCsv() {
        return Database.gabung(idBarang, idLokasi, String.valueOf(jumlah));
    }

    public static StokLokasi dariCsv(String[] f) {
        return new StokLokasi(f[0], f[1], Integer.parseInt(f[2]));
    }
}