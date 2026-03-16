package bg.sofia.uni.fmi.mjt.splitwise.relations.manager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.splitwise.relations.Friendship;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

public class FriendshipManager {
    private static final String CANNOT_BE_FRIENDS_WITH_THEMSELVES = "A user cannot be friends with themselves";
    private static final String USERS_CANNOT_BE_NULL = "Users cannot be null";
    private final Set<Friendship> friendships;
    private final Map<String, Set<User>> friends;

    public FriendshipManager() {
        friendships = new HashSet<>();
        friends = new HashMap<>();
    }

    /**
     * Adds a friendship between two users. If the friendship already exists, it does nothing.
     *
     * @param user1 the first user in the friendship
     * @param user2 the second user in the friendship
     * @throws IllegalArgumentException if either user1 or user2 is null or
     *                                  if user1 and user2 are the same user
     */
    public void addFriendship(User user1, User user2) {
        validateUsers(user1, user2);
        synchronized (this) {
            Friendship friendship = new Friendship(Set.of(user1, user2));
            friendships.add(friendship);
            friends.putIfAbsent(user1.name(), new HashSet<>());
            friends.putIfAbsent(user2.name(), new HashSet<>());
            friends.get(user1.name()).add(user2);
            friends.get(user2.name()).add(user1);
        }
    }

    /**
     * Removes the friendship between two users. If the friendship does not exist, it does nothing.
     *
     * @param user1 the first user in the friendship
     * @param user2 the second user in the friendship
     * @throws IllegalArgumentException if either user1 or user2 is null or
     *                                  if user1 and user2 are the same user
     */
    public void removeFriendship(User user1, User user2) {
        validateUsers(user1, user2);
        synchronized (this) {
            Friendship friendship = new Friendship(Set.of(user1, user2));
            friendships.remove(friendship);
            if (friends.containsKey(user1.name())) {
                friends.get(user1.name()).remove(user2);
            }
            if (friends.containsKey(user2.name())) {
                friends.get(user2.name()).remove(user1);
            }
        }
    }

    /**
     * Checks if two users are friends.
     *
     * @param user1 the first user to check
     * @param user2 the second user to check
     * @return true if user1 and user2 are friends, false otherwise
     * @throws IllegalArgumentException if either user1 or user2 is null
     */
    public boolean areFriends(User user1, User user2) {
        validateUsers(user1, user2);
        synchronized (this) {
            Friendship friendship = new Friendship(Set.of(user1, user2));
            return friendships.contains(friendship);
        }
    }

    /**
     * Retrieves the set of friends for a given user.
     *
     * @param user the user whose friends are to be retrieved
     * @return a set of friends for the specified user, or an empty set if the user has no friends
     * @throws IllegalArgumentException if the user is null
     */
    public Set<User> getFriends(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        synchronized (this) {
            return Set.copyOf(friends.getOrDefault(user.name(), Set.of()));
        }
    }

    /**
     * Retrieves the Friendship object between two users.
     *
     * @param user1 the first user
     * @param user2 the second user
     * @return the Friendship object between the two users, or null if they are not friends
     * @throws IllegalArgumentException if either user1 or user2 is null or
     *                                  if user1 and user2 are the same user
     */
    public Friendship getFriendship(User user1, User user2) {
        validateUsers(user1, user2);
        synchronized (this) {
            Set<User> key = Set.of(user1, user2);
            return friendships.stream()
                    .filter(f -> f.getUsers().equals(key))
                    .findFirst()
                    .orElse(null);
        }
    }

    private void validateUsers(User user1, User user2) {
        if (user1 == null || user2 == null) {
            throw new IllegalArgumentException(USERS_CANNOT_BE_NULL);
        }
        if (user1.equals(user2)) {
            throw new IllegalArgumentException(CANNOT_BE_FRIENDS_WITH_THEMSELVES);
        }
    }
}
