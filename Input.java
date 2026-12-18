import java.util.Scanner;

/**
 * Pembantu untuk membaca input dari keyboard.
 * Di setiap kolom isian, pengguna bisa mengetik B untuk membatalkan aksi.
 */
public class Input {
    private static final Scanner sc = new Scanner(System.in);

    /** Membaca pilihan menu (angka). Mengembalikan -1 jika bukan angka. */
    public static int pilihan() {
        System.out.print("Pilih menu: ");
        String s = sc.nextLine().trim();
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Membaca teks tidak kosong. Ketik B untuk batal. */
    public static String teks(String prompt) {
        while (true) {
            System.out.print(prompt + " (B = batal): ");
            String s = sc.nextLine().trim();
            if (s.equalsIgnoreCase("b")) {
                throw new BatalException();
            }
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("   Input tidak boleh kosong.");
        }
    }

    /** Membaca angka bulat dalam rentang min..max. Ketik B untuk batal. */
    public static int angka(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " (B = batal): ");
            String s = sc.nextLine().trim();
            if (s.equalsIgnoreCase("b")) {
                throw new BatalException();
            }
            try {
                int n = Integer.parseInt(s);
                if (n >= min && n <= max) {
                    return n;
                }
                System.out.println("   Masukkan angka " + min + " sampai " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("   Input harus berupa angka.");
            }
        }
    }

    /** Pertanyaan ya/tidak. */
    public static boolean konfirmasi(String prompt) {
        System.out.print(prompt + " (y/n): ");
        String s = sc.nextLine().trim();
        return s.equalsIgnoreCase("y");
    }

    public static void enter() {
        System.out.print("\nTekan ENTER untuk kembali...");
        sc.nextLine();
    }
}