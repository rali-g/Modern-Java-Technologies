package bg.sofia.uni.fmi.mjt.splitwise.relations.manager;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import bg.sofia.uni.fmi.mjt.splitwise.exception.GroupAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.NoSuchGroupException;
import bg.sofia.uni.fmi.mjt.splitwise.relations.Group;
import bg.sofia.uni.fmi.mjt.splitwise.utility.ValidationUtility;

public class GroupManager {
    private static final String GROUP = "Group";
    private static final String USERNAME = "Username";

    private final Map<String, Group> groups;

    public GroupManager() {
        this.groups = new HashMap<>();
    }

    /**
     * Adds a group to the manager.
     *
     * @param group the group to be added
     * @throws IllegalArgumentException    if the group is null
     * @throws GroupAlreadyExistsException if a group with the same name already exists
     */
    public void addGroup(Group group) {
        ValidationUtility.requireNonNull(group, GROUP);

        synchronized (this) {
            if (this.groups.containsKey(group.getName())) {
                throw new GroupAlreadyExistsException("Group with name " + group.getName() + " already exists");
            }
            this.groups.put(group.getName(), group);
        }
    }

    /**
     * Removes a group by its name.
     *
     * @param groupName the name of the group to remove
     * @throws IllegalArgumentException if the group name is null or blank
     * @throws NoSuchGroupException     if no group with the specified name exists
     */
    public void removeGroup(String groupName) {
        ValidationUtility.requireNonNull(groupName, GROUP);

        synchronized (this) {
            if (!this.groups.containsKey(groupName)) {
                throw new NoSuchGroupException("Group with name " + groupName + " does not exist");
            }
            this.groups.remove(groupName);
        }
    }

    /**
     * Retrieves a group by its name.
     *
     * @param groupName the name of the group to retrieve
     * @return the group with the specified name
     * @throws IllegalArgumentException if the group name is null or blank
     * @throws NoSuchGroupException     if no group with the specified name exists
     */
    public Group getGroup(String groupName) {
        ValidationUtility.requireNonNull(groupName, GROUP);
        synchronized (this) {
            if (!this.groups.containsKey(groupName)) {
                throw new NoSuchGroupException("Group with name " + groupName + " does not exist");
            }
            return this.groups.get(groupName);
        }
    }

    /**
     * Retrieves all groups that a user with the specified username is a member of.
     *
     * @param username the username of the user whose groups are to be retrieved
     * @return a set of groups that the user is a member of
     * @throws IllegalArgumentException if the username is null or blank
     */
    public Set<Group> getGroupsByUsername(String username) {
        ValidationUtility.requireNonNull(username, USERNAME);
        synchronized (this) {
            return groups.values().stream()
                    .filter(group -> group.getUsers().stream()
                            .anyMatch(user -> user.name().equals(username)))
                    .collect(Collectors.toSet());
        }
    }
}
