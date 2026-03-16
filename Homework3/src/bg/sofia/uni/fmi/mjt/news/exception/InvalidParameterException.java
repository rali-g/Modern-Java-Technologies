package bg.sofia.uni.fmi.mjt.news.exception;

public class InvalidParameterException extends NewsApiException {
    public InvalidParameterException(String message) {
        super(message, "parameterInvalid");
    }
}

