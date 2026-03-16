package bg.sofia.uni.fmi.mjt.news.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NewsResponseTest {

    @Test
    void testDefaultConstructor() {
        NewsResponse response = new NewsResponse();
        assertNull(response.getStatus());
        assertNull(response.getTotalResults());
        assertNull(response.getArticles());
        assertNull(response.getCode());
        assertNull(response.getMessage());
    }

    @Test
    void testSuccessConstructor() {
        List<Article> articles = new ArrayList<>();
        articles.add(new Article());

        NewsResponse response = new NewsResponse("ok", 10, articles);

        assertEquals("ok", response.getStatus());
        assertEquals(10, response.getTotalResults());
        assertEquals(articles, response.getArticles());
        assertFalse(response.isError());
    }

    @Test
    void testErrorConstructor() {
        NewsResponse response = new NewsResponse("error", "apiKeyMissing", "API key is missing");

        assertEquals("error", response.getStatus());
        assertEquals("apiKeyMissing", response.getCode());
        assertEquals("API key is missing", response.getMessage());
        assertTrue(response.isError());
    }

    @Test
    void testSettersAndGetters() {
        NewsResponse response = new NewsResponse();
        List<Article> articles = new ArrayList<>();

        response.setStatus("ok");
        response.setTotalResults(5);
        response.setArticles(articles);
        response.setCode(null);
        response.setMessage(null);

        assertEquals("ok", response.getStatus());
        assertEquals(5, response.getTotalResults());
        assertEquals(articles, response.getArticles());
        assertNull(response.getCode());
        assertNull(response.getMessage());
    }

    @Test
    void testIsErrorWithErrorStatus() {
        NewsResponse response = new NewsResponse();
        response.setStatus("error");
        assertTrue(response.isError());
    }

    @Test
    void testIsErrorWithOkStatus() {
        NewsResponse response = new NewsResponse();
        response.setStatus("ok");
        assertFalse(response.isError());
    }

    @Test
    void testIsErrorWithNullStatus() {
        NewsResponse response = new NewsResponse();
        assertFalse(response.isError());
    }

    @Test
    void testEqualsWithSameObject() {
        NewsResponse response = new NewsResponse();
        assertEquals(response, response);
    }

    @Test
    void testEqualsWithEqualObjects() {
        List<Article> articles = new ArrayList<>();
        NewsResponse response1 = new NewsResponse("ok", 1, articles);
        NewsResponse response2 = new NewsResponse("ok", 1, articles);
        assertEquals(response1, response2);
    }

    @Test
    void testHashCodeConsistency() {
        List<Article> articles = new ArrayList<>();
        NewsResponse response1 = new NewsResponse("ok", 1, articles);
        NewsResponse response2 = new NewsResponse("ok", 1, articles);
        assertEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    void testToString() {
        NewsResponse response = new NewsResponse();
        assertNotNull(response.toString());
    }
}

