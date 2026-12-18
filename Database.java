
/**
 * Write a description of class Database here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Database sederhana berbasis file CSV (pemisah kolom titik koma ";").
 * File disimpan di folder "data" di dalam folder project BlueJ.
 */
public class Database {
    private static final String FOLDER = "data";
    public static final String SEP = ";";

    public static boolean ada(String namaFile) {
        return new File(FOLDER, namaFile).exists();
    }

    /** Membaca file CSV (baris pertama = header dilewati). */
    public static ArrayList<String[]> baca(String namaFile) {
        ArrayList<String[]> hasil = new ArrayList<String[]>();
        File f = new File(FOLDER, namaFile);
        if (!f.exists()) {
            return hasil;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String baris = br.readLine(); // header
            while ((baris = br.readLine()) != null) {
                if (baris.trim().isEmpty()) {
                    continue;
                }
                hasil.add(baris.split(SEP, -1));
            }
        } catch (IOException e) {
            System.out.println("[!] Gagal membaca " + namaFile + ": " + e.getMessage());
        }
        return hasil;
    }

    /** Menulis ulang file CSV. */
    public static void tulis(String namaFile, String header, ArrayList<String> baris) {
        File dir = new File(FOLDER);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(new File(dir, namaFile)))) {
            pw.println(header);
            for (String b : baris) {
                pw.println(b);
            }
        } catch (IOException e) {
            System.out.println("[!] Gagal menyimpan " + namaFile + ": " + e.getMessage());
        }
    }

    /** Menggabungkan kolom menjadi satu baris CSV (karakter ; dan enter diganti). */
    public static String gabung(String... kolom) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                sb.append(SEP);
            }
            sb.append(kolom[i].replace(SEP, ",").replace("\n", " ").replace("\r", " "));
        }
        return sb.toString();
    }
}