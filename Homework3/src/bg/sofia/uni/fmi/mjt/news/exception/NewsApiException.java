package bg.sofia.uni.fmi.mjt.news.exception;

public class NewsApiException extends Exception {
    private final String errorCode;

    public NewsApiException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public NewsApiException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}

