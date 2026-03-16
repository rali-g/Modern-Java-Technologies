package bg.sofia.uni.fmi.mjt.news.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class NewsApiExceptionTest {

    @Test
    void testConstructorWithMessageAndCode() {
        NewsApiException exception = new NewsApiException("Test message", "testCode");
        assertEquals("Test message", exception.getMessage());
        assertEquals("testCode", exception.getErrorCode());
    }

    @Test
    void testConstructorWithMessageCodeAndCause() {
        Throwable cause = new RuntimeException("Cause");
        NewsApiException exception = new NewsApiException("Test message", "testCode", cause);
        assertEquals("Test message", exception.getMessage());
        assertEquals("testCode", exception.getErrorCode());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testApiKeyMissingException() {
        ApiKeyMissingException exception = new ApiKeyMissingException("API key is missing");
        assertEquals("API key is missing", exception.getMessage());
        assertEquals("apiKeyMissing", exception.getErrorCode());
    }

    @Test
    void testInvalidParameterException() {
        InvalidParameterException exception = new InvalidParameterException("Invalid parameter");
        assertEquals("Invalid parameter", exception.getMessage());
        assertEquals("parameterInvalid", exception.getErrorCode());
    }

    @Test
    void testRateLimitException() {
        RateLimitException exception = new RateLimitException("Rate limit exceeded");
        assertEquals("Rate limit exceeded", exception.getMessage());
        assertEquals("rateLimited", exception.getErrorCode());
    }

    @Test
    void testUnauthorizedException() {
        UnauthorizedException exception = new UnauthorizedException("Unauthorized access");
        assertEquals("Unauthorized access", exception.getMessage());
        assertEquals("apiKeyInvalid", exception.getErrorCode());
    }

    @Test
    void testServerErrorException() {
        ServerErrorException exception = new ServerErrorException("Server error");
        assertEquals("Server error", exception.getMessage());
        assertEquals("serverError", exception.getErrorCode());
    }

    @Test
    void testNewsApiExceptionInheritance() {
        Exception exception = new ApiKeyMissingException("Test");
        assertNotNull(exception);
    }
}

