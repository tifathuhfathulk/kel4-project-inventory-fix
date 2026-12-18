import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Pengelola seluruh data: kategori, supplier, lokasi, barang, stok per lokasi, dan transaksi.
 *
 * - Saat pertama dijalankan (belum ada file CSV), data awal dibuat lalu disimpan.
 * - Setelah itu data dibaca dari folder "data" dan setiap perubahan otomatis disimpan.
 */
public class Inventaris {
    private ArrayList<Kategori> daftarKategori = new ArrayList<Kategori>();
    private ArrayList<Supplier> daftarSupplier = new ArrayList<Supplier>();
    private ArrayList<Lokasi> daftarLokasi = new ArrayList<Lokasi>();
    private ArrayList<Barang> daftarBarang = new ArrayList<Barang>();
    private ArrayList<StokLokasi> daftarStokLokasi = new ArrayList<StokLokasi>();
    private ArrayList<Transaksi> daftarTransaksi = new ArrayList<Transaksi>();

    private int noKategori = 0;
    private int noSupplier = 0;
    private int noLokasi = 0;
    private int noBarang = 0;
    private int noTransaksi = 0;

    private boolean tahanSimpan = true; // true saat memuat / mengisi data awal

    public Inventaris() {
        if (Database.ada("barang.csv")) {
            try {
                muatSemua();
                System.out.println("Data dimuat dari folder \"data\".");
            } catch (Exception e) {
                System.out.println("[!] File data tidak valid (" + e + "). Memakai data awal.");
                kosongkan();
                isiDataAwal();
            }
        } else {
            isiDataAwal();
            System.out.println("Data awal dibuat dan disimpan ke folder \"data\".");
        }
        tahanSimpan = false;
        simpan();
    }

    // =====================================================
    //  DATABASE CSV
    // =====================================================
    private void muatSemua() {
        for (String[] f : Database.baca("kategori.csv")) daftarKategori.add(Kategori.dariCsv(f));
        for (String[] f : Database.baca("supplier.csv")) daftarSupplier.add(Supplier.dariCsv(f));
        for (String[] f : Database.baca("lokasi.csv")) daftarLokasi.add(Lokasi.dariCsv(f));
        for (String[] f : Database.baca("barang.csv")) daftarBarang.add(Barang.dariCsv(f));
        for (String[] f : Database.baca("stoklokasi.csv")) daftarStokLokasi.add(StokLokasi.dariCsv(f));
        for (String[] f : Database.baca("transaksi.csv")) daftarTransaksi.add(Transaksi.dariCsv(f));

        for (Kategori k : daftarKategori) noKategori = Math.max(noKategori, nomorDari(k.getId()));
        for (Supplier s : daftarSupplier) noSupplier = Math.max(noSupplier, nomorDari(s.getId()));
        for (Lokasi l : daftarLokasi) noLokasi = Math.max(noLokasi, nomorDari(l.getId()));
        for (Barang b : daftarBarang) noBarang = Math.max(noBarang, nomorDari(b.getId()));
        for (Transaksi t : daftarTransaksi) noTransaksi = Math.max(noTransaksi, nomorDari(t.getId()));
    }

    private int nomorDari(String id) {
        String digit = id.replaceAll("[^0-9]", "");
        return digit.isEmpty() ? 0 : Integer.parseInt(digit);
    }

    private void kosongkan() {
        daftarKategori.clear();
        daftarSupplier.clear();
        daftarLokasi.clear();
        daftarBarang.clear();
        daftarStokLokasi.clear();
        daftarTransaksi.clear();
        noKategori = 0;
        noSupplier = 0;
        noLokasi = 0;
        noBarang = 0;
        noTransaksi = 0;
    }

    /** Menyimpan semua data ke file CSV. Dipanggil otomatis setiap ada perubahan. */
    public void simpan() {
        if (tahanSimpan) {
            return;
        }
        ArrayList<String> baris = new ArrayList<String>();
        for (Kategori k : daftarKategori) baris.add(k.toCsv());
        Database.tulis("kategori.csv", "id;nama", baris);

        baris = new ArrayList<String>();
        for (Supplier s : daftarSupplier) baris.add(s.toCsv());
        Database.tulis("supplier.csv", "id;nama;kontak;alamat;idKategori", baris);

        baris = new ArrayList<String>();
        for (Lokasi l : daftarLokasi) baris.add(l.toCsv());
        Database.tulis("lokasi.csv", "id;nama;keterangan", baris);

        baris = new ArrayList<String>();
        for (Barang b : daftarBarang) baris.add(b.toCsv());
        Database.tulis("barang.csv", "id;nama;idKategori;baik;rusak;diperbaiki;dipinjam", baris);

        baris = new ArrayList<String>();
        for (StokLokasi s : daftarStokLokasi) baris.add(s.toCsv());
        Database.tulis("stoklokasi.csv", "idBarang;idLokasi;jumlah", baris);

        baris = new ArrayList<String>();
        for (Transaksi t : daftarTransaksi) baris.add(t.toCsv());
        Database.tulis("transaksi.csv", "id;tipe;idBarang;namaBarang;jumlah;tanggal;keterangan", baris);
    }

    // =====================================================
    //  DATA AWAL
    // =====================================================
    private void isiDataAwal() {
        // ---- 5 kategori ----
        Kategori elektronik = tambahKategori("Elektronik");
        Kategori atk = tambahKategori("Alat Tulis");
        Kategori furnitur = tambahKategori("Furnitur");
        Kategori kebersihan = tambahKategori("Perlengkapan Kebersihan");
        Kategori kertas = tambahKategori("Kertas dan Cetak");

        // ---- 6 supplier ----
        tambahSupplier("PT Maju Elektronik", "0721-111222", "Jl. Teuku Umar No. 10, Bandar Lampung", elektronik.getId());
        tambahSupplier("CV Sinar ATK", "0721-333444", "Jl. Kartini No. 25, Bandar Lampung", atk.getId());
        tambahSupplier("Toko Mebel Jaya", "0721-555666", "Jl. Antasari No. 8, Bandar Lampung", furnitur.getId());
        tambahSupplier("PT Bersih Sejahtera", "0721-777888", "Jl. Imam Bonjol No. 3, Bandar Lampung", kebersihan.getId());
        tambahSupplier("CV Kertas Nusantara", "0721-999000", "Jl. Raden Intan No. 17, Bandar Lampung", kertas.getId());
        tambahSupplier("Digital Komputindo", "0721-121314", "Jl. Z.A. Pagar Alam No. 40, Bandar Lampung", elektronik.getId());

        // ---- 6 lokasi ----
        Lokasi l1 = tambahLokasi("Gudang A", "Lantai 1, dekat pintu masuk");
        Lokasi l2 = tambahLokasi("Gudang B", "Lantai 1, bagian belakang");
        Lokasi l3 = tambahLokasi("Ruang IT", "Lantai 2");
        Lokasi l4 = tambahLokasi("Lemari ATK", "Ruang administrasi");
        Lokasi l5 = tambahLokasi("Ruang Janitor", "Lantai 1, dekat toilet");
        Lokasi l6 = tambahLokasi("Ruang Arsip", "Lantai 2, sebelah ruang rapat");

        // ---- 8 barang (baik, rusak, diperbaiki, dipinjam) + lokasinya ----
        Barang b1 = buatBarang("Laptop Lenovo ThinkPad", elektronik.getId(), 3, 0, 0, 2);
        tambahDiLokasi(b1.getId(), l1.getId(), 2);
        tambahDiLokasi(b1.getId(), l3.getId(), 1);

        Barang b2 = buatBarang("Proyektor Epson", elektronik.getId(), 1, 0, 1, 0);
        tambahDiLokasi(b2.getId(), l3.getId(), 2);

        Barang b3 = buatBarang("Pulpen Pilot (box)", atk.getId(), 20, 0, 0, 0);
        tambahDiLokasi(b3.getId(), l4.getId(), 20);

        Barang b4 = buatBarang("Stapler Max", atk.getId(), 0, 1, 0, 2);
        tambahDiLokasi(b4.getId(), l4.getId(), 1);

        Barang b5 = buatBarang("Kursi Kerja", furnitur.getId(), 10, 2, 0, 0);
        tambahDiLokasi(b5.getId(), l2.getId(), 8);
        tambahDiLokasi(b5.getId(), l1.getId(), 4);

        Barang b6 = buatBarang("Meja Rapat", furnitur.getId(), 1, 1, 0, 0);
        tambahDiLokasi(b6.getId(), l2.getId(), 2);

        Barang b7 = buatBarang("Sapu dan Pel Set", kebersihan.getId(), 5, 0, 0, 0);
        tambahDiLokasi(b7.getId(), l5.getId(), 5);

        Barang b8 = buatBarang("Kertas A4 (rim)", kertas.getId(), 40, 0, 0, 0);
        tambahDiLokasi(b8.getId(), l1.getId(), 25);
        tambahDiLokasi(b8.getId(), l6.getId(), 15);

        // ---- 8 transaksi (berbagai bulan dan tahun) ----
        catat(Transaksi.PEMBELIAN, b1, 5, LocalDate.of(2025, 11, 10), "PT Maju Elektronik");
        catat(Transaksi.PEMBELIAN, b3, 30, LocalDate.of(2025, 12, 5), "CV Sinar ATK");
        catat(Transaksi.PEMBELIAN, b8, 50, LocalDate.of(2026, 1, 15), "CV Kertas Nusantara");
        catat(Transaksi.PEMBELIAN, b5, 12, LocalDate.of(2026, 2, 20), "Toko Mebel Jaya");
        catat(Transaksi.PEMINJAMAN, b1, 2, LocalDate.of(2026, 3, 3), "Budi Santoso");
        catat(Transaksi.PEMINJAMAN, b4, 3, LocalDate.of(2026, 3, 18), "Siti Rahma");
        catat(Transaksi.PENGEMBALIAN, b4, 1, LocalDate.of(2026, 4, 2), "Siti Rahma");
        catat(Transaksi.PEMBELIAN, b7, 5, LocalDate.of(2026, 4, 25), "PT Bersih Sejahtera");
    }

    // =====================================================
    //  KATEGORI
    // =====================================================
    public Kategori tambahKategori(String nama) {
        noKategori++;
        Kategori k = new Kategori(String.format("KTG%02d", noKategori), nama);
        daftarKategori.add(k);
        simpan();
        return k;
    }

    public ArrayList<Kategori> getDaftarKategori() {
        return daftarKategori;
    }

    public Kategori cariKategori(String id) {
        for (Kategori k : daftarKategori) {
            if (k.getId().equalsIgnoreCase(id)) {
                return k;
            }
        }
        return null;
    }

    public String namaKategori(String id) {
        Kategori k = cariKategori(id);
        return (k == null) ? "-" : k.getNama();
    }

    public boolean kategoriSudahAda(String nama) {
        for (Kategori k : daftarKategori) {
            if (k.getNama().equalsIgnoreCase(nama)) {
                return true;
            }
        }
        return false;
    }

    // =====================================================
    //  SUPPLIER
    // =====================================================
    public Supplier tambahSupplier(String nama, String kontak, String alamat, String idKategori) {
        noSupplier++;
        Supplier s = new Supplier(String.format("SUP%02d", noSupplier), nama, kontak, alamat, idKategori);
        daftarSupplier.add(s);
        simpan();
        return s;
    }

    public ArrayList<Supplier> getSupplierByKategori(String idKategori) {
        ArrayList<Supplier> hasil = new ArrayList<Supplier>();
        for (Supplier s : daftarSupplier) {
            if (s.getIdKategori().equalsIgnoreCase(idKategori)) {
                hasil.add(s);
            }
        }
        return hasil;
    }

    public Supplier cariSupplier(String id) {
        for (Supplier s : daftarSupplier) {
            if (s.getId().equalsIgnoreCase(id)) {
                return s;
            }
        }
        return null;
    }

    // =====================================================
    //  LOKASI PENYIMPANAN
    // =====================================================
    public Lokasi tambahLokasi(String nama, String keterangan) {
        noLokasi++;
        Lokasi l = new Lokasi(String.format("LOK%02d", noLokasi), nama, keterangan);
        daftarLokasi.add(l);
        simpan();
        return l;
    }

    public ArrayList<Lokasi> getDaftarLokasi() {
        return daftarLokasi;
    }

    public Lokasi cariLokasi(String id) {
        for (Lokasi l : daftarLokasi) {
            if (l.getId().equalsIgnoreCase(id)) {
                return l;
            }
        }
        return null;
    }

    public String namaLokasi(String id) {
        Lokasi l = cariLokasi(id);
        return (l == null) ? "-" : l.getNama();
    }

    public boolean lokasiSudahAda(String nama) {
        for (Lokasi l : daftarLokasi) {
            if (l.getNama().equalsIgnoreCase(nama)) {
                return true;
            }
        }
        return false;
    }

    // ---------- stok per lokasi ----------
    private void tambahDiLokasi(String idBarang, String idLokasi, int jumlah) {
        for (StokLokasi s : daftarStokLokasi) {
            if (s.getIdBarang().equalsIgnoreCase(idBarang) && s.getIdLokasi().equalsIgnoreCase(idLokasi)) {
                s.tambah(jumlah);
                return;
            }
        }
        daftarStokLokasi.add(new StokLokasi(idBarang, idLokasi, jumlah));
    }

    private void kurangiDiLokasi(String idBarang, String idLokasi, int jumlah) {
        for (int i = 0; i < daftarStokLokasi.size(); i++) {
            StokLokasi s = daftarStokLokasi.get(i);
            if (s.getIdBarang().equalsIgnoreCase(idBarang) && s.getIdLokasi().equalsIgnoreCase(idLokasi)) {
                s.kurangi(jumlah);
                if (s.getJumlah() <= 0) {
                    daftarStokLokasi.remove(i);
                }
                return;
            }
        }
    }

    /** Mengurangi stok di lokasi secara otomatis (berurutan) saat barang dipinjam. */
    private void ambilOtomatis(String idBarang, int jumlah) {
        int sisa = jumlah;
        int i = 0;
        while (i < daftarStokLokasi.size() && sisa > 0) {
            StokLokasi s = daftarStokLokasi.get(i);
            if (s.getIdBarang().equalsIgnoreCase(idBarang)) {
                int ambil = Math.min(sisa, s.getJumlah());
                s.kurangi(ambil);
                sisa -= ambil;
                if (s.getJumlah() <= 0) {
                    daftarStokLokasi.remove(i);
                    continue;
                }
            }
            i++;
        }
    }

    public int jumlahDiLokasi(String idBarang, String idLokasi) {
        for (StokLokasi s : daftarStokLokasi) {
            if (s.getIdBarang().equalsIgnoreCase(idBarang) && s.getIdLokasi().equalsIgnoreCase(idLokasi)) {
                return s.getJumlah();
            }
        }
        return 0;
    }

    /** Daftar lokasi tempat satu barang disimpan. */
    public ArrayList<StokLokasi> getStokByBarang(String idBarang) {
        ArrayList<StokLokasi> hasil = new ArrayList<StokLokasi>();
        for (StokLokasi s : daftarStokLokasi) {
            if (s.getIdBarang().equalsIgnoreCase(idBarang) && s.getJumlah() > 0) {
                hasil.add(s);
            }
        }
        return hasil;
    }

    /** Daftar barang yang disimpan di satu lokasi. */
    public ArrayList<StokLokasi> getStokByLokasi(String idLokasi) {
        ArrayList<StokLokasi> hasil = new ArrayList<StokLokasi>();
        for (StokLokasi s : daftarStokLokasi) {
            if (s.getIdLokasi().equalsIgnoreCase(idLokasi) && s.getJumlah() > 0) {
                hasil.add(s);
            }
        }
        return hasil;
    }

    /** Ringkasan lokasi satu barang, contoh: "LOK01(2), LOK03(1)". */
    public String teksLokasi(String idBarang) {
        StringBuilder sb = new StringBuilder();
        for (StokLokasi s : getStokByBarang(idBarang)) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(s.getIdLokasi()).append("(").append(s.getJumlah()).append(")");
        }
        return sb.length() == 0 ? "-" : sb.toString();
    }

    /** Memindahkan sejumlah unit barang dari satu lokasi ke lokasi lain. Mengembalikan error atau null. */
    public String pindahBarang(Barang b, String dari, String ke, int jumlah) {
        if (dari.equalsIgnoreCase(ke)) {
            return "Lokasi asal dan tujuan sama.";
        }
        if (cariLokasi(ke) == null) {
            return "Lokasi tujuan tidak ditemukan.";
        }
        if (jumlah > jumlahDiLokasi(b.getId(), dari)) {
            return "Jumlah melebihi stok barang di lokasi asal (" + jumlahDiLokasi(b.getId(), dari) + " unit).";
        }
        kurangiDiLokasi(b.getId(), dari, jumlah);
        tambahDiLokasi(b.getId(), ke, jumlah);
        simpan();
        return null;
    }

    // =====================================================
    //  BARANG
    // =====================================================
    private Barang buatBarang(String nama, String idKategori, int baik, int rusak, int diperbaiki, int dipinjam) {
        noBarang++;
        Barang b = new Barang(String.format("BRG%03d", noBarang), nama, idKategori,
                baik, rusak, diperbaiki, dipinjam);
        daftarBarang.add(b);
        return b;
    }

    /** Menambah barang baru. Stok awal dianggap berkondisi baik dan dicatat sebagai pembelian awal. */
    public Barang tambahBarang(String nama, String idKategori, int jumlah, String idLokasi) {
        Barang b = buatBarang(nama, idKategori, jumlah, 0, 0, 0);
        if (jumlah > 0) {
            tambahDiLokasi(b.getId(), idLokasi, jumlah);
            catat(Transaksi.PEMBELIAN, b, jumlah, LocalDate.now(), "Stok awal");
        }
        simpan();
        return b;
    }

    public ArrayList<Barang> getDaftarBarang() {
        return daftarBarang;
    }

    public Barang cariBarangById(String id) {
        for (Barang b : daftarBarang) {
            if (b.getId().equalsIgnoreCase(id)) {
                return b;
            }
        }
        return null;
    }

    public ArrayList<Barang> cariBarangByNama(String kataKunci) {
        ArrayList<Barang> hasil = new ArrayList<Barang>();
        for (Barang b : daftarBarang) {
            if (b.getNama().toLowerCase().contains(kataKunci.toLowerCase())) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    /** Mencari barang berdasarkan nama lokasi (atau ID lokasi) tempat barang disimpan. */
    public ArrayList<Barang> cariBarangByLokasi(String kataKunci) {
        ArrayList<Barang> hasil = new ArrayList<Barang>();
        for (Barang b : daftarBarang) {
            for (StokLokasi s : getStokByBarang(b.getId())) {
                String nama = namaLokasi(s.getIdLokasi()).toLowerCase();
                if (nama.contains(kataKunci.toLowerCase())
                        || s.getIdLokasi().equalsIgnoreCase(kataKunci)) {
                    hasil.add(b);
                    break;
                }
            }
        }
        return hasil;
    }

    public ArrayList<Barang> getBarangByKategori(String idKategori) {
        ArrayList<Barang> hasil = new ArrayList<Barang>();
        for (Barang b : daftarBarang) {
            if (b.getIdKategori().equalsIgnoreCase(idKategori)) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public void ubahNama(Barang b, String namaBaru) {
        b.setNama(namaBaru);
        simpan();
    }

    public void ubahKategori(Barang b, String idKategoriBaru) {
        b.setIdKategori(idKategoriBaru);
        simpan();
    }

    /** Mengubah kondisi sejumlah unit (misal 2 unit Baik menjadi Rusak). Mengembalikan error atau null. */
    public String ubahKondisi(Barang b, String asal, String tujuan, int jumlah) {
        if (asal.equals(tujuan)) {
            return "Kondisi asal dan tujuan sama.";
        }
        if (jumlah > b.getJumlah(asal)) {
            return "Unit berkondisi " + asal + " hanya " + b.getJumlah(asal) + ".";
        }
        b.setJumlah(asal, b.getJumlah(asal) - jumlah);
        b.setJumlah(tujuan, b.getJumlah(tujuan) + jumlah);
        simpan();
        return null;
    }

    /** Menghapus barang. Mengembalikan pesan error, atau null jika berhasil. */
    public String hapusBarang(Barang b) {
        if (b.getDipinjam() > 0) {
            return "Barang tidak bisa dihapus karena masih ada " + b.getDipinjam() + " unit yang dipinjam.";
        }
        daftarBarang.remove(b);
        for (int i = daftarStokLokasi.size() - 1; i >= 0; i--) {
            if (daftarStokLokasi.get(i).getIdBarang().equalsIgnoreCase(b.getId())) {
                daftarStokLokasi.remove(i);
            }
        }
        simpan();
        return null;
    }

    // =====================================================
    //  TRANSAKSI
    // =====================================================
    private Transaksi catat(String tipe, Barang b, int jumlah, LocalDate tanggal, String keterangan) {
        noTransaksi++;
        Transaksi t = new Transaksi(String.format("TRX%03d", noTransaksi), tipe,
                b.getId(), b.getNama(), jumlah, tanggal, keterangan);
        daftarTransaksi.add(t);
        return t;
    }

    public void pembelian(Barang b, int jumlah, String namaSupplier, String idLokasi) {
        b.tambahBaik(jumlah);
        tambahDiLokasi(b.getId(), idLokasi, jumlah);
        catat(Transaksi.PEMBELIAN, b, jumlah, LocalDate.now(), namaSupplier);
        simpan();
    }

    /** Stok baik berkurang otomatis. Mengembalikan pesan error, atau null jika berhasil. */
    public String peminjaman(Barang b, int jumlah, String peminjam) {
        if (b.getBaik() == 0) {
            return "Tidak ada unit berkondisi Baik yang bisa dipinjam.";
        }
        if (jumlah > b.getBaik()) {
            return "Hanya " + b.getBaik() + " unit berkondisi Baik yang bisa dipinjam.";
        }
        b.pinjam(jumlah);
        ambilOtomatis(b.getId(), jumlah);
        catat(Transaksi.PEMINJAMAN, b, jumlah, LocalDate.now(), peminjam);
        simpan();
        return null;
    }

    /** Barang kembali ke stok baik di lokasi yang dipilih. Mengembalikan pesan error, atau null. */
    public String pengembalian(Barang b, int jumlah, String peminjam, String idLokasi) {
        if (jumlah > b.getDipinjam()) {
            return "Jumlah melebihi barang yang sedang dipinjam (" + b.getDipinjam() + " unit).";
        }
        b.kembalikan(jumlah);
        tambahDiLokasi(b.getId(), idLokasi, jumlah);
        catat(Transaksi.PENGEMBALIAN, b, jumlah, LocalDate.now(), peminjam);
        simpan();
        return null;
    }

    public ArrayList<Transaksi> getDaftarTransaksi() {
        return daftarTransaksi;
    }

    public ArrayList<Transaksi> getTransaksiBulan(int tahun, int bulan) {
        ArrayList<Transaksi> hasil = new ArrayList<Transaksi>();
        for (Transaksi t : daftarTransaksi) {
            if (t.getTanggal().getYear() == tahun && t.getTanggal().getMonthValue() == bulan) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public ArrayList<Transaksi> getTransaksiTahun(int tahun) {
        ArrayList<Transaksi> hasil = new ArrayList<Transaksi>();
        for (Transaksi t : daftarTransaksi) {
            if (t.getTanggal().getYear() == tahun) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    /** Total jumlah unit untuk tipe tertentu pada daftar transaksi. */
    public int hitungJumlah(ArrayList<Transaksi> daftar, String tipe) {
        int total = 0;
        for (Transaksi t : daftar) {
            if (t.getTipe().equals(tipe)) {
                total += t.getJumlah();
            }
        }
        return total;
    }
}