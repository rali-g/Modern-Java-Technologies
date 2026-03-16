package bg.sofia.uni.fmi.mjt.splitwise.persistence;

import bg.sofia.uni.fmi.mjt.splitwise.relations.manager.FriendshipManager;
import bg.sofia.uni.fmi.mjt.splitwise.relations.manager.GroupManager;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/**
 * Handles persistence of SplitWise data to CSV files.
 * This class coordinates multiple persister instances for different data types.
 */
public class DataPersistence {
    private static final String DATA_DIR = "splitwise_data";
    private static final String USERS_FILE = "users.csv";
    private static final String FRIENDSHIPS_FILE = "friendships.csv";
    private static final String GROUPS_FILE = "groups.csv";
    private static final String NOTIFICATIONS_FILE = "notifications.csv";

    private final UserPersister userPersister;
    private final FriendshipPersister friendshipPersister;
    private final GroupPersister groupPersister;
    private final NotificationPersister notificationPersister;

    /**
     * Creates a new DataPersistence instance with default data directory.
     */
    public DataPersistence() {
        this(DATA_DIR);
    }

    /**
     * Creates a new DataPersistence instance with a custom data directory.
     *
     * @param dataDirectory the directory where CSV files will be stored
     */
    public DataPersistence(String dataDirectory) {
        Path dataDir = Paths.get(dataDirectory);
        createDataDirectory(dataDir);

        this.userPersister = new UserPersister(dataDir.resolve(USERS_FILE));
        this.friendshipPersister = new FriendshipPersister(dataDir.resolve(FRIENDSHIPS_FILE));
        this.groupPersister = new GroupPersister(dataDir.resolve(GROUPS_FILE));
        this.notificationPersister = new NotificationPersister(dataDir.resolve(NOTIFICATIONS_FILE));
    }

    /**
     * Creates the data directory if it doesn't exist.
     *
     * @param dataDir the directory path to create
     * @throws RuntimeException if the directory cannot be created
     */
    private void createDataDirectory(Path dataDir) {
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create data directory: " + dataDir, e);
        }
    }

    /**
     * Saves all data to CSV files atomically to prevent corruption.
     * Uses temporary files and atomic moves to ensure data integrity.
     * This method is synchronized to prevent concurrent writes.
     *
     * @param users             the users map to save
     * @param friendshipManager the friendship manager to save
     * @param groupManager      the group manager to save
     * @param notifications     the notifications map to save
     * @throws IOException if an I/O error occurs
     */
    public synchronized void saveAll(Map<String, User> users, FriendshipManager friendshipManager,
            GroupManager groupManager, Map<String, String> notifications) throws IOException {
        userPersister.save(users);
        friendshipPersister.save(new FriendshipData(users, friendshipManager));
        groupPersister.save(new GroupData(users, groupManager));
        notificationPersister.save(notifications);
    }

    /**
     * Loads all data from CSV files.
     *
     * @param users             the users map to populate
     * @param friendshipManager the friendship manager to populate
     * @param groupManager      the group manager to populate
     * @param notifications     the notifications map to populate
     * @throws IOException if an I/O error occurs
     */
    public void loadAll(Map<String, User> users, FriendshipManager friendshipManager,
            GroupManager groupManager, Map<String, String> notifications) throws IOException {
        userPersister.load(users);
        friendshipPersister.load(new FriendshipData(users, friendshipManager));
        groupPersister.load(new GroupData(users, groupManager));
        notificationPersister.load(notifications);
    }
}








