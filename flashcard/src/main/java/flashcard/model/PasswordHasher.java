package flashcard.model;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Turns a password into a safe string to store, and checks a typed password
 * against it. The password itself is never stored.
 *
 * It uses PBKDF2 with a random salt: the same password gives a different
 * result for every user, and guessing passwords from a stolen file is slow. The
 * stored text looks like {@code iterations$salt$hash} (Base64), so the settings
 * needed to check it travel with it.
 */
public final class PasswordHasher {
    public static final int DEFAULT_ITERATIONS = 65_536;

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private final int iterations;
    private final SecureRandom random = new SecureRandom();

    public PasswordHasher() {
        this(DEFAULT_ITERATIONS);
    }

    /** A smaller number of iterations makes unit tests fast. Real use should keep the default. */
    public PasswordHasher(int iterations) {
        if (iterations < 1) {
            throw new IllegalArgumentException("iterations must be at least 1");
        }
        this.iterations = iterations;
    }

    /** @return text that is safe to store, for example "65536$salt$hash" */
    public String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        byte[] key = derive(password, salt, iterations);
        return iterations + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(key);
    }

    /** @return true if the typed password produces the stored text */
    public boolean matches(String password, String stored) {
        if (password == null || password.isEmpty() || stored == null) {
            return false;
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 3) {
            return false; // not text produced by hash()
        }
        try {
            int storedIterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = derive(password, salt, storedIterations);
            return MessageDigest.isEqual(expected, actual); // compares in constant time
        } catch (IllegalArgumentException e) {
            return false; // damaged text (bad number or bad Base64)
        }
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Password hashing is not available on this computer", e);
        } finally {
            spec.clearPassword();
        }
    }
}
