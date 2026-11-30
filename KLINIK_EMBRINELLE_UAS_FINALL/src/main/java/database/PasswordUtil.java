package main.java.database;

import org.mindrot.jbcrypt.BCrypt;

import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

public final class PasswordUtil {
    // tingkat kekuatan hash BCrypt (makin besar makin aman, tapi prosesnya makin lama)
    private static final int WORK_FACTOR = 12;
    // penanda format password lama dari versi aplikasi sebelumnya
    private static final String LEGACY_PBKDF2_PREFIX = "pbkdf2";

    private PasswordUtil() { }

    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password tidak boleh null.");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(WORK_FACTOR));
    }

    // memeriksa password BCrypt
    public static boolean verify(String password, String storedValue) {
        // kalau salah satunya kosong, anggap password tidak cocok
        if (password == null || storedValue == null) return false;

        // password tersimpan sudah berupa hash BCrypt
        if (isBcryptHash(storedValue)) {
            try {
                return BCrypt.checkpw(password, storedValue);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        // password tersimpan masih berformat yg lama
        if (storedValue.startsWith(LEGACY_PBKDF2_PREFIX + "$")) {
            return verifyLegacyPbkdf2(password, storedValue);
        }

        // Kompatibilitas untuk akun yang masih menyimpan password plaintext.
        return password.equals(storedValue) || password.equals(storedValue.trim());
    }

    // True hanya untuk hash BCrypt yang digunakan oleh versi ini
    public static boolean isHashed(String value) {
        return isBcryptHash(value);
    }

    // mengubah password jadi hash hanya kalau belum berbentuk hash (nilai kosong atau yg sudah hash dibiarkan)
    public static String hashIfNeeded(String value) {
        if (value == null || value.isEmpty() || isBcryptHash(value)
                || value.startsWith(LEGACY_PBKDF2_PREFIX + "$")) return value;
        return hash(value);
    }

    // memeriksa apakah teks berformat hash BCrypt 
    private static boolean isBcryptHash(String value) {
        return value != null && (value.startsWith("$2a$")
                || value.startsWith("$2b$") || value.startsWith("$2y$"));
    }

    private static boolean verifyLegacyPbkdf2(String password, String storedValue) {
        try {
            String[] parts = storedValue.split("\\$", -1);
            if (parts.length != 4 || !LEGACY_PBKDF2_PREFIX.equals(parts[0])) return false;
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, expected.length * 8);
            byte[] actual;
            try {
                actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
            } finally {
                spec.clearPassword();
            }
            if (actual.length != expected.length) return false;
            int difference = 0;
            for (int i = 0; i < actual.length; i++) difference |= actual[i] ^ expected[i];
            return difference == 0;
        } catch (IllegalArgumentException | NoSuchAlgorithmException | InvalidKeySpecException e) {
            return false;
        }
    }
}