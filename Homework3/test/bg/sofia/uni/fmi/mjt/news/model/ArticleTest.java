package bg.sofia.uni.fmi.mjt.news.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ArticleTest {

    @Test
    void testDefaultConstructor() {
        Article article = new Article();
        assertNull(article.getSource());
        assertNull(article.getAuthor());
        assertNull(article.getTitle());
        assertNull(article.getDescription());
        assertNull(article.getUrl());
        assertNull(article.getUrlToImage());
        assertNull(article.getPublishedAt());
        assertNull(article.getContent());
    }

    @Test
    void testParameterizedConstructor() {
        Source source = new Source("bbc", "BBC");
        Article article = new Article(
                source,
                "John Doe",
                "Test Title",
                "Test Description",
                "http://test.com",
                "http://test.com/image.jpg",
                "2026-01-18T10:00:00Z",
                "Test Content"
        );

        assertEquals(source, article.getSource());
        assertEquals("John Doe", article.getAuthor());
        assertEquals("Test Title", article.getTitle());
        assertEquals("Test Description", article.getDescription());
        assertEquals("http://test.com", article.getUrl());
        assertEquals("http://test.com/image.jpg", article.getUrlToImage());
        assertEquals("2026-01-18T10:00:00Z", article.getPublishedAt());
        assertEquals("Test Content", article.getContent());
    }

    @Test
    void testSettersAndGetters() {
        Article article = new Article();
        Source source = new Source("cnn", "CNN");

        article.setSource(source);
        article.setAuthor("Jane Smith");
        article.setTitle("News Title");
        article.setDescription("News Description");
        article.setUrl("http://news.com");
        article.setUrlToImage("http://news.com/img.png");
        article.setPublishedAt("2026-01-18T12:00:00Z");
        article.setContent("News Content");

        assertEquals(source, article.getSource());
        assertEquals("Jane Smith", article.getAuthor());
        assertEquals("News Title", article.getTitle());
        assertEquals("News Description", article.getDescription());
        assertEquals("http://news.com", article.getUrl());
        assertEquals("http://news.com/img.png", article.getUrlToImage());
        assertEquals("2026-01-18T12:00:00Z", article.getPublishedAt());
        assertEquals("News Content", article.getContent());
    }

    @Test
    void testEqualsWithSameObject() {
        Article article = new Article();
        assertEquals(article, article);
    }

    @Test
    void testEqualsWithEqualObjects() {
        Source source = new Source("test", "Test");
        Article article1 = new Article(source, "Author", "Title", "Desc", "url", "img", "date", "content");
        Article article2 = new Article(source, "Author", "Title", "Desc", "url", "img", "date", "content");
        assertEquals(article1, article2);
    }

    @Test
    void testEqualsWithDifferentObjects() {
        Article article1 = new Article(new Source("1", "One"), "A1", "T1", "D1", "u1", "i1", "d1", "c1");
        Article article2 = new Article(new Source("2", "Two"), "A2", "T2", "D2", "u2", "i2", "d2", "c2");
        assertNotEquals(article1, article2);
    }

    @Test
    void testHashCodeConsistency() {
        Source source = new Source("test", "Test");
        Article article1 = new Article(source, "A", "T", "D", "u", "i", "d", "c");
        Article article2 = new Article(source, "A", "T", "D", "u", "i", "d", "c");
        assertEquals(article1.hashCode(), article2.hashCode());
    }

    @Test
    void testToString() {
        Article article = new Article();
        assertNotNull(article.toString());
    }
}

