package bg.sofia.uni.fmi.mjt.splitwise.persistence;

import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Map;

/**
 * Persister for user data.
 */
public class UserPersister extends AbstractCsvPersister<Map<String, User>> {
    private static final String HEADER = "username,passwordHash,salt";
    private static final int EXPECTED_PARTS = 3;
    private static final int USERNAME_INDEX = 0;
    private static final int PASSWORD_HASH_INDEX = 1;
    private static final int SALT_INDEX = 2;

    /**
     * Constructs a user persister for the specified file path.
     *
     * @param filePath the path where user data will be persisted
     */
    public UserPersister(Path filePath) {
        super(filePath);
    }

    @Override
    protected void writeHeader(BufferedWriter writer) throws IOException {
        writer.write(HEADER + CSV_NEWLINE);
    }

    @Override
    protected void writeData(Map<String, User> users, BufferedWriter writer) throws IOException {
        for (User user : users.values()) {
            writeUserRow(user, writer);
        }
    }

    /**
     * Writes a single user row to the CSV file.
     *
     * @param user   the user to write
     * @param writer the buffered writer
     * @throws IOException if an I/O error occurs
     */
    private void writeUserRow(User user, BufferedWriter writer) throws IOException {
        String passwordHashB64 = encodeBase64(user.passwordHash());
        String saltB64 = encodeBase64(user.salt());

        writer.write(String.format("%s,%s,%s%s",
                escapeCsv(user.name()),
                passwordHashB64,
                saltB64,
                CSV_NEWLINE));
    }

    /**
     * Encodes byte array to Base64 string.
     *
     * @param data the byte array to encode
     * @return the Base64 encoded string
     */
    private String encodeBase64(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }

    @Override
    protected void loadFromFile(Map<String, User> users, Path path) throws IOException {
        try (BufferedReader reader = createReader(path)) {
            skipHeader(reader);
            loadAllUsers(users, reader);
        }
    }

    /**
     * Loads all users from the CSV reader.
     *
     * @param users  the users map to populate
     * @param reader the buffered reader
     * @throws IOException if an I/O error occurs
     */
    private void loadAllUsers(Map<String, User> users, BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            loadUserFromLine(users, line);
        }
    }

    /**
     * Loads a user from a single CSV line.
     *
     * @param users the users map to populate
     * @param line  the CSV line to parse
     */
    private void loadUserFromLine(Map<String, User> users, String line) {
        String[] parts = line.split(CSV_DELIMITER, EXPECTED_PARTS);
        if (parts.length == EXPECTED_PARTS) {
            User user = parseUser(parts);
            users.put(user.name(), user);
        }
    }

    /**
     * Parses a user from CSV parts.
     *
     * @param parts the parsed CSV parts
     * @return the parsed user
     */
    private User parseUser(String[] parts) {
        String username = unescapeCsv(parts[USERNAME_INDEX]);
        byte[] passwordHash = decodeBase64(parts[PASSWORD_HASH_INDEX]);
        byte[] salt = decodeBase64(parts[SALT_INDEX]);
        return new User(username, passwordHash, salt);
    }

    /**
     * Decodes Base64 string to byte array.
     *
     * @param encoded the Base64 encoded string
     * @return the decoded byte array
     */
    private byte[] decodeBase64(String encoded) {
        return Base64.getDecoder().decode(encoded);
    }
}

