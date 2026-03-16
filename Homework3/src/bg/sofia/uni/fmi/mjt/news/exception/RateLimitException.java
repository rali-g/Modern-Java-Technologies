package bg.sofia.uni.fmi.mjt.news.exception;

public class RateLimitException extends NewsApiException {
    public RateLimitException(String message) {
        super(message, "rateLimited");
    }
}

