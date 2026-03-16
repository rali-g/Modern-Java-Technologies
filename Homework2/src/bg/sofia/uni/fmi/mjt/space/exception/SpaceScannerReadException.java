package bg.sofia.uni.fmi.mjt.space.exception;

public class SpaceScannerReadException extends RuntimeException {
    public SpaceScannerReadException(String message) {
        super(message);
    }

    public SpaceScannerReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
