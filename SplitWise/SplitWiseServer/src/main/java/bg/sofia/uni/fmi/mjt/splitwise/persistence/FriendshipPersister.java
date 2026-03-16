package bg.sofia.uni.fmi.mjt.splitwise.persistence;

import bg.sofia.uni.fmi.mjt.splitwise.relations.Friendship;
import bg.sofia.uni.fmi.mjt.splitwise.relations.debts.Pair;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/**
 * Persister for friendship data.
 */
public class FriendshipPersister extends AbstractCsvPersister<FriendshipData> {
    private static final String HEADER = "user1,user2,debtor,creditor,amount";
    private static final int EXPECTED_PARTS = 5;
    private static final int USER1_INDEX = 0;
    private static final int USER2_INDEX = 1;
    private static final int DEBTOR_INDEX = 2;
    private static final int CREDITOR_INDEX = 3;
    private static final int AMOUNT_INDEX = 4;
    private static final String AMOUNT_FORMAT = "%.2f";

    /**
     * Constructs a friendship persister for the specified file path.
     *
     * @param filePath the path where friendship data will be persisted
     */
    public FriendshipPersister(Path filePath) {
        super(filePath);
    }

    @Override
    protected void writeHeader(BufferedWriter writer) throws IOException {
        writer.write(HEADER + CSV_NEWLINE);
    }

    @Override
    protected void writeData(FriendshipData data, BufferedWriter writer) throws IOException {
        Set<Pair<String, String>> processedPairs = new HashSet<>();

        for (User user : data.getUsers().values()) {
            writeFriendshipsForUser(user, data, writer, processedPairs);
        }
    }

    /**
     * Writes all friendships for a user to the CSV file.
     *
     * @param user           the user whose friendships to write
     * @param data           the friendship data
     * @param writer         the buffered writer
     * @param processedPairs set of already processed friendship pairs
     * @throws IOException if an I/O error occurs
     */
    private void writeFriendshipsForUser(User user, FriendshipData data,
            BufferedWriter writer,
            Set<Pair<String, String>> processedPairs) throws IOException {
        Set<User> friends = data.getFriendshipManager().getFriends(user);

        for (User friend : friends) {
            writeFriendshipIfNotProcessed(user, friend, data, writer, processedPairs);
        }
    }

    /**
     * Writes a friendship if it hasn't been processed yet.
     *
     * @param user           the first user
     * @param friend         the second user
     * @param data           the friendship data
     * @param writer         the buffered writer
     * @param processedPairs set of already processed friendship pairs
     * @throws IOException if an I/O error occurs
     */
    private void writeFriendshipIfNotProcessed(User user, User friend, FriendshipData data,
            BufferedWriter writer,
            Set<Pair<String, String>> processedPairs) throws IOException {
        Pair<String, String> pair = Pair.sorted(user.name(), friend.name(), String::compareTo);

        if (!processedPairs.contains(pair)) {
            processedPairs.add(pair);
            writeFriendshipRow(user, friend, data, writer);
        }
    }

    /**
     * Writes a single friendship row to the CSV file.
     *
     * @param user   the first user
     * @param friend the second user
     * @param data   the friendship data
     * @param writer the buffered writer
     * @throws IOException if an I/O error occurs
     */
    private void writeFriendshipRow(User user, User friend, FriendshipData data,
            BufferedWriter writer) throws IOException {
        Friendship friendship = data.getFriendshipManager().getFriendship(user, friend);

        if (friendship != null) {
            double debt = friendship.getDebt(friend, user);

            if (hasDebt(debt)) {
                writeFriendshipWithDebt(user, friend, debt, writer);
            } else {
                writeFriendshipWithoutDebt(user, friend, writer);
            }
        }
    }

    /**
     * Checks if a debt amount is significant enough to record.
     *
     * @param debt the debt amount
     * @return true if the debt exceeds the threshold
     */
    private boolean hasDebt(double debt) {
        return Math.abs(debt) > DEBT_THRESHOLD;
    }

    /**
     * Writes a friendship row with debt information.
     *
     * @param user   the first user
     * @param friend the second user
     * @param debt   the debt amount
     * @param writer the buffered writer
     * @throws IOException if an I/O error occurs
     */
    private void writeFriendshipWithDebt(User user, User friend, double debt,
            BufferedWriter writer) throws IOException {
        String debtor = debt > 0 ? friend.name() : user.name();
        String creditor = debt > 0 ? user.name() : friend.name();
        double amount = Math.abs(debt);

        writer.write(String.format("%s,%s,%s,%s," + AMOUNT_FORMAT + "%s",
                escapeCsv(user.name()),
                escapeCsv(friend.name()),
                escapeCsv(debtor),
                escapeCsv(creditor),
                amount,
                CSV_NEWLINE));
    }

    /**
     * Writes a friendship row without debt information.
     *
     * @param user   the first user
     * @param friend the second user
     * @param writer the buffered writer
     * @throws IOException if an I/O error occurs
     */
    private void writeFriendshipWithoutDebt(User user, User friend,
            BufferedWriter writer) throws IOException {
        writer.write(String.format("%s,%s,,,\n",
                escapeCsv(user.name()),
                escapeCsv(friend.name())));
    }

    @Override
    protected void loadFromFile(FriendshipData data, Path path) throws IOException {
        try (BufferedReader reader = createReader(path)) {
            skipHeader(reader);
            loadAllFriendships(data, reader);
        }
    }

    /**
     * Loads all friendships from the CSV reader.
     *
     * @param data   the friendship data to populate
     * @param reader the buffered reader
     * @throws IOException if an I/O error occurs
     */
    private void loadAllFriendships(FriendshipData data, BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            loadFriendshipFromLine(data, line);
        }
    }

    /**
     * Loads a friendship from a single CSV line.
     *
     * @param data the friendship data to populate
     * @param line the CSV line to parse
     */
    private void loadFriendshipFromLine(FriendshipData data, String line) {
        String[] parts = line.split(CSV_DELIMITER, EXPECTED_PARTS);

        if (parts.length >= 2) {
            loadFriendship(data, parts);
        }
    }

    /**
     * Loads a friendship from parsed CSV parts.
     *
     * @param data  the friendship data to populate
     * @param parts the parsed CSV parts
     */
    private void loadFriendship(FriendshipData data, String[] parts) {
        User user1 = data.getUsers().get(unescapeCsv(parts[USER1_INDEX]));
        User user2 = data.getUsers().get(unescapeCsv(parts[USER2_INDEX]));

        if (user1 != null && user2 != null) {
            data.getFriendshipManager().addFriendship(user1, user2);
            loadDebtIfExists(data, parts, user1, user2);
        }
    }

    /**
     * Loads debt information if it exists in the CSV parts.
     *
     * @param data  the friendship data
     * @param parts the parsed CSV parts
     * @param user1 the first user
     * @param user2 the second user
     */
    private void loadDebtIfExists(FriendshipData data, String[] parts, User user1, User user2) {
        if (hasDebtData(parts)) {
            loadDebt(data, parts, user1, user2);
        }
    }

    /**
     * Checks if the CSV parts contain debt data.
     *
     * @param parts the parsed CSV parts
     * @return true if debt data is present
     */
    private boolean hasDebtData(String[] parts) {
        return parts.length == EXPECTED_PARTS &&
                !parts[DEBTOR_INDEX].isEmpty() &&
                !parts[CREDITOR_INDEX].isEmpty() &&
                !parts[AMOUNT_INDEX].isEmpty();
    }

    /**
     * Loads debt information from CSV parts into the friendship.
     *
     * @param data  the friendship data
     * @param parts the parsed CSV parts
     * @param user1 the first user
     * @param user2 the second user
     */
    private void loadDebt(FriendshipData data, String[] parts, User user1, User user2) {
        User debtor = data.getUsers().get(unescapeCsv(parts[DEBTOR_INDEX]));
        User creditor = data.getUsers().get(unescapeCsv(parts[CREDITOR_INDEX]));
        double amount = Double.parseDouble(parts[AMOUNT_INDEX]);

        if (debtor != null && creditor != null) {
            Friendship friendship = data.getFriendshipManager().getFriendship(user1, user2);
            if (friendship != null) {
                friendship.addDebt(debtor, creditor, amount);
            }
        }
    }
}


