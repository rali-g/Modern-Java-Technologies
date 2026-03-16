package bg.sofia.uni.fmi.mjt.space.algorithm;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.space.exception.CipherException;

class RijndaelTest {
    private Rijndael rijndael;
    private SecretKey secretKey;

    @BeforeEach
    void setUp() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(128);
        secretKey = keyGenerator.generateKey();
        rijndael = new Rijndael(secretKey);
    }

    @Test
    void testRijndaelThrowsExceptionWhenKeyIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Rijndael(null);
        }, "Should throw IllegalArgumentException when secret key is null");
    }

    @Test
    void testEncryptSuccessfully() throws CipherException {
        String plainText = "Hello, World!";
        InputStream inputStream = new ByteArrayInputStream(plainText.getBytes());
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        rijndael.encrypt(inputStream, outputStream);

        byte[] encryptedData = outputStream.toByteArray();
        assertTrue(encryptedData.length > 0, "Encrypted data should not be empty");
    }

    @Test
    void testDecryptSuccessfully() throws CipherException {
        String plainText = "Hello, World!";

        InputStream inputStream = new ByteArrayInputStream(plainText.getBytes());
        ByteArrayOutputStream encryptedOutputStream = new ByteArrayOutputStream();
        rijndael.encrypt(inputStream, encryptedOutputStream);

        InputStream encryptedInputStream = new ByteArrayInputStream(encryptedOutputStream.toByteArray());
        ByteArrayOutputStream decryptedOutputStream = new ByteArrayOutputStream();
        rijndael.decrypt(encryptedInputStream, decryptedOutputStream);

        byte[] decryptedData = decryptedOutputStream.toByteArray();
        assertTrue(decryptedData.length > 0, "Decrypted data should not be empty");
    }

    @Test
    void testEncryptThrowsCipherExceptionWhenInputStreamFails() throws IOException {
        InputStream mockInputStream = mock(InputStream.class);
        OutputStream outputStream = new ByteArrayOutputStream();

        IOException ioException = new IOException("Read error");
        when(mockInputStream.read(any(byte[].class))).thenThrow(ioException);

        assertThrows(CipherException.class, () -> {
            rijndael.encrypt(mockInputStream, outputStream);
        }, "Should throw CipherException when InputStream fails");
    }

    @Test
    void testDecryptThrowsCipherExceptionWhenInputStreamFails() throws IOException {
        InputStream mockInputStream = mock(InputStream.class);
        OutputStream outputStream = new ByteArrayOutputStream();

        IOException ioException = new IOException("Read error");
        when(mockInputStream.read(any(byte[].class))).thenThrow(ioException);

        assertThrows(CipherException.class, () -> {
            rijndael.decrypt(mockInputStream, outputStream);
        }, "Should throw CipherException when InputStream fails");
    }
}