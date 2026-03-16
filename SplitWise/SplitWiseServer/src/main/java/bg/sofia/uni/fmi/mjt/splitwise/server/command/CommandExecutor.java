package bg.sofia.uni.fmi.mjt.splitwise.server.command;

import bg.sofia.uni.fmi.mjt.splitwise.service.SplitWiseService;

import java.util.Arrays;

public class CommandExecutor {
    private static final String INVALID_ARGS_COUNT_MESSAGE_FORMAT =
            "Invalid count of arguments: \"%s\" expects %d arguments. Example: \"%s\"";
    private static final String INVALID_ARGS_COUNT_AT_LEAST_FORMAT =
            "Invalid count of arguments: \"%s\" expects at least %d arguments. Example: \"%s\"";

    private static final String REGISTER = "register";
    private static final String LOGIN = "login";
    private static final String ADD_FRIEND = "add-friend";
    private static final String REMOVE_FRIEND = "remove-friend";
    private static final String CREATE_GROUP = "create-group";
    private static final String SPLIT = "split";
    private static final String SPLIT_GROUP = "split-group";
    private static final String GET_STATUS = "get-status";
    private static final String GET_NOTIFICATIONS = "get-notifications";
    private static final String PAYED = "payed";
    private static final String LOGOUT = "logout";
    private static final String GET_FRIENDS = "get-friends";
    private static final String GET_GROUPS = "get-groups";
    private static final String HELP = "help";

    private static final String HELP_MESSAGE = """
            Available commands:
            register <username> <password>             : Register a new user
            login <username> <password>                : Login to the system
            add-friend <username>                      : Add a friend
            remove-friend <username>                   : Remove a friend
            create-group <group_name> <username>...    : Create a group (min 3 members including you)
            split <amount> <username> <reason>         : Split amount with a friend
            split-group <amount> <group_name> <reason> : Split amount in a group
            get-status                                 : View your current debts
            get-notifications                          : View your notifications
            payed <amount> <username>                  : Record payment from a friend
            get-friends                                : View your friends list
            get-groups                                 : View your groups list
            logout                                     : Logout from the system
            help                                       : Show this help message
            """;

    private static final int ZERO = 0;
    private static final int ONE = 1;
    private static final int REGISTER_ARGS_COUNT = 2;
    private static final int LOGIN_ARGS_COUNT = 2;
    private static final int ADD_FRIEND_ARGS_COUNT = ONE;
    private static final int MIN_CREATE_GROUP_ARGS_COUNT = 3;
    private static final int MIN_SPLIT_ARGS_COUNT = 3;
    private static final int MIN_SPLIT_GROUP_ARGS_COUNT = 3;
    private static final int PAYED_ARGS_COUNT = 2;
    private static final int NO_ARGS = ZERO;
    private static final int REASON_START_INDEX = 2;

    private final SplitWiseService service;

    public CommandExecutor(SplitWiseService service) {
        this.service = service;
    }

    /**
     * Executes a command for a specific user session.
     *
     * @param cmd         the command to execute
     * @param currentUser the currently logged in user (null if not logged in)
     * @return a ClientCommandResult containing the response and updated username
     */
    public ClientCommandResult execute(Command cmd, String currentUser) {
        return switch (cmd.command()) {
            case REGISTER -> new ClientCommandResult(register(cmd.arguments(), currentUser), currentUser);
            case LOGIN -> login(cmd.arguments(), currentUser);
            case ADD_FRIEND -> new ClientCommandResult(addFriend(cmd.arguments(), currentUser), currentUser);
            case REMOVE_FRIEND -> new ClientCommandResult(removeFriend(cmd.arguments(), currentUser), currentUser);
            case CREATE_GROUP -> new ClientCommandResult(createGroup(cmd.arguments(), currentUser), currentUser);
            case SPLIT -> new ClientCommandResult(split(cmd.arguments(), currentUser), currentUser);
            case SPLIT_GROUP -> new ClientCommandResult(splitGroup(cmd.arguments(), currentUser), currentUser);
            case GET_STATUS -> new ClientCommandResult(getStatus(cmd.arguments(), currentUser), currentUser);
            case GET_NOTIFICATIONS -> new ClientCommandResult(getNotifications(currentUser), currentUser);
            case PAYED -> new ClientCommandResult(payed(cmd.arguments(), currentUser), currentUser);
            case LOGOUT -> logout(cmd.arguments(), currentUser);
            case GET_FRIENDS -> new ClientCommandResult(getFriends(currentUser), currentUser);
            case GET_GROUPS -> new ClientCommandResult(getGroups(currentUser), currentUser);
            case HELP -> new ClientCommandResult(help(cmd.arguments(), currentUser), currentUser);
            default -> new ClientCommandResult("Unknown command. Type 'help' for available commands.", currentUser);
        };
    }

    /**
     * Result of a command execution containing the response and updated session state.
     */
    public record ClientCommandResult(String response, String currentUser) {
    }

    private String register(String[] args, String currentUser) {
        if (args.length != REGISTER_ARGS_COUNT) {
            return String.format(INVALID_ARGS_COUNT_MESSAGE_FORMAT, REGISTER, REGISTER_ARGS_COUNT,
                    REGISTER + " <username> <password>");
        }

        try {
            service.register(args[ZERO], args[ONE]);
            return "User " + args[ZERO] + " successfully registered";
        } catch (Exception e) {
            return "Registration failed: " + e.getMessage();
        }
    }

    private ClientCommandResult login(String[] args, String currentUser) {
        if (args.length != LOGIN_ARGS_COUNT) {
            return new ClientCommandResult(
                    String.format(INVALID_ARGS_COUNT_MESSAGE_FORMAT, LOGIN, LOGIN_ARGS_COUNT,
                            LOGIN + " <username> <password>"),
                    currentUser
            );
        }

        if (currentUser != null) {
            return new ClientCommandResult(
                    "You are already logged in as " + currentUser + ". Please logout first.",
                    currentUser
            );
        }

        try {
            String notifications = service.login(args[ZERO], args[ONE]);
            return new ClientCommandResult(
                    "Successful login!\n" + notifications,
                    args[ZERO] // Set the new logged in user
            );
        } catch (Exception e) {
            return new ClientCommandResult(
                    "Login failed: " + e.getMessage(),
                    currentUser
            );
        }
    }

    private String addFriend(String[] args, String currentUser) {
        if (args.length != ADD_FRIEND_ARGS_COUNT) {
            return String.format(INVALID_ARGS_COUNT_MESSAGE_FORMAT, ADD_FRIEND, ADD_FRIEND_ARGS_COUNT,
                    ADD_FRIEND + " <username>");
        }

        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to add friends.";
        }

        try {
            service.addFriend(currentUser, args[ZERO]);
            return "Friend " + args[ZERO] + " successfully added";
        } catch (Exception e) {
            return "Failed to add friend: " + e.getMessage();
        }
    }

    private String removeFriend(String[] arguments, String currentUser) {
        if (arguments.length != ADD_FRIEND_ARGS_COUNT) {
            return String.format(INVALID_ARGS_COUNT_MESSAGE_FORMAT, REMOVE_FRIEND, ADD_FRIEND_ARGS_COUNT,
                    REMOVE_FRIEND + " <username>");
        }

        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to remove friends.";
        }

        try {
            service.removeFriend(currentUser, arguments[ZERO]);
            return "Friend " + arguments[ZERO] + " successfully removed";
        } catch (Exception e) {
            return "Failed to remove friend: " + e.getMessage();
        }
    }

    private String createGroup(String[] args, String currentUser) {
        if (args.length < MIN_CREATE_GROUP_ARGS_COUNT) {
            return String.format(INVALID_ARGS_COUNT_AT_LEAST_FORMAT, CREATE_GROUP, MIN_CREATE_GROUP_ARGS_COUNT,
                    CREATE_GROUP + " <group_name> <username1> <username2> ...");
        }

        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to create groups.";
        }

        try {
            String groupName = args[ZERO];
            String[] otherMembers = Arrays.copyOfRange(args, ONE, args.length);

            service.createGroup(currentUser, groupName, otherMembers);
            return "Group " + groupName + " successfully created";
        } catch (Exception e) {
            return "Failed to create group: " + e.getMessage();
        }
    }

    private String split(String[] args, String currentUser) {
        if (args.length < MIN_SPLIT_ARGS_COUNT) {
            return String.format(INVALID_ARGS_COUNT_AT_LEAST_FORMAT, SPLIT, MIN_SPLIT_ARGS_COUNT,
                    SPLIT + " <amount> <username> <reason_for_payment>");
        }

        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to split amounts.";
        }

        try {
            double amount = Double.parseDouble(args[ZERO]);
            String friendUsername = args[ONE];

            StringBuilder reason = new StringBuilder();
            for (int i = REASON_START_INDEX; i < args.length; i++) {
                if (i > REASON_START_INDEX) {
                    reason.append(" ");
                }
                reason.append(args[i]);
            }

            return service.split(currentUser, friendUsername, amount, reason.toString());
        } catch (NumberFormatException e) {
            return "Invalid amount format. Please provide a valid number.";
        } catch (Exception e) {
            return "Failed to split amount: " + e.getMessage();
        }
    }

    private String splitGroup(String[] args, String currentUser) {
        if (args.length < MIN_SPLIT_GROUP_ARGS_COUNT) {
            return String.format(INVALID_ARGS_COUNT_AT_LEAST_FORMAT, SPLIT_GROUP, MIN_SPLIT_GROUP_ARGS_COUNT,
                    SPLIT_GROUP + " <amount> <group_name> <reason_for_payment>");
        }

        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to split amounts in groups.";
        }

        try {
            double amount = Double.parseDouble(args[ZERO]);
            String groupName = args[ONE];

            StringBuilder reason = new StringBuilder();
            for (int i = REASON_START_INDEX; i < args.length; i++) {
                if (i > REASON_START_INDEX) {
                    reason.append(" ");
                }
                reason.append(args[i]);
            }

            return service.splitGroup(currentUser, groupName, amount, reason.toString());
        } catch (NumberFormatException e) {
            return "Invalid amount format. Please provide a valid number.";
        } catch (Exception e) {
            return "Failed to split amount in group: " + e.getMessage();
        }
    }

    private String getStatus(String[] args, String currentUser) {
        if (args.length != NO_ARGS) {
            return String.format(INVALID_ARGS_COUNT_MESSAGE_FORMAT, GET_STATUS, NO_ARGS, GET_STATUS);
        }

        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to get status.";
        }

        try {
            return service.getStatus(currentUser);
        } catch (Exception e) {
            return "Failed to get status: " + e.getMessage();
        }
    }

    private String getNotifications(String currentUser) {
        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to view notifications.";
        }

        try {
            return service.getNotifications(currentUser);
        } catch (Exception e) {
            return "Failed to get notifications: " + e.getMessage();
        }
    }

    private String payed(String[] args, String currentUser) {
        if (args.length != PAYED_ARGS_COUNT) {
            return String.format(INVALID_ARGS_COUNT_MESSAGE_FORMAT, PAYED, PAYED_ARGS_COUNT,
                    PAYED + " <amount> <username>");
        }

        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to record payments.";
        }

        try {
            double amount = Double.parseDouble(args[ZERO]);
            String friendUsername = args[ONE];
            return service.payed(currentUser, friendUsername, amount);
        } catch (NumberFormatException e) {
            return "Invalid amount format. Please provide a valid number.";
        } catch (Exception e) {
            return "Failed to record payment: " + e.getMessage();
        }
    }

    private ClientCommandResult logout(String[] args, String currentUser) {
        if (args.length != NO_ARGS) {
            return new ClientCommandResult(
                    String.format(INVALID_ARGS_COUNT_MESSAGE_FORMAT, LOGOUT, NO_ARGS, LOGOUT),
                    currentUser
            );
        }

        if (!isLoggedIn(currentUser)) {
            return new ClientCommandResult("You are not logged in.", currentUser);
        }

        try {
            service.logout(currentUser);
            String user = currentUser;
            return new ClientCommandResult(
                    "User " + user + " successfully logged out",
                    null // Clear the logged-in user
            );
        } catch (Exception e) {
            return new ClientCommandResult(
                    "Failed to logout: " + e.getMessage(),
                    currentUser
            );
        }
    }

    private String getFriends(String currentUser) {
        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to view your friends.";
        }

        try {
            return service.getFriends(currentUser);
        } catch (Exception e) {
            return "Failed to get friends: " + e.getMessage();
        }
    }

    private String getGroups(String currentUser) {
        if (!isLoggedIn(currentUser)) {
            return "You must be logged in to view your groups.";
        }

        try {
            return service.getGroups(currentUser);
        } catch (Exception e) {
            return "Failed to get groups: " + e.getMessage();
        }
    }

    private String help(String[] args, String currentUser) {
        return HELP_MESSAGE;
    }

    private boolean isLoggedIn(String currentUser) {
        return currentUser != null;
    }

    /**
     * Handles client disconnection by logging out the user if they were logged in.
     *
     * @param currentUser the currently logged in user (null if not logged in)
     */
    public void handleClientDisconnect(String currentUser) {
        if (currentUser != null) {
            try {
                service.logout(currentUser);
                System.out.println("User " + currentUser + " automatically logged out due to disconnection");
            } catch (Exception e) {
                System.err.println("Error logging out user " + currentUser + " on disconnect: " + e.getMessage());
            }
        }
    }
}

