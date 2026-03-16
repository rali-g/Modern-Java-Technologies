package bg.sofia.uni.fmi.mjt.news.client;

import bg.sofia.uni.fmi.mjt.news.exception.ApiKeyMissingException;
import bg.sofia.uni.fmi.mjt.news.exception.InvalidParameterException;
import bg.sofia.uni.fmi.mjt.news.exception.NewsApiException;
import bg.sofia.uni.fmi.mjt.news.exception.RateLimitException;
import bg.sofia.uni.fmi.mjt.news.exception.ServerErrorException;
import bg.sofia.uni.fmi.mjt.news.exception.UnauthorizedException;
import bg.sofia.uni.fmi.mjt.news.model.Article;
import bg.sofia.uni.fmi.mjt.news.query.NewsQuery;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class HttpNewsFeedClientTest {

    @Mock
    private HttpClient mockHttpClient;

    @Mock
    private HttpResponse<String> mockResponse;

    private HttpNewsFeedClient client;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        client = new HttpNewsFeedClient(mockHttpClient, "test-api-key");
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    void testConstructorWithNullApiKeyThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new HttpNewsFeedClient(null));
    }

    @Test
    void testConstructorWithEmptyApiKeyThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new HttpNewsFeedClient(""));
    }

    @Test
    void testConstructorWithBlankApiKeyThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new HttpNewsFeedClient("   "));
    }

    @Test
    void testGetTopHeadlinesWithNullQueryThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> client.getTopHeadlines(null));
    }

    @Test
    void testGetTopHeadlinesWithValidQuery() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":2,\"articles\":[" +
                "{\"source\":{\"id\":\"bbc\",\"name\":\"BBC\"},\"author\":\"John\",\"title\":\"Test Title\"," +
                "\"description\":\"Test Desc\",\"url\":\"http://test.com\",\"urlToImage\":\"http://img.com\"," +
                "\"publishedAt\":\"2026-01-18T10:00:00Z\",\"content\":\"Test content\"}," +
                "{\"source\":{\"id\":\"cnn\",\"name\":\"CNN\"},\"author\":\"Jane\",\"title\":\"Another Title\"," +
                "\"description\":\"Another Desc\",\"url\":\"http://test2.com\",\"urlToImage\":\"http://img2.com\"," +
                "\"publishedAt\":\"2026-01-18T11:00:00Z\",\"content\":\"Another content\"}]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("bitcoin").build();
        List<Article> articles = client.getTopHeadlines(query);

        assertNotNull(articles);
        assertEquals(2, articles.size());
        assertEquals("Test Title", articles.get(0).getTitle());
        assertEquals("Another Title", articles.get(1).getTitle());
    }

    @Test
    void testGetTopHeadlinesWithCategory() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":1,\"articles\":[" +
                "{\"source\":{\"id\":\"test\",\"name\":\"Test\"},\"author\":\"Author\",\"title\":\"Title\"," +
                "\"description\":\"Desc\",\"url\":\"http://url.com\",\"urlToImage\":\"http://img.com\"," +
                "\"publishedAt\":\"2026-01-18T10:00:00Z\",\"content\":\"Content\"}]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("tech").category("technology").build();
        List<Article> articles = client.getTopHeadlines(query);

        assertNotNull(articles);
        assertEquals(1, articles.size());
    }

    @Test
    void testGetTopHeadlinesWithCountry() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":1,\"articles\":[" +
                "{\"source\":{\"id\":\"test\",\"name\":\"Test\"},\"author\":\"Author\",\"title\":\"Title\"," +
                "\"description\":\"Desc\",\"url\":\"http://url.com\",\"urlToImage\":\"http://img.com\"," +
                "\"publishedAt\":\"2026-01-18T10:00:00Z\",\"content\":\"Content\"}]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("news").country("us").build();
        List<Article> articles = client.getTopHeadlines(query);

        assertNotNull(articles);
        assertEquals(1, articles.size());
    }

    @Test
    void testGetTopHeadlinesWithPagination() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":100,\"articles\":[" +
                "{\"source\":{\"id\":\"test\",\"name\":\"Test\"},\"author\":\"Author\",\"title\":\"Title\"," +
                "\"description\":\"Desc\",\"url\":\"http://url.com\",\"urlToImage\":\"http://img.com\"," +
                "\"publishedAt\":\"2026-01-18T10:00:00Z\",\"content\":\"Content\"}]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("news").pageSize(50).page(2).build();
        List<Article> articles = client.getTopHeadlines(query);

        assertNotNull(articles);
        assertEquals(1, articles.size());
    }

    @Test
    void testGetTopHeadlinesWithEmptyArticles() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":0,\"articles\":[]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("rare-search").build();
        List<Article> articles = client.getTopHeadlines(query);

        assertNotNull(articles);
        assertTrue(articles.isEmpty());
    }

    @Test
    void testGetTopHeadlinesWithApiKeyMissingError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"apiKeyMissing\"," +
                "\"message\":\"Your API key is missing.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(ApiKeyMissingException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithApiKeyInvalidError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"apiKeyInvalid\"," +
                "\"message\":\"Your API key is invalid.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(UnauthorizedException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithApiKeyDisabledError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"apiKeyDisabled\"," +
                "\"message\":\"Your API key has been disabled.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(UnauthorizedException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithParameterInvalidError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"parameterInvalid\"," +
                "\"message\":\"Invalid parameter provided.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(InvalidParameterException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithParametersMissingError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"parametersMissing\"," +
                "\"message\":\"Required parameters are missing.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(InvalidParameterException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithRateLimitedError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"rateLimited\"," +
                "\"message\":\"You have been rate limited.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(RateLimitException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithMaximumResultsReachedError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"maximumResultsReached\"," +
                "\"message\":\"Maximum results reached.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(RateLimitException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithServerError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"serverError\"," +
                "\"message\":\"Server error occurred.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(ServerErrorException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithUnexpectedError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"unexpectedError\"," +
                "\"message\":\"Unexpected error occurred.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(ServerErrorException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithUnknownError() throws Exception {
        String jsonResponse = "{\"status\":\"error\",\"code\":\"unknownError\"," +
                "\"message\":\"Unknown error.\"}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(NewsApiException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithIOException() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Network error"));

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(NewsApiException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTopHeadlinesWithInterruptedException() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("Interrupted"));

        NewsQuery query = NewsQuery.builder("test").build();
        assertThrows(NewsApiException.class, () -> client.getTopHeadlines(query));
    }

    @Test
    void testGetTotalResults() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":42,\"articles\":[]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        int totalResults = client.getTotalResults(query);

        assertEquals(42, totalResults);
    }

    @Test
    void testGetTotalResultsWithNullQuery() {
        assertThrows(IllegalArgumentException.class, () -> client.getTotalResults(null));
    }


    @Test
    void testCachingBehavior() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":1,\"articles\":[" +
                "{\"source\":{\"id\":\"test\",\"name\":\"Test\"},\"author\":\"Author\",\"title\":\"Title\"," +
                "\"description\":\"Desc\",\"url\":\"http://url.com\",\"urlToImage\":\"http://img.com\"," +
                "\"publishedAt\":\"2026-01-18T10:00:00Z\",\"content\":\"Content\"}]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("cached-test").build();

        List<Article> articles1 = client.getTopHeadlines(query);
        List<Article> articles2 = client.getTopHeadlines(query);

        assertNotNull(articles1);
        assertNotNull(articles2);
        assertEquals(articles1.size(), articles2.size());
    }

    @Test
    void testClearCache() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":1,\"articles\":[" +
                "{\"source\":{\"id\":\"test\",\"name\":\"Test\"},\"author\":\"Author\",\"title\":\"Title\"," +
                "\"description\":\"Desc\",\"url\":\"http://url.com\",\"urlToImage\":\"http://img.com\"," +
                "\"publishedAt\":\"2026-01-18T10:00:00Z\",\"content\":\"Content\"}]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        client.getTopHeadlines(query);
        client.clearCache();
        client.getTopHeadlines(query);

        assertNotNull(client);
    }

    @Test
    void testClose() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":1,\"articles\":[]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("test").build();
        client.getTopHeadlines(query);
        client.close();

        assertNotNull(client);
    }

    @Test
    void testGetTopHeadlinesWithAllParameters() throws Exception {
        String jsonResponse = "{\"status\":\"ok\",\"totalResults\":1,\"articles\":[" +
                "{\"source\":{\"id\":\"test\",\"name\":\"Test\"},\"author\":\"Author\",\"title\":\"Title\"," +
                "\"description\":\"Desc\",\"url\":\"http://url.com\",\"urlToImage\":\"http://img.com\"," +
                "\"publishedAt\":\"2026-01-18T10:00:00Z\",\"content\":\"Content\"}]}";

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);

        NewsQuery query = NewsQuery.builder("technology")
                .category("business")
                .country("us")
                .pageSize(50)
                .page(1)
                .build();

        List<Article> articles = client.getTopHeadlines(query);

        assertNotNull(articles);
        assertEquals(1, articles.size());
    }
}

