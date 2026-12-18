import java.util.ArrayList;

/**
 * Kelas utama berisi semua menu. Jalankan method main() (klik kanan kelas ini di BlueJ).
 *
 * Aturan umum:
 *  - Di setiap menu, pilihan 0 = Kembali ke menu sebelumnya.
 *  - Di setiap kolom isian, ketik B = batalkan aksi.
 */
public class MenuUtama {
    private Inventaris inv;
    private static final int LEBAR = 116;

    private static final String[] NAMA_BULAN = {
        "", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    public MenuUtama() {
        inv = new Inventaris();
    }

    public static void main(String[] args) {
        new MenuUtama().jalankan();
    }

    // =====================================================
    //  MENU UTAMA
    // =====================================================
    public void jalankan() {
        boolean jalan = true;
        while (jalan) {
            judul("SISTEM INVENTARIS BARANG KANTOR");
            notifikasiRingkas();
            System.out.println(" 1. Lihat Barang");
            System.out.println(" 2. Cari Barang");
            System.out.println(" 3. Lokasi Penyimpanan (lihat barang per lokasi, pindah barang)");
            System.out.println(" 4. Kelola Barang (tambah, edit, hapus)");
            System.out.println(" 5. Stok Barang dan Notifikasi");
            System.out.println(" 6. Transaksi (pembelian, peminjaman, pengembalian)");
            System.out.println(" 7. Daftar Supplier");
            System.out.println(" 8. Laporan (bulanan / tahunan)");
            System.out.println(" 0. Keluar");
            garis();
            int p = Input.pilihan();
            try {
                switch (p) {
                    case 1: menuLihat(); break;
                    case 2: menuCari(); break;
                    case 3: menuLokasi(); break;
                    case 4: menuKelola(); break;
                    case 5: menuStok(); break;
                    case 6: menuTransaksi(); break;
                    case 7: menuSupplier(); break;
                    case 8: menuLaporan(); break;
                    case 0:
                        if (Input.konfirmasi("Yakin ingin keluar?")) {
                            jalan = false;
                            inv.simpan();
                            System.out.println("\nData tersimpan. Terima kasih, program selesai.");
                        }
                        break;
                    default: pilihanSalah();
                }
            } catch (BatalException e) {
                System.out.println("\n>> Aksi dibatalkan.");
            }
        }
    }

    // =====================================================
    //  1. LIHAT BARANG
    // =====================================================
    private void menuLihat() {
        boolean kembali = false;
        while (!kembali) {
            judul("LIHAT BARANG");
            System.out.println(" 1. Semua barang");
            System.out.println(" 2. Barang per kategori");
            System.out.println(" 3. Ringkasan jumlah barang per kategori");
            System.out.println(" 0. Kembali");
            garis();
            int p = Input.pilihan();
            try {
                switch (p) {
                    case 1:
                        judul("SEMUA BARANG");
                        cetakTabelBarang(inv.getDaftarBarang());
                        Input.enter();
                        break;
                    case 2: {
                        Kategori k = pilihKategori();
                        judul("BARANG KATEGORI: " + k.getNama().toUpperCase());
                        cetakTabelBarang(inv.getBarangByKategori(k.getId()));
                        Input.enter();
                        break;
                    }
                    case 3:
                        ringkasanKategori();
                        Input.enter();
                        break;
                    case 0: kembali = true; break;
                    default: pilihanSalah();
                }
            } catch (BatalException e) {
                System.out.println("\n>> Aksi dibatalkan.");
            }
        }
    }

    private void ringkasanKategori() {
        judul("RINGKASAN PER KATEGORI");
        System.out.printf("%-8s %-26s %12s %12s%n", "ID", "Kategori", "Jenis Barang", "Total Unit");
        garis();
        for (Kategori k : inv.getDaftarKategori()) {
            ArrayList<Barang> list = inv.getBarangByKategori(k.getId());
            int unit = 0;
            for (Barang b : list) {
                unit += b.getTotal();
            }
            System.out.printf("%-8s %-26s %12d %12d%n", k.getId(), k.getNama(), list.size(), unit);
        }
    }

    // =====================================================
    //  2. CARI BARANG
    // =====================================================
    private void menuCari() {
        boolean kembali = false;
        while (!kembali) {
            judul("CARI BARANG");
            System.out.println(" 1. Cari berdasarkan nama");
            System.out.println(" 2. Cari berdasarkan ID");
            System.out.println(" 3. Cari berdasarkan lokasi penyimpanan (nama atau ID lokasi)");
            System.out.println(" 0. Kembali");
            garis();
            int p = Input.pilihan();
            try {
                switch (p) {
                    case 1: {
                        String kata = Input.teks("Masukkan nama barang");
                        tampilHasilCari(inv.cariBarangByNama(kata));
                        break;
                    }
                    case 2: {
                        String id = Input.teks("Masukkan ID barang");
                        ArrayList<Barang> hasil = new ArrayList<Barang>();
                        Barang b = inv.cariBarangById(id);
                        if (b != null) {
                            hasil.add(b);
                        }
                        tampilHasilCari(hasil);
                        break;
                    }
                    case 3: {
                        String kata = Input.teks("Masukkan nama atau ID lokasi");
                        tampilHasilCari(inv.cariBarangByLokasi(kata));
                        break;
                    }
                    case 0: kembali = true; break;
                    default: pilihanSalah();
                }
            } catch (BatalException e) {
                System.out.println("\n>> Aksi dibatalkan.");
            }
        }
    }

    private void tampilHasilCari(ArrayList<Barang> hasil) {
        judul("HASIL PENCARIAN");
        if (hasil.isEmpty()) {
            System.out.println("Barang tidak ditemukan.");
        } else {
            cetakTabelBarang(hasil);
        }
        Input.enter();
    }

    // =====================================================
    //  3. LOKASI PENYIMPANAN
    // =====================================================
    private void menuLokasi() {
        boolean kembali = false;
        while (!kembali) {
            judul("LOKASI PENYIMPANAN");
            System.out.println(" 1. Lihat daftar lokasi");
            System.out.println(" 2. Lihat barang berdasarkan lokasi (masukkan ID lokasi)");
            System.out.println(" 3. Tambah lokasi baru");
            System.out.println(" 4. Pindahkan barang ke lokasi lain");
            System.out.println(" 0. Kembali");
            garis();
            int p = Input.pilihan();
            try {
                switch (p) {
                    case 1:
                        lihatDaftarLokasi();
                        Input.enter();
                        break;
                    case 2: lihatBarangDiLokasi(); break;
                    case 3: tambahLokasi(); break;
                    case 4: pindahBarang(null); break;
                    case 0: kembali = true; break;
                    default: pilihanSalah();
                }
            } catch (BatalException e) {
                System.out.println("\n>> Aksi dibatalkan.");
            }
        }
    }

    private void lihatDaftarLokasi() {
        judul("DAFTAR LOKASI PENYIMPANAN");
        System.out.printf("%-8s %-18s %-34s %8s %8s%n", "ID", "Nama Lokasi", "Keterangan", "Jenis", "Unit");
        garis();
        for (Lokasi l : inv.getDaftarLokasi()) {
            ArrayList<StokLokasi> isi = inv.getStokByLokasi(l.getId());
            int unit = 0;
            for (StokLokasi s : isi) {
                unit += s.getJumlah();
            }
            System.out.printf("%-8s %-18s %-34s %8d %8d%n",
                    l.getId(), potong(l.getNama(), 18), potong(l.getKeterangan(), 34), isi.size(), unit);
        }
    }

    private void lihatBarangDiLokasi() {
        Lokasi l = pilihLokasi("Masukkan ID lokasi");
        judul("BARANG DI LOKASI: " + l.getNama().toUpperCase() + " (" + l.getId() + ")");
        System.out.println("Keterangan: " + l.getKeterangan());
        System.out.println();
        ArrayList<StokLokasi> isi = inv.getStokByLokasi(l.getId());
        if (isi.isEmpty()) {
            System.out.println("(belum ada barang di lokasi ini)");
        } else {
            System.out.printf("%-8s %-26s %-20s %14s %12s%n",
                    "ID", "Nama Barang", "Kategori", "Di lokasi ini", "Stok baik");
            garis();
            int total = 0;
            for (StokLokasi s : isi) {
                Barang b = inv.cariBarangById(s.getIdBarang());
                if (b == null) {
                    continue;
                }
                System.out.printf("%-8s %-26s %-20s %14d %12d%n",
                        b.getId(), potong(b.getNama(), 26), potong(inv.namaKategori(b.getIdKategori()), 20),
                        s.getJumlah(), b.getBaik());
                total += s.getJumlah();
            }
            garis();
            System.out.println("Total unit di lokasi ini: " + total);
        }
        Input.enter();
    }

    private void tambahLokasi() {
        judul("TAMBAH LOKASI BARU");
        String nama = Input.teks("Nama lokasi");
        if (inv.lokasiSudahAda(nama)) {
            System.out.println("\n[!] Lokasi \"" + nama + "\" sudah ada.");
        } else {
            String ket = Input.teks("Keterangan lokasi");
            Lokasi l = inv.tambahLokasi(nama, ket);
            System.out.println("\n[OK] Lokasi berhasil ditambahkan dengan ID " + l.getId());
        }
        Input.enter();
    }

    /** Memindahkan barang antar lokasi. Jika b == null, barang dipilih dulu. */
    private void pindahBarang(Barang b) {
        if (b == null) {
            judul("PINDAHKAN BARANG KE LOKASI LAIN");
            cetakTabelBarang(inv.getDaftarBarang());
            b = pilihBarang("\nMasukkan ID barang yang dipindahkan");
        }
        ArrayList<StokLokasi> tersebar = inv.getStokByBarang(b.getId());
        if (tersebar.isEmpty()) {
            System.out.println("\n[!] Barang ini tidak punya stok di tempat penyimpanan.");
            Input.enter();
            return;
        }
        System.out.println("\nSaat ini " + b.getNama() + " ada di:");
        for (StokLokasi s : tersebar) {
            System.out.println("   " + s.getIdLokasi() + " " + inv.namaLokasi(s.getIdLokasi())
                    + " : " + s.getJumlah() + " unit");
        }
        String dari;
        while (true) {
            dari = pilihLokasi("Pindah DARI lokasi (ID)").getId();
            if (inv.jumlahDiLokasi(b.getId(), dari) > 0) {
                break;
            }
            System.out.println("   Barang ini tidak ada di lokasi tersebut.");
        }
        String ke = pilihLokasi("Pindah KE lokasi (ID)").getId();
        int maks = inv.jumlahDiLokasi(b.getId(), dari);
        int jumlah = Input.angka("Jumlah unit yang dipindahkan (maks " + maks + ")", 1, maks);

        String error = inv.pindahBarang(b, dari, ke, jumlah);
        if (error == null) {
            System.out.println("\n[OK] " + jumlah + " unit " + b.getNama() + " dipindahkan dari "
                    + inv.namaLokasi(dari) + " ke " + inv.namaLokasi(ke) + ".");
        } else {
            System.out.println("\n[!] " + error);
        }
        Input.enter();
    }

    // =====================================================
    //  4. KELOLA BARANG
    // =====================================================
    private void menuKelola() {
        boolean kembali = false;
        while (!kembali) {
            judul("KELOLA BARANG");
            System.out.println(" 1. Tambah barang");
            System.out.println(" 2. Tambah kategori barang");
            System.out.println(" 3. Edit data barang");
            System.out.println(" 4. Hapus barang");
            System.out.println(" 0. Kembali");
            garis();
            int p = Input.pilihan();
            try {
                switch (p) {
                    case 1: tambahBarang(); break;
                    case 2: tambahKategori(); break;
                    case 3: editBarang(); break;
                    case 4: hapusBarang(); break;
                    case 0: kembali = true; break;
                    default: pilihanSalah();
                }
            } catch (BatalException e) {
                System.out.println("\n>> Aksi dibatalkan.");
            }
        }
    }

    private void tambahBarang() {
        judul("TAMBAH BARANG");
        Kategori k = pilihKategori();
        String nama = Input.teks("Nama barang");
        int jumlah = Input.angka("Jumlah stok awal (kondisi baik)", 0, 100000);
        String idLokasi = null;
        if (jumlah > 0) {
            idLokasi = pilihLokasi("Disimpan di lokasi (ID)").getId();
        }
        Barang b = inv.tambahBarang(nama, k.getId(), jumlah, idLokasi);
        System.out.println("\n[OK] Barang berhasil ditambahkan dengan ID " + b.getId());
        notifikasiStok(b);
        Input.enter();
    }

    private void tambahKategori() {
        judul("TAMBAH KATEGORI BARANG");
        String nama = Input.teks("Nama kategori baru");
        if (inv.kategoriSudahAda(nama)) {
            System.out.println("\n[!] Kategori \"" + nama + "\" sudah ada.");
        } else {
            Kategori k = inv.tambahKategori(nama);
            System.out.println("\n[OK] Kategori berhasil ditambahkan dengan ID " + k.getId());
        }
        Input.enter();
    }

    private void editBarang() {
        judul("EDIT DATA BARANG");
        cetakTabelBarang(inv.getDaftarBarang());
        Barang b = pilihBarang("\nMasukkan ID barang yang akan diedit");

        boolean selesai = false;
        while (!selesai) {
            judul("EDIT BARANG: " + b.getId());
            cetakDetailBarang(b);
            System.out.println();
            System.out.println(" 1. Ubah nama");
            System.out.println(" 2. Ubah kategori");
            System.out.println(" 3. Ubah kondisi sejumlah unit (Baik / Rusak / Diperbaiki)");
            System.out.println(" 4. Pindahkan sebagian/seluruh unit ke lokasi lain");
            System.out.println(" 0. Kembali");
            garis();
            int p = Input.pilihan();
            try {
                switch (p) {
                    case 1:
                        inv.ubahNama(b, Input.teks("Nama baru"));
                        System.out.println("[OK] Nama diubah.");
                        break;
                    case 2:
                        inv.ubahKategori(b, pilihKategori().getId());
                        System.out.println("[OK] Kategori diubah.");
                        break;
                    case 3: ubahKondisi(b); break;
                    case 4: pindahBarang(b); break;
                    case 0: selesai = true; break;
                    default: pilihanSalah();
                }
            } catch (BatalException e) {
                System.out.println("\n>> Aksi dibatalkan.");
            }
        }
    }

    /** Mengubah kondisi hanya untuk sejumlah unit yang ditentukan, bukan seluruh barang. */
    private void ubahKondisi(Barang b) {
        String asal = pilihKondisi("Kondisi ASAL (unit yang akan diubah)");
        int tersedia = b.getJumlah(asal);
        if (tersedia == 0) {
            System.out.println("[!] Tidak ada unit berkondisi " + asal + ".");
            return;
        }
        String tujuan = pilihKondisi("Kondisi TUJUAN");
        int jumlah = Input.angka("Jumlah unit yang diubah (maks " + tersedia + ")", 1, tersedia);

        String error = inv.ubahKondisi(b, asal, tujuan, jumlah);
        if (error == null) {
            System.out.println("[OK] " + jumlah + " unit diubah dari " + asal + " menjadi " + tujuan + ".");
            notifikasiStok(b);
        } else {
            System.out.println("[!] " + error);
        }
    }

    private void hapusBarang() {
        judul("HAPUS BARANG");
        cetakTabelBarang(inv.getDaftarBarang());
        Barang b = pilihBarang("\nMasukkan ID barang yang akan dihapus");
        System.out.println("\nBarang: " + b.getNama() + " (" + b.getId() + ")");
        if (Input.konfirmasi("Yakin ingin menghapus barang ini?")) {
            String error = inv.hapusBarang(b);
            if (error == null) {
                System.out.println("[OK] Barang berhasil dihapus.");
            } else {
                System.out.println("[!] " + error);
            }
        } else {
            System.out.println(">> Penghapusan dibatalkan.");
        }
        Input.enter();
    }

    // =====================================================
    //  5. STOK DAN NOTIFIKASI
    // =====================================================
    private void menuStok() {
        boolean kembali = false;
        while (!kembali) {
            judul("STOK BARANG DAN NOTIFIKASI");
            System.out.println(" 1. Lihat stok semua barang");
            System.out.println(" 2. Lihat notifikasi stok");
            System.out.println(" 0. Kembali");
            garis();
            int p = Input.pilihan();
            switch (p) {
                case 1: lihatStok(); break;
                case 2: lihatNotifikasi(); break;
                case 0: kembali = true; break;
                default: pilihanSalah();
            }
        }
    }

    private void lihatStok() {
        judul("STOK BARANG");
        System.out.printf("%-8s %-26s %9s %7s %11s %9s %7s%n",
                "ID", "Nama Barang", "Tersedia", "Rusak", "Diperbaiki", "Dipinjam", "Total");
        garis();
        int tBaik = 0, tRusak = 0, tPerb = 0, tPinjam = 0;
        for (Barang b : inv.getDaftarBarang()) {
            System.out.printf("%-8s %-26s %9d %7d %11d %9d %7d%n",
                    b.getId(), potong(b.getNama(), 26), b.getBaik(), b.getRusak(),
                    b.getDiperbaiki(), b.getDipinjam(), b.getTotal());
            tBaik += b.getBaik();
            tRusak += b.getRusak();
            tPerb += b.getDiperbaiki();
            tPinjam += b.getDipinjam();
        }
        garis();
        System.out.printf("%-35s %9d %7d %11d %9d %7d%n", "TOTAL SELURUH BARANG",
                tBaik, tRusak, tPerb, tPinjam, tBaik + tRusak + tPerb + tPinjam);
        Input.enter();
    }

    private void lihatNotifikasi() {
        judul("NOTIFIKASI STOK");
        for (Barang b : inv.getDaftarBarang()) {
            notifikasiStok(b);
        }
        Input.enter();
    }

    /** Notifikasi satu barang: stok baik >= 1 = tersedia, stok baik 0 = habis. */
    private void notifikasiStok(Barang b) {
        if (b.getBaik() >= 1) {
            System.out.println("[NOTIFIKASI] " + b.getNama() + " (" + b.getId() + ") tersedia, stok: " + b.getBaik());
        } else {
            System.out.println("[PERINGATAN] " + b.getNama() + " (" + b.getId() + ") stok HABIS.");
        }
    }

    /** Ringkasan singkat yang tampil di menu utama. */
    private void notifikasiRingkas() {
        int tersedia = 0;
        ArrayList<String> habis = new ArrayList<String>();
        for (Barang b : inv.getDaftarBarang()) {
            if (b.getBaik() >= 1) {
                tersedia++;
            } else {
                habis.add(b.getNama());
            }
        }
        System.out.println("Notifikasi: " + tersedia + " jenis barang tersedia (stok >= 1), "
                + habis.size() + " jenis barang habis.");
        if (!habis.isEmpty()) {
            System.out.println("Stok habis: " + String.join(", ", habis));
        }
        garis();
    }

    // =====================================================
    //  6. TRANSAKSI
    // =====================================================
    private void menuTransaksi() {
        boolean kembali = false;
        while (!kembali) {
            judul("TRANSAKSI BARANG");
            System.out.println(" 1. Pembelian barang (barang masuk)");
            System.out.println(" 2. Peminjaman barang (barang keluar)");
            System.out.println(" 3. Pengembalian barang (barang masuk)");
            System.out.println(" 4. Total barang masuk dan keluar");
            System.out.println(" 5. Riwayat semua transaksi");
            System.out.println(" 0. Kembali");
            garis();
            int p = Input.pilihan();
            try {
                switch (p) {
                    case 1: transaksiPembelian(); break;
                    case 2: transaksiPeminjaman(); break;
                    case 3: transaksiPengembalian(); break;
                    case 4: totalMasukKeluar(); break;
                    case 5:
                        judul("RIWAYAT TRANSAKSI");
                        cetakTabelTransaksi(inv.getDaftarTransaksi());
                        Input.enter();
                        break;
                    case 0: kembali = true; break;
                    default: pilihanSalah();
                }
            } catch (BatalException e) {
                System.out.println("\n>> Aksi dibatalkan.");
            }
        }
    }

    private void transaksiPembelian() {
        judul("PEMBELIAN BARANG");
        cetakTabelBarang(inv.getDaftarBarang());
        System.out.println("(Untuk barang yang belum terdaftar, gunakan menu Kelola Barang > Tambah barang)");
        Barang b = pilihBarang("\nMasukkan ID barang yang dibeli");
        Supplier s = pilihSupplier(b.getIdKategori());
        int jumlah = Input.angka("Jumlah dibeli", 1, 100000);
        Lokasi l = pilihLokasi("Disimpan di lokasi (ID)");

        inv.pembelian(b, jumlah, s.getNama(), l.getId());
        System.out.println("\n[OK] Pembelian " + jumlah + " unit " + b.getNama() + " dari " + s.getNama()
                + " tercatat, disimpan di " + l.getNama() + ".");
        notifikasiStok(b);
        Input.enter();
    }

    private void transaksiPeminjaman() {
        judul("PEMINJAMAN BARANG");
        cetakTabelBarang(inv.getDaftarBarang());
        Barang b = pilihBarang("\nMasukkan ID barang yang dipinjam");
        String peminjam = Input.teks("Nama peminjam");
        int jumlah = Input.angka("Jumlah dipinjam", 1, 100000);

        String error = inv.peminjaman(b, jumlah, peminjam);
        if (error == null) {
            System.out.println("\n[OK] " + peminjam + " meminjam " + jumlah + " unit " + b.getNama() + ".");
            System.out.println("     Stok otomatis berkurang, sisa stok tersedia: " + b.getBaik() + " unit.");
            notifikasiStok(b);
        } else {
            System.out.println("\n[!] " + error);
        }
        Input.enter();
    }

    private void transaksiPengembalian() {
        judul("PENGEMBALIAN BARANG");
        ArrayList<Barang> dipinjam = new ArrayList<Barang>();
        for (Barang b : inv.getDaftarBarang()) {
            if (b.getDipinjam() > 0) {
                dipinjam.add(b);
            }
        }
        if (dipinjam.isEmpty()) {
            System.out.println("Tidak ada barang yang sedang dipinjam.");
            Input.enter();
            return;
        }
        cetakTabelBarang(dipinjam);
        Barang b = pilihBarang("\nMasukkan ID barang yang dikembalikan");
        if (b.getDipinjam() == 0) {
            System.out.println("\n[!] Barang ini tidak sedang dipinjam.");
            Input.enter();
            return;
        }
        String peminjam = Input.teks("Nama peminjam");
        int jumlah = Input.angka("Jumlah dikembalikan (maks " + b.getDipinjam() + ")", 1, b.getDipinjam());
        Lokasi l = pilihLokasi("Dikembalikan ke lokasi (ID)");

        String error = inv.pengembalian(b, jumlah, peminjam, l.getId());
        if (error == null) {
            System.out.println("\n[OK] " + peminjam + " mengembalikan " + jumlah + " unit " + b.getNama()
                    + " ke " + l.getNama() + ".");
            notifikasiStok(b);
        } else {
            System.out.println("\n[!] " + error);
        }
        Input.enter();
    }

    private void totalMasukKeluar() {
        ArrayList<Transaksi> semua = inv.getDaftarTransaksi();
        int beli = inv.hitungJumlah(semua, Transaksi.PEMBELIAN);
        int pinjam = inv.hitungJumlah(semua, Transaksi.PEMINJAMAN);
        int kembali = inv.hitungJumlah(semua, Transaksi.PENGEMBALIAN);

        judul("TOTAL BARANG MASUK DAN KELUAR");
        System.out.println("BARANG MASUK");
        System.out.printf("   Pembelian      : %6d unit%n", beli);
        System.out.printf("   Pengembalian   : %6d unit%n", kembali);
        System.out.printf("   Total masuk    : %6d unit%n", beli + kembali);
        System.out.println();
        System.out.println("BARANG KELUAR");
        System.out.printf("   Peminjaman     : %6d unit%n", pinjam);
        System.out.printf("   Total keluar   : %6d unit%n", pinjam);
        Input.enter();
    }

    // =====================================================
    //  7. SUPPLIER
    // =====================================================
    private void menuSupplier() {
        boolean kembali = false;
        while (!kembali) {
            judul("DAFTAR SUPPLIER");
            System.out.println(" 1. Lihat supplier semua kategori");
            System.out.println(" 2. Lihat supplier per kategori");
            System.out.println(" 3. Tambah supplier");
            System.out.println(" 0. Kembali");
            garis();
            int p = Input.pilihan();
            try {
                switch (p) {
                    case 1:
                        judul("SUPPLIER SEMUA KATEGORI");
                        for (Kategori k : inv.getDaftarKategori()) {
                            System.out.println("\nKategori: " + k.getNama() + " (" + k.getId() + ")");
                            cetakSupplier(inv.getSupplierByKategori(k.getId()));
                        }
                        Input.enter();
                        break;
                    case 2: {
                        Kategori k = pilihKategori();
                        judul("SUPPLIER KATEGORI: " + k.getNama().toUpperCase());
                        cetakSupplier(inv.getSupplierByKategori(k.getId()));
                        Input.enter();
                        break;
                    }
                    case 3: {
                        judul("TAMBAH SUPPLIER");
                        Kategori k = pilihKategori();
                        String nama = Input.teks("Nama supplier");
                        String kontak = Input.teks("No. telepon");
                        String alamat = Input.teks("Alamat");
                        Supplier s = inv.tambahSupplier(nama, kontak, alamat, k.getId());
                        System.out.println("\n[OK] Supplier ditambahkan dengan ID " + s.getId());
                        Input.enter();
                        break;
                    }
                    case 0: kembali = true; break;
                    default: pilihanSalah();
                }
            } catch (BatalException e) {
                System.out.println("\n>> Aksi dibatalkan.");
            }
        }
    }

    private void cetakSupplier(ArrayList<Supplier> list) {
        if (list.isEmpty()) {
            System.out.println("   (belum ada supplier)");
            return;
        }
        System.out.printf("   %-7s %-24s %-14s %s%n", "ID", "Nama Supplier", "Telepon", "Alamat");
        for (Supplier s : list) {
            System.out.printf("   %-7s %-24s %-14s %s%n", s.getId(), s.getNama(), s.getKontak(), s.getAlamat());
        }
    }

    // =====================================================
    //  8. LAPORAN
    // =====================================================
    private void menuLaporan() {
        boolean kembali = false;
        while (!kembali) {
            judul("LAPORAN");
            System.out.println(" 1. Laporan per bulan");
            System.out.println(" 2. Laporan per tahun");
            System.out.println(" 0. Kembali");
            garis();
            int p = Input.pilihan();
            try {
                switch (p) {
                    case 1: laporanBulanan(); break;
                    case 2: laporanTahunan(); break;
                    case 0: kembali = true; break;
                    default: pilihanSalah();
                }
            } catch (BatalException e) {
                System.out.println("\n>> Aksi dibatalkan.");
            }
        }
    }

    private void laporanBulanan() {
        int bulan = Input.angka("Bulan (1-12)", 1, 12);
        int tahun = Input.angka("Tahun", 2000, 2100);
        ArrayList<Transaksi> list = inv.getTransaksiBulan(tahun, bulan);

        judul("LAPORAN " + NAMA_BULAN[bulan].toUpperCase() + " " + tahun);
        cetakTabelTransaksi(list);
        cetakRingkasanLaporan(list);
        Input.enter();
    }

    private void laporanTahunan() {
        int tahun = Input.angka("Tahun", 2000, 2100);
        ArrayList<Transaksi> list = inv.getTransaksiTahun(tahun);

        judul("LAPORAN TAHUN " + tahun);
        System.out.println("Rincian per bulan:");
        System.out.printf("%-12s %10s %11s %13s %8s %8s%n",
                "Bulan", "Pembelian", "Peminjaman", "Pengembalian", "Masuk", "Keluar");
        garis();
        for (int bln = 1; bln <= 12; bln++) {
            ArrayList<Transaksi> perBulan = inv.getTransaksiBulan(tahun, bln);
            int beli = inv.hitungJumlah(perBulan, Transaksi.PEMBELIAN);
            int pinjam = inv.hitungJumlah(perBulan, Transaksi.PEMINJAMAN);
            int kembali = inv.hitungJumlah(perBulan, Transaksi.PENGEMBALIAN);
            System.out.printf("%-12s %10d %11d %13d %8d %8d%n",
                    NAMA_BULAN[bln], beli, pinjam, kembali, beli + kembali, pinjam);
        }
        System.out.println();
        System.out.println("Daftar transaksi:");
        cetakTabelTransaksi(list);
        cetakRingkasanLaporan(list);
        Input.enter();
    }

    private void cetakRingkasanLaporan(ArrayList<Transaksi> list) {
        int beli = inv.hitungJumlah(list, Transaksi.PEMBELIAN);
        int pinjam = inv.hitungJumlah(list, Transaksi.PEMINJAMAN);
        int kembali = inv.hitungJumlah(list, Transaksi.PENGEMBALIAN);
        System.out.println();
        System.out.println("RINGKASAN");
        System.out.println("   Jumlah transaksi : " + list.size());
        System.out.println("   Pembelian        : " + beli + " unit");
        System.out.println("   Peminjaman       : " + pinjam + " unit");
        System.out.println("   Pengembalian     : " + kembali + " unit");
        System.out.println("   Total masuk      : " + (beli + kembali) + " unit");
        System.out.println("   Total keluar     : " + pinjam + " unit");
    }

    // =====================================================
    //  PEMBANTU: PILIH DATA
    // =====================================================
    private Kategori pilihKategori() {
        System.out.println("\nDaftar kategori:");
        for (Kategori k : inv.getDaftarKategori()) {
            System.out.println("   " + k.getId() + "  " + k.getNama());
        }
        while (true) {
            String id = Input.teks("Masukkan ID kategori");
            Kategori k = inv.cariKategori(id);
            if (k != null) {
                return k;
            }
            System.out.println("   ID kategori tidak ditemukan.");
        }
    }

    private Lokasi pilihLokasi(String prompt) {
        System.out.println("\nDaftar lokasi:");
        for (Lokasi l : inv.getDaftarLokasi()) {
            System.out.println("   " + l.getId() + "  " + l.getNama() + " (" + l.getKeterangan() + ")");
        }
        while (true) {
            String id = Input.teks(prompt);
            Lokasi l = inv.cariLokasi(id);
            if (l != null) {
                return l;
            }
            System.out.println("   ID lokasi tidak ditemukan.");
        }
    }

    private Barang pilihBarang(String prompt) {
        while (true) {
            String id = Input.teks(prompt);
            Barang b = inv.cariBarangById(id);
            if (b != null) {
                return b;
            }
            System.out.println("   ID barang tidak ditemukan.");
        }
    }

    private Supplier pilihSupplier(String idKategori) {
        ArrayList<Supplier> list = inv.getSupplierByKategori(idKategori);
        if (list.isEmpty()) {
            System.out.println("\n(Belum ada supplier untuk kategori ini, pembelian dicatat tanpa supplier.)");
            return new Supplier("-", "Tanpa supplier", "-", "-", idKategori);
        }
        System.out.println("\nSupplier untuk kategori " + inv.namaKategori(idKategori) + ":");
        cetakSupplier(list);
        while (true) {
            String id = Input.teks("Masukkan ID supplier");
            Supplier s = inv.cariSupplier(id);
            if (s != null && s.getIdKategori().equalsIgnoreCase(idKategori)) {
                return s;
            }
            System.out.println("   ID supplier tidak sesuai.");
        }
    }

    private String pilihKondisi(String prompt) {
        System.out.println("\n" + prompt + ": 1. Baik   2. Rusak   3. Diperbaiki");
        int p = Input.angka("Pilih kondisi", 1, 3);
        if (p == 1) return Barang.BAIK;
        if (p == 2) return Barang.RUSAK;
        return Barang.DIPERBAIKI;
    }

    // =====================================================
    //  PEMBANTU: TAMPILAN
    // =====================================================
    private void cetakTabelBarang(ArrayList<Barang> list) {
        if (list.isEmpty()) {
            System.out.println("(tidak ada barang)");
            return;
        }
        System.out.printf("%-7s %-20s %-15s %6s %6s %6s %6s %-12s %-30s%n",
                "ID", "Nama Barang", "Kategori", "Baik", "Rusak", "Perbk", "Pinjam", "Status", "Lokasi (jumlah)");
        garis();
        for (Barang b : list) {
            System.out.printf("%-7s %-20s %-15s %6d %6d %6d %6d %-12s %-30s%n",
                    b.getId(), potong(b.getNama(), 20), potong(inv.namaKategori(b.getIdKategori()), 15),
                    b.getBaik(), b.getRusak(), b.getDiperbaiki(), b.getDipinjam(),
                    b.getStatus(), potong(inv.teksLokasi(b.getId()), 30));
        }
        System.out.println("Keterangan: Baik = stok tersedia, Perbk = sedang diperbaiki, Pinjam = sedang dipinjam");
    }

    private void cetakDetailBarang(Barang b) {
        System.out.println("ID         : " + b.getId());
        System.out.println("Nama       : " + b.getNama());
        System.out.println("Kategori   : " + inv.namaKategori(b.getIdKategori()));
        System.out.println("Kondisi    : Baik " + b.getBaik() + ", Rusak " + b.getRusak()
                + ", Diperbaiki " + b.getDiperbaiki() + ", Dipinjam " + b.getDipinjam()
                + " (total " + b.getTotal() + ")");
        System.out.println("Status     : " + b.getStatus());
        System.out.println("Lokasi     :");
        ArrayList<StokLokasi> tersebar = inv.getStokByBarang(b.getId());
        if (tersebar.isEmpty()) {
            System.out.println("   (tidak ada stok di tempat penyimpanan)");
        }
        for (StokLokasi s : tersebar) {
            System.out.println("   " + s.getIdLokasi() + " " + inv.namaLokasi(s.getIdLokasi())
                    + " : " + s.getJumlah() + " unit");
        }
    }

    private void cetakTabelTransaksi(ArrayList<Transaksi> list) {
        if (list.isEmpty()) {
            System.out.println("(tidak ada transaksi)");
            return;
        }
        System.out.printf("%-8s %-12s %-13s %-8s %-26s %6s  %-20s%n",
                "ID", "Tanggal", "Jenis", "ID Brg", "Nama Barang", "Jumlah", "Keterangan");
        garis();
        for (Transaksi t : list) {
            System.out.printf("%-8s %-12s %-13s %-8s %-26s %6d  %-20s%n",
                    t.getId(), t.getTanggal(), t.getTipe(), t.getIdBarang(),
                    potong(t.getNamaBarang(), 26), t.getJumlah(), potong(t.getKeterangan(), 20));
        }
    }

    private String potong(String teks, int maks) {
        if (teks.length() <= maks) {
            return teks;
        }
        return teks.substring(0, maks - 2) + "..";
    }

    private void judul(String teks) {
        System.out.println();
        System.out.println("=".repeat(LEBAR));
        System.out.println(" " + teks);
        System.out.println("=".repeat(LEBAR));
    }

    private void garis() {
        System.out.println("-".repeat(LEBAR));
    }

    private void pilihanSalah() {
        System.out.println("\n[!] Pilihan tidak valid, coba lagi.");
    }
}