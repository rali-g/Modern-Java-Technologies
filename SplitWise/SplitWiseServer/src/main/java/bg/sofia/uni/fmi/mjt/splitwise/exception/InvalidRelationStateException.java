package bg.sofia.uni.fmi.mjt.splitwise.exception;

public class InvalidRelationStateException extends RuntimeException {
    public InvalidRelationStateException(String message) {
        super(message);
    }

    public InvalidRelationStateException(String message, Throwable cause) {
        super(message, cause);
    }
}
