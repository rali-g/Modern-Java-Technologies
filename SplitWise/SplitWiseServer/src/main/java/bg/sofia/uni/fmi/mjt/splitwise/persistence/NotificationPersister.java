package bg.sofia.uni.fmi.mjt.splitwise.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * Persister for notification data.
 */
public class NotificationPersister extends AbstractCsvPersister<Map<String, String>> {
    private static final String HEADER = "username,notification";

    /**
     * Constructs a notification persister for the specified file path.
     *
     * @param filePath the path where notification data will be persisted
     */
    public NotificationPersister(Path filePath) {
        super(filePath);
    }

    @Override
    protected void writeHeader(BufferedWriter writer) throws IOException {
        writer.write(HEADER + CSV_NEWLINE);
    }

    @Override
    protected void writeData(Map<String, String> notifications, BufferedWriter writer) throws IOException {
        for (Map.Entry<String, String> entry : notifications.entrySet()) {
            writeNotificationRow(entry, writer);
        }
    }

    /**
     * Writes a single notification row to the CSV file.
     *
     * @param entry  the notification entry to write
     * @param writer the buffered writer
     * @throws IOException if an I/O error occurs
     */
    private void writeNotificationRow(Map.Entry<String, String> entry,
            BufferedWriter writer) throws IOException {
        writer.write(String.format("%s,%s%s",
                escapeCsv(entry.getKey()),
                escapeCsv(entry.getValue()),
                CSV_NEWLINE));
    }

    @Override
    protected void loadFromFile(Map<String, String> notifications, Path path) throws IOException {
        try (BufferedReader reader = createReader(path)) {
            skipHeader(reader);
            loadAllNotifications(notifications, reader);
        }
    }

    /**
     * Loads all notifications from the CSV reader.
     *
     * @param notifications the notifications map to populate
     * @param reader        the buffered reader
     * @throws IOException if an I/O error occurs
     */
    private void loadAllNotifications(Map<String, String> notifications,
            BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }
            loadNotificationFromCsvRow(notifications, reader, line);
        }
    }

    /**
     * Loads a notification from a CSV row, handling multiline quoted fields.
     *
     * @param notifications the notifications map to populate
     * @param reader        the buffered reader
     * @param firstLine     the first line of the CSV row
     * @throws IOException if an I/O error occurs
     */
    private void loadNotificationFromCsvRow(Map<String, String> notifications,
            BufferedReader reader, String firstLine) throws IOException {
        int firstComma = firstLine.indexOf(CSV_DELIMITER);

        if (firstComma <= FIRST_COLUMN) {
            return;
        }

        String username = firstLine.substring(FIRST_COLUMN, firstComma);
        String notificationPart = firstLine.substring(firstComma + 1);

        if (notificationPart.startsWith(CSV_QUOTE)) {
            String fullNotification = readQuotedField(reader, notificationPart);
            notifications.put(username, unescapeCsv(fullNotification));
        } else {
            notifications.put(username, notificationPart);
        }
    }

    /**
     * Reads a quoted CSV field that may span multiple lines.
     *
     * @param reader      the buffered reader
     * @param initialPart the initial part of the field
     * @return the complete quoted field
     * @throws IOException if an I/O error occurs
     */
    private String readQuotedField(BufferedReader reader, String initialPart) throws IOException {
        StringBuilder field = new StringBuilder(initialPart);

        if (isQuotedFieldComplete(field.toString())) {
            return field.toString();
        }

        String line;
        while ((line = reader.readLine()) != null) {
            field.append(CSV_NEWLINE).append(line);
            if (isQuotedFieldComplete(field.toString())) {
                break;
            }
        }

        return field.toString();
    }

    /**
     * Checks if a quoted CSV field is complete.
     *
     * @param field the field to check
     * @return true if the field ends with an unescaped closing quote
     */
    private boolean isQuotedFieldComplete(String field) {
        if (!field.endsWith(CSV_QUOTE)) {
            return false;
        }

        int quoteCount = 0;
        for (int i = field.length() - 1; i >= 0 && field.charAt(i) == '"'; i--) {
            quoteCount++;
        }

        return quoteCount % 2 == 1;
    }
}


