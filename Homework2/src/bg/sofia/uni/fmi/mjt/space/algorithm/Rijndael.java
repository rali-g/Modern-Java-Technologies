package bg.sofia.uni.fmi.mjt.space.algorithm;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import javax.crypto.Cipher;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKey;

import bg.sofia.uni.fmi.mjt.space.exception.CipherException;
import bg.sofia.uni.fmi.mjt.space.utility.ValidationUtility;

public class Rijndael implements SymmetricBlockCipher {
    private static final int END_OF_STREAM = -1;
    private static final String ENCRYPTION_ALGORITHM = "AES";
    private static final int KILOBYTE = 1024;
    private final SecretKey secretKey;

    public Rijndael(SecretKey secretKey) {
        this.secretKey = ValidationUtility.requireNonNull(secretKey, "Secret key");
    }

    @Override
    public void encrypt(InputStream inputStream, OutputStream outputStream) throws CipherException {
        Cipher cipher = initializeCipher(Cipher.ENCRYPT_MODE);

        try (var cipherOutputStream = new CipherOutputStream(outputStream, cipher)) {
            byte[] buffer = new byte[KILOBYTE];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != END_OF_STREAM) {
                cipherOutputStream.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            throw new CipherException("Error during encryption", e);
        }

    }

    @Override
    public void decrypt(InputStream inputStream, OutputStream outputStream) throws CipherException {
        Cipher cipher = initializeCipher(Cipher.DECRYPT_MODE);

        try (var cipherOutputStream = new CipherOutputStream(outputStream, cipher)) {
            byte[] buffer = new byte[KILOBYTE];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != END_OF_STREAM) {
                cipherOutputStream.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            throw new CipherException("Error during decryption", e);
        }
    }

    private Cipher initializeCipher(int mode) throws CipherException {
        try {
            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
            cipher.init(mode, secretKey);
            return cipher;
        } catch (Exception e) {
            throw new CipherException("Error initializing cipher", e);
        }
    }
}
