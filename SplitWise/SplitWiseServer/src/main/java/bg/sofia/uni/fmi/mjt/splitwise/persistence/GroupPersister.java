package bg.sofia.uni.fmi.mjt.splitwise.persistence;

import bg.sofia.uni.fmi.mjt.splitwise.relations.Group;
import bg.sofia.uni.fmi.mjt.splitwise.relations.debts.DebtRecord;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Persister for group data.
 */
public class GroupPersister extends AbstractCsvPersister<GroupData> {
    private static final String HEADER = "groupName,members,debtor,creditor,amount";
    private static final int EXPECTED_PARTS = 5;
    private static final int MIN_PARTS = 2;
    private static final int GROUP_NAME_INDEX = 0;
    private static final int MEMBERS_INDEX = 1;
    private static final int DEBTOR_INDEX = 2;
    private static final int CREDITOR_INDEX = 3;
    private static final int AMOUNT_INDEX = 4;
    private static final String MEMBER_DELIMITER = ";";
    private static final String AMOUNT_FORMAT = "%.2f";
    private static final int MIN_GROUP_SIZE = 3;

    /**
     * Constructs a group persister for the specified file path.
     *
     * @param filePath the path where group data will be persisted
     */
    public GroupPersister(Path filePath) {
        super(filePath);
    }

    @Override
    protected void writeHeader(BufferedWriter writer) throws IOException {
        writer.write(HEADER + CSV_NEWLINE);
    }

    @Override
    protected void writeData(GroupData data, BufferedWriter writer) throws IOException {
        Set<String> processedGroups = new HashSet<>();

        for (String username : data.getUsers().keySet()) {
            writeGroupsForUser(username, data, writer, processedGroups);
        }
    }

    /**
     * Writes all groups for a user to the CSV file.
     *
     * @param username        the username
     * @param data            the group data
     * @param writer          the buffered writer
     * @param processedGroups set of already processed group names
     * @throws IOException if an I/O error occurs
     */
    private void writeGroupsForUser(String username, GroupData data,
            BufferedWriter writer,
            Set<String> processedGroups) throws IOException {
        Set<Group> userGroups = data.getGroupManager().getGroupsByUsername(username);

        for (Group group : userGroups) {
            writeGroupIfNotProcessed(group, writer, processedGroups);
        }
    }

    /**
     * Writes a group if it hasn't been processed yet.
     *
     * @param group           the group to write
     * @param writer          the buffered writer
     * @param processedGroups set of already processed group names
     * @throws IOException if an I/O error occurs
     */
    private void writeGroupIfNotProcessed(Group group, BufferedWriter writer,
            Set<String> processedGroups) throws IOException {
        if (!processedGroups.contains(group.getName())) {
            processedGroups.add(group.getName());
            writeGroupRows(group, writer);
        }
    }

    /**
     * Writes all rows for a group (with or without debts).
     *
     * @param group  the group to write
     * @param writer the buffered writer
     * @throws IOException if an I/O error occurs
     */
    private void writeGroupRows(Group group, BufferedWriter writer) throws IOException {
        String members = buildMemberList(group);
        boolean hasDebts = writeDebts(group, members, writer);

        if (!hasDebts) {
            writeGroupWithoutDebts(group, members, writer);
        }
    }

    /**
     * Builds a semicolon-separated list of member names.
     *
     * @param group the group
     * @return the member list string
     */
    private String buildMemberList(Group group) {
        StringBuilder members = new StringBuilder();

        for (User member : group.getUsers()) {
            appendMember(members, member);
        }

        return members.toString();
    }

    /**
     * Appends a member to the member list string.
     *
     * @param members the member list builder
     * @param member  the member to append
     */
    private void appendMember(StringBuilder members, User member) {
        if (!members.isEmpty()) {
            members.append(MEMBER_DELIMITER);
        }
        members.append(member.name());
    }

    /**
     * Writes all debt rows for a group.
     *
     * @param group   the group
     * @param members the member list string
     * @param writer  the buffered writer
     * @return true if any debts were written
     * @throws IOException if an I/O error occurs
     */
    private boolean writeDebts(Group group, String members, BufferedWriter writer) throws IOException {
        boolean hasDebts = false;
        Set<User> groupMembers = group.getUsers();

        for (User debtor : groupMembers) {
            hasDebts |= writeDebtsForMember(group, members, debtor, groupMembers, writer);
        }

        return hasDebts;
    }

    /**
     * Writes all debts for a specific member.
     *
     * @param group        the group
     * @param members      the member list string
     * @param debtor       the debtor
     * @param groupMembers all group members
     * @param writer       the buffered writer
     * @return true if any debts were written
     * @throws IOException if an I/O error occurs
     */
    private boolean writeDebtsForMember(Group group, String members, User debtor,
            Set<User> groupMembers,
            BufferedWriter writer) throws IOException {
        boolean hasDebts = false;

        for (User creditor : groupMembers) {
            if (!debtor.equals(creditor)) {
                hasDebts |= writeDebtIfExists(group, members, debtor, creditor, writer);
            }
        }

        return hasDebts;
    }

    /**
     * Writes a debt row if the debt amount is significant.
     *
     * @param group    the group
     * @param members  the member list string
     * @param debtor   the debtor
     * @param creditor the creditor
     * @param writer   the buffered writer
     * @return true if a debt was written
     * @throws IOException if an I/O error occurs
     */
    private boolean writeDebtIfExists(Group group, String members, User debtor,
            User creditor, BufferedWriter writer) throws IOException {
        double debt = group.getDebt(debtor, creditor);

        if (debt > DEBT_THRESHOLD) {
            writeDebtRow(group.getName(), members, debtor, creditor, debt, writer);
            return true;
        }

        return false;
    }

    /**
     * Writes a debt row to the CSV file.
     *
     * @param groupName the group name
     * @param members   the member list string
     * @param debtor    the debtor
     * @param creditor  the creditor
     * @param debt      the debt amount
     * @param writer    the buffered writer
     * @throws IOException if an I/O error occurs
     */
    private void writeDebtRow(String groupName, String members, User debtor,
            User creditor, double debt, BufferedWriter writer) throws IOException {
        writer.write(String.format("%s,%s,%s,%s," + AMOUNT_FORMAT + "%s",
                escapeCsv(groupName),
                members,
                escapeCsv(debtor.name()),
                escapeCsv(creditor.name()),
                debt,
                CSV_NEWLINE));
    }

    /**
     * Writes a group row without debt information.
     *
     * @param group   the group
     * @param members the member list string
     * @param writer  the buffered writer
     * @throws IOException if an I/O error occurs
     */
    private void writeGroupWithoutDebts(Group group, String members,
            BufferedWriter writer) throws IOException {
        writer.write(String.format("%s,%s,,,%s",
                escapeCsv(group.getName()),
                members,
                CSV_NEWLINE));
    }

    @Override
    protected void loadFromFile(GroupData data, Path path) throws IOException {
        Map<String, Group> loadedGroups = new HashMap<>();

        try (BufferedReader reader = createReader(path)) {
            skipHeader(reader);
            loadAllGroups(data, reader, loadedGroups);
        }
    }

    /**
     * Loads all groups from the CSV reader.
     *
     * @param data         the group data to populate
     * @param reader       the buffered reader
     * @param loadedGroups map of already loaded groups
     * @throws IOException if an I/O error occurs
     */
    private void loadAllGroups(GroupData data, BufferedReader reader,
            Map<String, Group> loadedGroups) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            loadGroupFromLine(data, line, loadedGroups);
        }
    }

    /**
     * Loads a group from a single CSV line.
     *
     * @param data         the group data to populate
     * @param line         the CSV line to parse
     * @param loadedGroups map of already loaded groups
     */
    private void loadGroupFromLine(GroupData data, String line,
            Map<String, Group> loadedGroups) {
        String[] parts = line.split(CSV_DELIMITER, EXPECTED_PARTS);

        if (parts.length >= MIN_PARTS) {
            loadGroup(data, parts, loadedGroups);
        }
    }

    /**
     * Loads a group from parsed CSV parts.
     *
     * @param data         the group data to populate
     * @param parts        the parsed CSV parts
     * @param loadedGroups map of already loaded groups
     */
    private void loadGroup(GroupData data, String[] parts,
            Map<String, Group> loadedGroups) {
        String groupName = unescapeCsv(parts[GROUP_NAME_INDEX]);
        Group group = getOrCreateGroup(data, parts, groupName, loadedGroups);

        if (group != null) {
            loadDebtIfExists(data, parts, group);
        }
    }

    /**
     * Gets an existing group or creates a new one.
     *
     * @param data         the group data
     * @param parts        the parsed CSV parts
     * @param groupName    the group name
     * @param loadedGroups map of already loaded groups
     * @return the group, or null if it cannot be created
     */
    private Group getOrCreateGroup(GroupData data, String[] parts, String groupName,
            Map<String, Group> loadedGroups) {
        Group group = loadedGroups.get(groupName);

        if (group == null) {
            group = createGroup(data, parts, groupName);
            if (group != null) {
                loadedGroups.put(groupName, group);
            }
        }

        return group;
    }

    /**
     * Creates a new group from CSV parts.
     *
     * @param data      the group data
     * @param parts     the parsed CSV parts
     * @param groupName the group name
     * @return the created group, or null if minimum group size is not met
     */
    private Group createGroup(GroupData data, String[] parts, String groupName) {
        Set<User> members = parseMembers(data, parts[MEMBERS_INDEX]);

        if (members.size() >= MIN_GROUP_SIZE) {
            return createAndAddGroup(data, groupName, members);
        }

        return null;
    }

    /**
     * Parses member names from a semicolon-separated string.
     *
     * @param data       the group data
     * @param membersStr the semicolon-separated member names
     * @return the set of member users
     */
    private Set<User> parseMembers(GroupData data, String membersStr) {
        String[] memberNames = membersStr.split(MEMBER_DELIMITER);
        Set<User> members = new HashSet<>();

        for (String memberName : memberNames) {
            addMemberIfExists(data, memberName, members);
        }

        return members;
    }

    /**
     * Adds a member to the set if the user exists.
     *
     * @param data       the group data
     * @param memberName the member name
     * @param members    the set to add to
     */
    private void addMemberIfExists(GroupData data, String memberName, Set<User> members) {
        User member = data.getUsers().get(memberName);
        if (member != null) {
            members.add(member);
        }
    }

    /**
     * Creates a new group and adds it to the group manager.
     *
     * @param data      the group data
     * @param groupName the group name
     * @param members   the group members
     * @return the created group
     */
    private Group createAndAddGroup(GroupData data, String groupName, Set<User> members) {
        data.getGroupManager().addGroup(new Group(members, new DebtRecord(), groupName));
        return data.getGroupManager().getGroup(groupName);
    }

    /**
     * Loads debt information if it exists in the CSV parts.
     *
     * @param data  the group data
     * @param parts the parsed CSV parts
     * @param group the group
     */
    private void loadDebtIfExists(GroupData data, String[] parts, Group group) {
        if (hasDebtData(parts)) {
            loadDebt(data, parts, group);
        }
    }

    /**
     * Checks if the CSV parts contain debt data.
     *
     * @param parts the parsed CSV parts
     * @return true if debt data is present
     */
    private boolean hasDebtData(String[] parts) {
        return parts.length == EXPECTED_PARTS &&
                !parts[DEBTOR_INDEX].isEmpty() &&
                !parts[CREDITOR_INDEX].isEmpty() &&
                !parts[AMOUNT_INDEX].isEmpty();
    }

    /**
     * Loads debt information from CSV parts into the group.
     *
     * @param data  the group data
     * @param parts the parsed CSV parts
     * @param group the group
     */
    private void loadDebt(GroupData data, String[] parts, Group group) {
        User debtor = data.getUsers().get(unescapeCsv(parts[DEBTOR_INDEX]));
        User creditor = data.getUsers().get(unescapeCsv(parts[CREDITOR_INDEX]));
        double amount = Double.parseDouble(parts[AMOUNT_INDEX]);

        if (debtor != null && creditor != null) {
            group.addDebt(debtor, creditor, amount);
        }
    }
}


