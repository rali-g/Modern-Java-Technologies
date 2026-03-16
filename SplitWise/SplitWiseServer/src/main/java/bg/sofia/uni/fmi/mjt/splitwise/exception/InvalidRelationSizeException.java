package bg.sofia.uni.fmi.mjt.splitwise.exception;

public class InvalidRelationSizeException extends RuntimeException {
    public InvalidRelationSizeException(String message) {
        super(message);
    }

    public InvalidRelationSizeException(String message, Throwable cause) {
        super(message, cause);
    }
}
