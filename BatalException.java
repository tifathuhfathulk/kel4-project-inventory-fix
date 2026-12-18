/**
 * Dilempar ketika pengguna mengetik "B" pada input apa pun
 * untuk membatalkan aksi dan kembali ke menu sebelumnya.
 */
public class BatalException extends RuntimeException {
    public BatalException() {
        super("Aksi dibatalkan");
    }
}