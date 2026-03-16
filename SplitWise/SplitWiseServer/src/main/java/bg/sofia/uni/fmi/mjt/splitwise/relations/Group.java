package bg.sofia.uni.fmi.mjt.splitwise.relations;

import java.util.Set;

import bg.sofia.uni.fmi.mjt.splitwise.exception.InvalidRelationSizeException;
import bg.sofia.uni.fmi.mjt.splitwise.relations.debts.DebtRecord;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;
import bg.sofia.uni.fmi.mjt.splitwise.utility.ValidationUtility;

/**
 * A class representing a group relation between multiple users.
 * This class allows adding debts between the users in the group.
 */
public final class Group extends Relation {
    private static final int MIN_SIZE = 3;
    private static final String CAN_NOT_REMOVE_USER = "Cannot remove user. " +
            "Group must have at least " + MIN_SIZE + " users.";
    private static final String USERS_SET = "Users' set";
    private static final String GROUP_NAME = "Group name";
    private static final String USER = "User";
    private static final String USER_IS_ALREADY_IN_THE_GROUP = "User is already in the group";
    private static final String USER_IS_NOT_IN_THE_GROUP = "User is not in the group";

    private final String name;

    /**
     * Constructs a Group with the specified users and debt record.
     *
     * @param users      the set of users involved in the group relation (must contain at least 3 users)
     * @param debtRecord the debt record to manage debts between the users
     * @throws IllegalArgumentException     if users set is null or empty, if the debt record is null
     * @throws InvalidRelationSizeException if the users set does not contain at least 3 users
     */
    public Group(Set<User> users, DebtRecord debtRecord, String groupName) {
        super(users, debtRecord);
        this.name = ValidationUtility.requireNonBlankOrNull(groupName, GROUP_NAME);
        ValidationUtility.requireAtLeastSize(users, MIN_SIZE, USERS_SET);
    }

    public String getName() {
        return name;
    }

    public Set<User> getUsers() {
        return users;
    }

    /**
     * Adds a user to the group.
     *
     * @param user the user to be added
     * @throws IllegalArgumentException if the user is null or already in the group
     */
    public synchronized void addUser(User user) {
        validateUserCanBeAdded(user);
        users.add(user);
    }

    /**
     * Removes a user from the group.
     *
     * @param user the user to be removed
     * @throws IllegalArgumentException     if the user is null or not in the group
     * @throws InvalidRelationSizeException if removing the user would result in fewer than 3 users in the group
     */
    public synchronized void removeUser(User user) {
        validateUserCanBeRemoved(user);
        users.remove(user);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Group other = (Group) obj;
        return name.equals(other.name) && users.equals(other.users);
    }

    @Override
    public int hashCode() {
        return name.hashCode() + users.hashCode();
    }

    private void validateUserCanBeAdded(User user) {
        ValidationUtility.requireNonNull(user, USER);
        if (users.contains(user)) {
            throw new IllegalArgumentException(USER_IS_ALREADY_IN_THE_GROUP);
        }
    }

    private void validateUserCanBeRemoved(User user) {
        ValidationUtility.requireNonNull(user, USER);
        if (!users.contains(user)) {
            throw new IllegalArgumentException(USER_IS_NOT_IN_THE_GROUP);
        }
        if (users.size() <= MIN_SIZE) {

            throw new InvalidRelationSizeException(CAN_NOT_REMOVE_USER);
        }
    }
}
