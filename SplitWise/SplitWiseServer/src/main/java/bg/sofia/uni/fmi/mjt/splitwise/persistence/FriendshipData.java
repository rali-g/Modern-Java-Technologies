package bg.sofia.uni.fmi.mjt.splitwise.persistence;

import bg.sofia.uni.fmi.mjt.splitwise.relations.manager.FriendshipManager;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import java.util.Map;

/**
 * Container for friendship data during persistence operations.
 */
public class FriendshipData {
    private final Map<String, User> users;
    private final FriendshipManager friendshipManager;

    public FriendshipData(Map<String, User> users, FriendshipManager friendshipManager) {
        this.users = users;
        this.friendshipManager = friendshipManager;
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public FriendshipManager getFriendshipManager() {
        return friendshipManager;
    }
}

