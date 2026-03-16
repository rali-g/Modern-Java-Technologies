package bg.sofia.uni.fmi.mjt.splitwise.user;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordHasher {
    private static final String UNEXPECTED_ERROR_MESSAGE = "Unexpected internal error";
    private static final String ALGORITHM = "SHA-512";

    public byte[] hash(String password, byte[] salt) {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance(ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(UNEXPECTED_ERROR_MESSAGE, e);
        }
        md.update(salt);
        return md.digest(password.getBytes(StandardCharsets.UTF_8));
    }
}
