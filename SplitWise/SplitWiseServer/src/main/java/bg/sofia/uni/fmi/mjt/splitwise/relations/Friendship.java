package bg.sofia.uni.fmi.mjt.splitwise.relations;

import java.util.Set;

import bg.sofia.uni.fmi.mjt.splitwise.exception.InvalidRelationSizeException;
import bg.sofia.uni.fmi.mjt.splitwise.relations.debts.DebtRecord;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;
import bg.sofia.uni.fmi.mjt.splitwise.utility.ValidationUtility;

/**
 * A class representing a relation between two users.
 * This class allows adding debts between the users.
 */
public final class Friendship extends Relation {
    private static final String USERS_SET_SIZE = "Users' set size";
    private static final int EXPECTED_USERS_SIZE = 2;

    /**
     * Constructs a PairwiseRelation with the specified users.
     *
     * @param users the set of users involved in the relation (must contain exactly 2 users)
     * @throws IllegalArgumentException     if users set is null or empty, if the debt record is null
     * @throws InvalidRelationSizeException if the users set does not contain exactly 2 users
     */
    public Friendship(Set<User> users) {
        super(users, new DebtRecord());
        ValidationUtility.requireFixedSize(users, EXPECTED_USERS_SIZE, USERS_SET_SIZE);
    }

    public Set<User> getUsers() {
        return users;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Friendship other = (Friendship) obj;
        return users.equals(other.users);
    }

    @Override
    public int hashCode() {
        return users.hashCode();
    }
}
