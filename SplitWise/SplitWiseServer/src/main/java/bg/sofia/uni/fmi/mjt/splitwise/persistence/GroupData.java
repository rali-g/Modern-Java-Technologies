package bg.sofia.uni.fmi.mjt.splitwise.persistence;

import bg.sofia.uni.fmi.mjt.splitwise.relations.manager.GroupManager;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import java.util.Map;

/**
 * Container for group data during persistence operations.
 */
public class GroupData {
    private final Map<String, User> users;
    private final GroupManager groupManager;

    public GroupData(Map<String, User> users, GroupManager groupManager) {
        this.users = users;
        this.groupManager = groupManager;
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public GroupManager getGroupManager() {
        return groupManager;
    }
}

