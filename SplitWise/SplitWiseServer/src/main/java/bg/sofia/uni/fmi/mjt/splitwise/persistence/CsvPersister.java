package bg.sofia.uni.fmi.mjt.splitwise.persistence;

import java.io.IOException;

/**
 * Interface for persisting data to CSV files.
 *
 * @param <T> the type of data to persist
 */
public interface CsvPersister<T> {
    /**
     * Saves the data to a CSV file.
     *
     * @param data the data to save
     * @throws IOException if an I/O error occurs
     */
    void save(T data) throws IOException;

    /**
     * Loads the data from a CSV file.
     *
     * @param data the data container to populate
     * @throws IOException if an I/O error occurs
     */
    void load(T data) throws IOException;
}

