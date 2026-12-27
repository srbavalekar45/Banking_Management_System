package bank.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted PBKDF2, so plain passwords are never stored. */
public final class Passwords {
    private Passwords() { }

    public static String hash(char[] password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder b = Base64.getEncoder();
        return b.encodeToString(salt) + ":" + b.encodeToString(derive(password, salt));
    }

    public static boolean verify(char[] password, String stored) {
        String[] p = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(p[0]);
        return MessageDigest.isEqual(derive(password, salt), Base64.getDecoder().decode(p[1]));
    }

    private static byte[] derive(char[] password, byte[] salt) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(password, salt, 120_000, 256)).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
