package bg.sofia.uni.fmi.mjt.splitwise.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Abstract class for CSV persistence operations.
 * Provides common functionality for atomic file writing and CSV escaping.
 */
public abstract class AbstractCsvPersister<T> implements CsvPersister<T> {
    protected static final String TEMP_FILE_SUFFIX = ".tmp";
    protected static final String CSV_DELIMITER = ",";
    protected static final String CSV_QUOTE = "\"";
    protected static final String CSV_DOUBLE_QUOTE = "\"\"";
    protected static final String CSV_NEWLINE = "\n";
    protected static final int FIRST_COLUMN = 0;
    protected static final double DEBT_THRESHOLD = 0.00001;

    private final Path filePath;

    /**
     * Constructs a CSV persister for the specified file path.
     *
     * @param filePath the path where CSV data will be persisted
     */
    protected AbstractCsvPersister(Path filePath) {
        this.filePath = filePath;
    }

    /**
     * Saves data to the CSV file atomically using a temporary file.
     *
     * @param data the data to save
     * @throws IOException if an I/O error occurs
     */
    @Override
    public final void save(T data) throws IOException {
        Path tempPath = getTempPath();
        writeToTempFile(data, tempPath);
        atomicMove(tempPath, filePath);
    }

    /**
     * Loads data from the CSV file if it exists.
     *
     * @param data the data object to populate
     * @throws IOException if an I/O error occurs
     */
    @Override
    public final void load(T data) throws IOException {
        if (!Files.exists(filePath)) {
            return;
        }
        loadFromFile(data, filePath);
    }

    /**
     * Writes data to a temporary file.
     *
     * @param data     the data to write
     * @param tempPath the temporary file path
     * @throws IOException if an I/O error occurs
     */
    private void writeToTempFile(T data, Path tempPath) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(tempPath)) {
            writeHeader(writer);
            writeData(data, writer);
        }
    }

    /**
     * Performs an atomic file move operation.
     *
     * @param source the source file path
     * @param target the target file path
     * @throws IOException if an I/O error occurs
     */
    private void atomicMove(Path source, Path target) throws IOException {
        Files.move(source, target,
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE);
    }

    /**
     * Gets the temporary file path for atomic writes.
     *
     * @return the temporary file path
     */
    private Path getTempPath() {
        return filePath.getParent().resolve(filePath.getFileName() + TEMP_FILE_SUFFIX);
    }

    /**
     * Writes the CSV header row.
     *
     * @param writer the buffered writer to write to
     * @throws IOException if an I/O error occurs
     */
    protected abstract void writeHeader(BufferedWriter writer) throws IOException;

    /**
     * Writes the data rows to CSV.
     *
     * @param data   the data to write
     * @param writer the buffered writer to write to
     * @throws IOException if an I/O error occurs
     */
    protected abstract void writeData(T data, BufferedWriter writer) throws IOException;

    /**
     * Loads data from the CSV file.
     *
     * @param data the data object to populate
     * @param path the file path to load from
     * @throws IOException if an I/O error occurs
     */
    protected abstract void loadFromFile(T data, Path path) throws IOException;

    /**
     * Escapes a CSV field value by quoting if necessary.
     *
     * @param value the value to escape
     * @return the escaped CSV value
     */
    protected String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (needsEscaping(value)) {
            return CSV_QUOTE + value.replace(CSV_QUOTE, CSV_DOUBLE_QUOTE) + CSV_QUOTE;
        }
        return value;
    }

    /**
     * Checks if a CSV value needs escaping.
     *
     * @param value the value to check
     * @return true if the value needs escaping, false otherwise
     */
    private boolean needsEscaping(String value) {
        return value.contains(CSV_DELIMITER) ||
                value.contains(CSV_QUOTE) ||
                value.contains(CSV_NEWLINE);
    }

    /**
     * Unescapes a CSV field value by removing quotes and handling escaped quotes.
     *
     * @param value the value to unescape
     * @return the unescaped CSV value
     */
    protected String unescapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (isQuoted(value)) {
            return removeQuotesAndUnescape(value);
        }
        return value;
    }

    /**
     * Checks if a value is quoted with CSV quotes.
     *
     * @param value the value to check
     * @return true if the value is quoted, false otherwise
     */
    private boolean isQuoted(String value) {
        return value.startsWith(CSV_QUOTE) && value.endsWith(CSV_QUOTE);
    }

    /**
     * Removes quotes from a CSV value and unescapes internal quotes.
     *
     * @param value the quoted value to process
     * @return the unquoted and unescaped value
     */
    private String removeQuotesAndUnescape(String value) {
        int startIndex = 1;
        int endIndex = value.length() - 1;
        return value.substring(startIndex, endIndex).replace(CSV_DOUBLE_QUOTE, CSV_QUOTE);
    }

    /**
     * Creates a buffered reader for the specified file path.
     *
     * @param path the file path to read from
     * @return a buffered reader for the file
     * @throws IOException if an I/O error occurs
     */
    protected BufferedReader createReader(Path path) throws IOException {
        return Files.newBufferedReader(path);
    }

    /**
     * Skips the header line when reading a CSV file.
     *
     * @param reader the buffered reader to read from
     * @throws IOException if an I/O error occurs
     */
    protected void skipHeader(BufferedReader reader) throws IOException {
        reader.readLine();
    }
}

