package bg.sofia.uni.fmi.mjt.splitwise.server;

import bg.sofia.uni.fmi.mjt.splitwise.server.command.CommandExecutor;
import bg.sofia.uni.fmi.mjt.splitwise.service.SplitWiseService;

public class ServerMain {
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        CommandExecutor commandExecutor = new CommandExecutor(new SplitWiseService());
        SplitwiseServer server = new SplitwiseServer(DEFAULT_PORT, commandExecutor);
        server.start();
    }
}
