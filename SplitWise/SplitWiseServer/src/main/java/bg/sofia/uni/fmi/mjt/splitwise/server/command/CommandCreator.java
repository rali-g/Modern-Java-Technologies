package bg.sofia.uni.fmi.mjt.splitwise.server.command;

import java.util.ArrayList;
import java.util.List;

public class CommandCreator {
    private static final char QUOTE = '"';
    private static final char SPACE = ' ';
    private static final String EMPTY_STRING = "";
    private static final int ONE = 1;
    private static final int ZERO = 0;

    public static Command newCommand(String clientInput) {
        List<String> tokens = CommandCreator.getCommandArguments(clientInput);
        String[] args = tokens.subList(ONE, tokens.size()).toArray(new String[ZERO]);

        return new Command(tokens.get(ZERO), args);
    }

    private static List<String> getCommandArguments(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();

        boolean insideQuote = false;

        for (char c : input.toCharArray()) {
            if (c == QUOTE) {
                insideQuote = !insideQuote;
            }
            if (c == SPACE && !insideQuote) {
                tokens.add(sb.toString().replace(String.valueOf(QUOTE), EMPTY_STRING));
                sb.delete(ZERO, sb.length());
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().replace(String.valueOf(QUOTE), EMPTY_STRING));

        return tokens;
    }
}