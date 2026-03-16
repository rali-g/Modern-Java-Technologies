package bg.sofia.uni.fmi.mjt.splitwise.service;

import bg.sofia.uni.fmi.mjt.splitwise.exception.NoSuchGroupException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.UserAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.UserNotFoundException;
import bg.sofia.uni.fmi.mjt.splitwise.persistence.DataPersistence;
import bg.sofia.uni.fmi.mjt.splitwise.relations.Friendship;
import bg.sofia.uni.fmi.mjt.splitwise.relations.Group;
import bg.sofia.uni.fmi.mjt.splitwise.relations.debts.DebtRecord;
import bg.sofia.uni.fmi.mjt.splitwise.relations.manager.FriendshipManager;
import bg.sofia.uni.fmi.mjt.splitwise.relations.manager.GroupManager;
import bg.sofia.uni.fmi.mjt.splitwise.user.PasswordHasher;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;
import bg.sofia.uni.fmi.mjt.splitwise.utility.ValidationUtility;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SplitWiseService {
    private static final String AMOUNT = "Amount";
    private static final String USER_WITH_USERNAME = "User with username ";
    private static final String DOES_NOT_EXIST = " does not exist";
    private static final String FRIENDS_HEADER = "Friends:\n";
    private static final String GROUPS_HEADER = "\nGroups:\n";
    private static final String NO_PENDING_DEBTS = "No pending debts.\n";
    private static final String YOU_OWE = "You owe ";
    private static final String OWES_YOU = "Owes you ";
    private static final String LV = " LV";
    private static final double DEBT_THRESHOLD = 0.00001;
    private static final double DEBT_DISPLAY_THRESHOLD = 0.01;
    private static final int SALT_LENGTH = 16;
    private static final int MIN_GROUP_SIZE = 3;

    private final Map<String, User> users;
    private final FriendshipManager friendshipManager;
    private final GroupManager groupManager;
    private final Map<String, String> notifications;
    private final Map<String, User> loggedInUsers;
    private final PasswordHasher passwordHasher;
    private final DataPersistence dataPersistence;

    public SplitWiseService() {
        this.users = new ConcurrentHashMap<>();
        this.friendshipManager = new FriendshipManager();
        this.groupManager = new GroupManager();
        this.notifications = new ConcurrentHashMap<>();
        this.loggedInUsers = new ConcurrentHashMap<>();
        this.passwordHasher = new PasswordHasher();
        this.dataPersistence = new DataPersistence();
        loadData();
        registerShutdownHook();
    }

    public SplitWiseService(String dataDirectory) {
        this.users = new ConcurrentHashMap<>();
        this.friendshipManager = new FriendshipManager();
        this.groupManager = new GroupManager();
        this.notifications = new ConcurrentHashMap<>();
        this.loggedInUsers = new ConcurrentHashMap<>();
        this.passwordHasher = new PasswordHasher();
        this.dataPersistence = new DataPersistence(dataDirectory);
        loadData();
        registerShutdownHook();
    }

    /**
     * Registers a JVM shutdown hook to save data when the server is stopped.
     * This ensures data is persisted even if the server crashes or is killed.
     */
    private void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down... Saving data...");
            saveData();
            System.out.println("Data saved successfully.");
        }, "SplitWise-Shutdown-Hook"));
    }

    /**
     * Registers a new user with username and password.
     *
     * @param username the username
     * @param password the password
     * @throws UserAlreadyExistsException if username already exists or invalid parameters
     */
    public synchronized void register(String username, String password) {
        ValidationUtility.requireNonBlankOrNull(username, "Username");
        ValidationUtility.requireNonBlankOrNull(password, "Password");
        if (users.containsKey(username)) {
            throw new UserAlreadyExistsException(USER_WITH_USERNAME + username + " already exists");
        }
        byte[] salt = generateSalt();
        byte[] passwordHash = passwordHasher.hash(password, salt);
        User user = new User(username, passwordHash, salt);
        users.put(username, user);
        saveData();
    }

    /**
     * Logs in a user and returns any pending notifications.
     * Shows notifications for the logged-in user and then clears them.
     *
     * @param username the username
     * @param password the password
     * @return notification messages
     * @throws UserNotFoundException if credentials user with username not found or invalid password
     * @throws IllegalStateException if user is already logged in from another location
     */
    public String login(String username, String password) {
        if (!users.containsKey(username)) {
            throw new UserNotFoundException(USER_WITH_USERNAME + username + " not found");
        }

        User user = users.get(username);
        byte[] passwordHash = passwordHasher.hash(password, user.salt());

        if (!Arrays.equals(passwordHash, user.passwordHash())) {
            throw new UserNotFoundException("Invalid password");
        }

        if (loggedInUsers.containsKey(username)) {
            throw new IllegalStateException("User " + username + " is already logged in from another location");
        }

        loggedInUsers.put(username, user);

        return getNotifications(username);
    }

    public String getNotifications(String currentUser) {
        validateLoggedIn(currentUser);
        String userNotifications = notifications.getOrDefault(currentUser, "");
        notifications.remove(currentUser);

        if (userNotifications.isEmpty()) {
            return "No notifications to show.";
        }
        return "*** Notifications ***\n" + userNotifications;
    }

    /**
     * Adds a friend for the logged-in user.
     *
     * @param currentUsername the current logged-in user
     * @param friendUsername  the friend to add
     * @throws IllegalArgumentException if user not logged in, if you are
     *                                  already friends or trying to add yourself as a friend
     * @throws UserNotFoundException    if friend user with friendUsername not found
     */
    public synchronized void addFriend(String currentUsername, String friendUsername) {
        validateLoggedIn(currentUsername);

        if (!users.containsKey(friendUsername)) {
            throw new UserNotFoundException(USER_WITH_USERNAME + friendUsername + DOES_NOT_EXIST);
        }

        if (currentUsername.equals(friendUsername)) {
            throw new IllegalArgumentException("You cannot add yourself as a friend");
        }

        if (friendshipManager.areFriends(users.get(currentUsername), users.get(friendUsername))) {
            throw new IllegalArgumentException("You are already friends with " + friendUsername);
        }

        User currentUser = users.get(currentUsername);
        User friend = users.get(friendUsername);

        friendshipManager.addFriendship(currentUser, friend);
        saveData();
    }

    /**
     * Removes a friend for the logged-in user.
     *
     * @param currentUser the current logged-in user
     * @param argument    the friend to remove
     * @throws IllegalArgumentException if user not logged in or if you are not friends with the specified user
     * @throws UserNotFoundException    if friend user with argument not found
     */
    public void removeFriend(String currentUser, String argument) {
        validateLoggedIn(currentUser);

        if (!users.containsKey(argument)) {
            throw new UserNotFoundException(USER_WITH_USERNAME + argument + DOES_NOT_EXIST);
        }

        User friend = users.get(argument);
        User user = users.get(currentUser);

        if (!friendshipManager.areFriends(user, friend)) {
            throw new IllegalArgumentException("You are not friends with " + argument);
        }

        friendshipManager.removeFriendship(user, friend);
        saveData();
    }

    /**
     * Creates a group with the specified users.
     *
     * @param currentUsername the current logged-in user
     * @param groupName       the name of the group
     * @param memberUsernames the usernames of group members
     * @throws IllegalArgumentException if invalid parameters
     */
    public synchronized void createGroup(String currentUsername, String groupName, String[] memberUsernames) {
        validateLoggedIn(currentUsername);

        ValidationUtility.requireNonBlankOrNull(groupName, "Group name");

        Set<User> groupUsers = new HashSet<>();
        groupUsers.add(users.get(currentUsername));

        for (String memberUsername : memberUsernames) {
            if (!users.containsKey(memberUsername)) {
                throw new UserNotFoundException(USER_WITH_USERNAME + memberUsername + DOES_NOT_EXIST);
            }
            groupUsers.add(users.get(memberUsername));
        }

        if (groupUsers.size() < MIN_GROUP_SIZE) {
            throw new IllegalArgumentException("Group must have at least 3 members");
        }

        Group group = new Group(groupUsers, new DebtRecord(), groupName);
        groupManager.addGroup(group);
        saveData();
    }

    /**
     * Splits an amount between the current user and a friend.
     *
     * @param currentUsername the current logged-in user
     * @param friendUsername  the friend
     * @param amount          the total amount
     * @param reason          the reason for payment
     * @return status message
     * @throws IllegalArgumentException if invalid parameters
     */
    public String split(String currentUsername, String friendUsername, double amount, String reason) {
        validateLoggedIn(currentUsername);

        ValidationUtility.requirePositive(amount, AMOUNT);

        User currentUser = users.get(currentUsername);
        User friend = users.get(friendUsername);

        if (friend == null) {
            throw new IllegalArgumentException("User '" + friendUsername + "' does not exist");
        }

        if (!friendshipManager.areFriends(currentUser, friend)) {
            throw new IllegalArgumentException("You need to add '" + friendUsername + "' as friend first");
        }

        Friendship friendship = getFriendship(currentUser, friend);
        double splitAmount = amount / friendship.getUsers().size();
        friendship.addDebt(friend, currentUser, splitAmount);

        addNotification(friendUsername, FRIENDS_HEADER + currentUsername + " added payment " +
                String.format("%.2f", amount) + LV + " [" + reason + "]. " + YOU_OWE +
                String.format("%.2f", splitAmount) + LV + "\n");

        saveData(); // Save after debt modification

        double currentDebt = friendship.getDebt(friend, currentUser);
        return String.format("Split %.2f LV between you and %s.\nCurrent status: %s owes you %.2f LV",
                amount, friendUsername, friendUsername, currentDebt);
    }

    /**
     * Splits an amount among all members of a group.
     *
     * @param currentUsername the current logged-in user
     * @param groupName       the group name
     * @param amount          the total amount
     * @param reason          the reason for payment
     * @return status message
     * @throws NoSuchGroupException if group not found
     */
    public String splitGroup(String currentUsername, String groupName, double amount, String reason) {
        validateLoggedIn(currentUsername);

        ValidationUtility.requirePositive(amount, AMOUNT);

        Group group = groupManager.getGroup(groupName);
        User currentUser = users.get(currentUsername);

        if (!group.getUsers().contains(currentUser)) {
            throw new IllegalArgumentException("You are not a member of group " + groupName);
        }

        Set<User> members = group.getUsers();
        double splitAmount = amount / members.size();

        for (User member : members) {
            if (!member.equals(currentUser)) {
                group.addDebt(member, currentUser, splitAmount);
                addNotification(member.name(), GROUPS_HEADER.trim() + "\n* " + groupName + ":\n" +
                        YOU_OWE + currentUsername + " " + String.format("%.2f", splitAmount) +
                        LV + " [" + reason + "]\n");
            }
        }

        saveData(); // Save after debt modification

        return String.format("Split %.2f LV in group %s", amount, groupName);
    }

    /**
     * Gets the current status of debts for the logged-in user.
     *
     * @param currentUsername the current logged-in user
     * @return status string
     */
    public String getStatus(String currentUsername) {
        validateLoggedIn(currentUsername);

        User currentUser = users.get(currentUsername);
        StringBuilder status = new StringBuilder();

        appendFriendStatus(currentUser, status);
        appendGroupStatus(currentUsername, currentUser, status);

        return status.toString();
    }

    private void appendFriendStatus(User currentUser, StringBuilder status) {
        Set<User> userFriends = friendshipManager.getFriends(currentUser);
        status.append(FRIENDS_HEADER);
        boolean hasFriendDebts = false;

        for (User friend : userFriends) {
            Friendship friendship = getFriendship(currentUser, friend);

            double owedToYou = friendship.getDebt(friend, currentUser);
            double youOwe = -owedToYou;

            if (owedToYou > DEBT_THRESHOLD) {
                status.append(String.format("* %s: Owes you %.2f LV\n", friend.name(), owedToYou));
                hasFriendDebts = true;
            } else if (youOwe > DEBT_THRESHOLD) {
                status.append(String.format("* %s: You owe %.2f LV\n", friend.name(), youOwe));
                hasFriendDebts = true;
            }
        }

        if (!hasFriendDebts) {
            status.append(NO_PENDING_DEBTS);
        }
    }

    private void appendGroupStatus(String currentUsername, User currentUser, StringBuilder status) {
        Set<Group> userGroups = groupManager.getGroupsByUsername(currentUsername);
        status.append(GROUPS_HEADER);
        boolean hasGroupDebts = false;

        for (Group group : userGroups) {
            StringBuilder groupDebts = new StringBuilder();
            boolean hasDebtsInGroup = appendGroupDebts(currentUser, group, groupDebts);

            if (hasDebtsInGroup) {
                status.append("* ").append(group.getName()).append(":\n");
                status.append(groupDebts);
                hasGroupDebts = true;
            }
        }

        if (!hasGroupDebts) {
            status.append(NO_PENDING_DEBTS);
        }
    }

    private boolean appendGroupDebts(User currentUser, Group group, StringBuilder groupDebts) {
        boolean hasDebtsInGroup = false;

        for (User member : group.getUsers()) {
            if (!member.equals(currentUser)) {
                double owedToYou = group.getDebt(member, currentUser);
                double youOwe = -owedToYou;

                if (owedToYou > DEBT_DISPLAY_THRESHOLD) {
                    groupDebts.append(String.format("  - %s: Owes you %.2f LV\n", member.name(), owedToYou));
                    hasDebtsInGroup = true;
                } else if (youOwe > DEBT_DISPLAY_THRESHOLD) {
                    groupDebts.append(String.format("  - %s: You owe %.2f LV\n", member.name(), youOwe));
                    hasDebtsInGroup = true;
                }
            }
        }

        return hasDebtsInGroup;
    }

    /**
     * Records a payment from a friend to the current user.
     *
     * @param currentUsername the current logged-in user (creditor)
     * @param friendUsername  the friend who paid (debtor)
     * @param amount          the amount paid
     * @return status message
     */
    public String payed(String currentUsername, String friendUsername, double amount) {
        validateLoggedIn(currentUsername);
        ValidationUtility.requirePositive(amount, AMOUNT);

        User currentUser = users.get(currentUsername);
        User friend = validateFriendExists(friendUsername);
        validateFriendship(currentUser, friend, friendUsername);

        Friendship friendship = getFriendship(currentUser, friend);
        validateDebt(friendship, friend, currentUser, friendUsername, amount);

        processPayment(friendship, currentUser, friend, amount, friendUsername);

        return formatPaymentResponse(friendUsername, amount, friendship.getDebt(friend, currentUser));
    }

    private User validateFriendExists(String friendUsername) {
        User friend = users.get(friendUsername);
        if (friend == null) {
            throw new IllegalArgumentException("User '" + friendUsername + "' does not exist");
        }
        return friend;
    }

    private void validateFriendship(User currentUser, User friend, String friendUsername) {
        if (!friendshipManager.areFriends(currentUser, friend)) {
            throw new IllegalArgumentException("You need to add '" + friendUsername + "' as friend first");
        }
    }

    private void validateDebt(Friendship friendship, User friend, User currentUser,
            String friendUsername, double amount) {
        double currentDebt = friendship.getDebt(friend, currentUser);

        if (currentDebt < DEBT_THRESHOLD) {
            throw new IllegalArgumentException(friendUsername + " does not owe you any money");
        }

        if (amount > currentDebt) {
            throw new IllegalArgumentException("Amount exceeds debt. " + friendUsername +
                    " owes you only " + String.format("%.2f", currentDebt) + LV);
        }
    }

    private void processPayment(Friendship friendship, User currentUser, User friend,
            double amount, String friendUsername) {
        friendship.addDebt(currentUser, friend, amount);

        addNotification(friendUsername, FRIENDS_HEADER + currentUser.name() + " approved your payment " +
                String.format("%.2f", amount) + LV + ".\n");

        saveData();
    }

    private String formatPaymentResponse(String friendUsername, double amount, double remainingDebt) {
        return String.format("%s payed you %.2f LV.\nCurrent status: %s",
                friendUsername, amount,
                remainingDebt > DEBT_THRESHOLD ? OWES_YOU + String.format("%.2f", remainingDebt) + LV : "No debt");
    }

    /**
     * Gets the list of friends for the logged-in user.
     *
     * @param currentUser the current logged-in user
     * @return a string listing the friends
     * @throws IllegalArgumentException if the user is not logged in
     */
    public String getFriends(String currentUser) {
        validateLoggedIn(currentUser);
        User user = users.get(currentUser);
        Set<User> friends = friendshipManager.getFriends(user);
        if (friends.isEmpty()) {
            return "You have no friends added.";
        }
        StringBuilder sb = new StringBuilder("Your friends:\n");
        for (User friend : friends) {
            sb.append("- ").append(friend.name()).append("\n");
        }
        return sb.toString();
    }

    /**
     * Gets the list of groups for the logged-in user.
     *
     * @param currentUser the current logged-in user
     * @return a string listing the groups
     * @throws IllegalArgumentException if the user is not logged in
     */
    public String getGroups(String currentUser) {
        validateLoggedIn(currentUser);
        Set<Group> groups = groupManager.getGroupsByUsername(currentUser);
        if (groups.isEmpty()) {
            return "You are not a member of any groups.";
        }
        StringBuilder sb = new StringBuilder("Your groups:\n");
        for (Group group : groups) {
            sb.append("- ").append(group.getName()).append(" (").append(group.getUsers().size()).append(" members)\n");
        }
        return sb.toString();
    }

    /**
     * Logs out the current user and saves all data.
     *
     * @param currentUsername the current logged-in user
     */
    public void logout(String currentUsername) {
        loggedInUsers.remove(currentUsername);
        saveData();
    }

    /**
     * Saves all data to CSV files.
     * This method is called automatically after any data modification and can be called manually.
     * It is synchronized to prevent concurrent save operations and data corruption.
     */
    public synchronized void saveData() {
        try {
            dataPersistence.saveAll(users, friendshipManager, groupManager, notifications);
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    /**
     * Loads all data from CSV files.
     * This method is called automatically during service initialization.
     */
    private void loadData() {
        try {
            dataPersistence.loadAll(users, friendshipManager, groupManager, notifications);
        } catch (IOException e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
    }

    private void validateLoggedIn(String username) {
        if (!loggedInUsers.containsKey(username)) {
            throw new IllegalArgumentException("You must be logged in to perform this action");
        }
    }

    private Friendship getFriendship(User user1, User user2) {
        return friendshipManager.getFriendship(user1, user2);
    }

    private void addNotification(String username, String notification) {
        String current = notifications.getOrDefault(username, "");
        notifications.put(username, current + notification);
    }

    private byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }
}
