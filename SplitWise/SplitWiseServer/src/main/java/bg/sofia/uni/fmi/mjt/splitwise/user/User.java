package bg.sofia.uni.fmi.mjt.splitwise.user;

import bg.sofia.uni.fmi.mjt.splitwise.utility.ValidationUtility;

public record User(String name, byte[] passwordHash, byte[] salt) {
    private static final String DELIMITER = "\\|";
    private static final int EXPECTED_PARTS = 3;

    private static final String MESSAGE_INVALID_USER_LINE_FORMAT = "Invalid user line format";
    private static final String NAME = "Name";
    private static final String PASSWORD_HASH = "Password hash";
    private static final String SALT = "Salt";

    public User {
        ValidationUtility.requireNonBlankOrNull(name, NAME);
        ValidationUtility.requireNonEmptyOrNull(passwordHash, PASSWORD_HASH);
        ValidationUtility.requireNonEmptyOrNull(salt, SALT);
    }

    public User of(String line) {
        String[] parts = line.split(DELIMITER);
        if (parts.length != EXPECTED_PARTS) {
            throw new IllegalArgumentException(MESSAGE_INVALID_USER_LINE_FORMAT);
        }
        int index = 0;
        String username = parts[index++].trim();
        byte[] passwordHash = parts[index].trim().getBytes();
        byte[] salt = parts[index].trim().getBytes();
        return new User(username, passwordHash, salt);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        User other = (User) obj;
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
