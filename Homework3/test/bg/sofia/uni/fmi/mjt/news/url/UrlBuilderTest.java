package bg.sofia.uni.fmi.mjt.news.url;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UrlBuilderTest {

    @Test
    void testSimpleUrl() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .build();

        assertEquals("https://example.com", url);
    }

    @Test
    void testUrlWithPath() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .path("/api/v1/users")
                .build();

        assertEquals("https://example.com/api/v1/users", url);
    }

    @Test
    void testUrlWithPathWithoutLeadingSlash() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .path("api/v1/users")
                .build();

        assertEquals("https://example.com/api/v1/users", url);
    }

    @Test
    void testUrlWithSingleQueryParam() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .addQueryParam("key", "value")
                .build();

        assertEquals("https://example.com?key=value", url);
    }

    @Test
    void testUrlWithMultipleQueryParams() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .addQueryParam("key1", "value1")
                .addQueryParam("key2", "value2")
                .build();

        assertEquals("https://example.com?key1=value1&key2=value2", url);
    }

    @Test
    void testUrlWithPathAndQueryParams() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .path("/api/search")
                .addQueryParam("q", "test")
                .addQueryParam("limit", 10)
                .build();

        assertEquals("https://example.com/api/search?q=test&limit=10", url);
    }

    @Test
    void testUrlWithSpecialCharactersInQueryParam() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .addQueryParam("q", "hello world")
                .build();

        assertTrue(url.contains("hello+world") || url.contains("hello%20world"));
    }

    @Test
    void testUrlWithNullQueryParamValue() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .addQueryParam("key1", "value1")
                .addQueryParam("key2", null)
                .addQueryParam("key3", "value3")
                .build();

        assertEquals("https://example.com?key1=value1&key3=value3", url);
    }

    @Test
    void testUrlWithEmptyQueryParamValue() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .addQueryParam("key1", "value1")
                .addQueryParam("key2", "")
                .addQueryParam("key3", "value3")
                .build();

        assertEquals("https://example.com?key1=value1&key3=value3", url);
    }

    @Test
    void testUrlWithCustomScheme() {
        String url = UrlBuilder.create()
                .scheme("http")
                .domain("example.com")
                .build();

        assertEquals("http://example.com", url);
    }

    @Test
    void testUrlWithoutDomainThrowsException() {
        UrlBuilder builder = UrlBuilder.create()
                .path("/api/test");

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void testNewsApiUrl() {
        String url = UrlBuilder.create()
                .domain("newsapi.org")
                .path("/v2/top-headlines")
                .addQueryParam("q", "bitcoin")
                .addQueryParam("category", "business")
                .addQueryParam("apiKey", "test-key")
                .build();

        assertEquals("https://newsapi.org/v2/top-headlines?q=bitcoin&category=business&apiKey=test-key", url);
    }

    @Test
    void testUrlWithIntegerQueryParam() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .addQueryParam("page", 1)
                .addQueryParam("pageSize", 20)
                .build();

        assertEquals("https://example.com?page=1&pageSize=20", url);
    }

    @Test
    void testQueryParamsOrder() {
        String url = UrlBuilder.create()
                .domain("example.com")
                .addQueryParam("a", "1")
                .addQueryParam("b", "2")
                .addQueryParam("c", "3")
                .build();

        assertEquals("https://example.com?a=1&b=2&c=3", url);
    }
}

