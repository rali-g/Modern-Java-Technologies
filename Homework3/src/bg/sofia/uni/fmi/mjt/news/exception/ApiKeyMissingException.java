package bg.sofia.uni.fmi.mjt.news.exception;

public class ApiKeyMissingException extends NewsApiException {
    public ApiKeyMissingException(String message) {
        super(message, "apiKeyMissing");
    }
}

