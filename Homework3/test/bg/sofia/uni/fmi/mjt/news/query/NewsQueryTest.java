package bg.sofia.uni.fmi.mjt.news.query;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NewsQueryTest {

    @Test
    void testBuilderWithKeywordsOnly() {
        NewsQuery query = NewsQuery.builder("bitcoin").build();

        assertNotNull(query);
        assertEquals("bitcoin", query.getKeywords());
        assertNull(query.getCategory());
        assertNull(query.getCountry());
        assertNull(query.getPageSize());
        assertNull(query.getPage());
    }

    @Test
    void testBuilderWithAllParameters() {
        NewsQuery query = NewsQuery.builder("technology")
                .category("business")
                .country("us")
                .pageSize(50)
                .page(2)
                .build();

        assertEquals("technology", query.getKeywords());
        assertEquals("business", query.getCategory());
        assertEquals("us", query.getCountry());
        assertEquals(50, query.getPageSize());
        assertEquals(2, query.getPage());
    }

    @Test
    void testBuilderWithNullKeywordsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> NewsQuery.builder(null));
    }

    @Test
    void testBuilderWithEmptyKeywordsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> NewsQuery.builder(""));
    }

    @Test
    void testBuilderWithBlankKeywordsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> NewsQuery.builder("   "));
    }

    @Test
    void testBuilderWithInvalidPageSizeTooSmall() {
        assertThrows(IllegalArgumentException.class, () ->
                NewsQuery.builder("test").pageSize(0).build());
    }

    @Test
    void testBuilderWithInvalidPageSizeTooLarge() {
        assertThrows(IllegalArgumentException.class, () ->
                NewsQuery.builder("test").pageSize(101).build());
    }

    @Test
    void testBuilderWithMinimumPageSize() {
        NewsQuery query = NewsQuery.builder("test").pageSize(1).build();
        assertEquals(1, query.getPageSize());
    }

    @Test
    void testBuilderWithMaximumPageSize() {
        NewsQuery query = NewsQuery.builder("test").pageSize(100).build();
        assertEquals(100, query.getPageSize());
    }

    @Test
    void testBuilderWithInvalidPageNumber() {
        assertThrows(IllegalArgumentException.class, () ->
                NewsQuery.builder("test").page(0).build());
    }

    @Test
    void testBuilderWithNegativePageNumber() {
        assertThrows(IllegalArgumentException.class, () ->
                NewsQuery.builder("test").page(-1).build());
    }

    @Test
    void testBuilderWithValidPageNumber() {
        NewsQuery query = NewsQuery.builder("test").page(1).build();
        assertEquals(1, query.getPage());
    }

    @Test
    void testEqualsWithSameObject() {
        NewsQuery query = NewsQuery.builder("test").build();
        assertEquals(query, query);
    }

    @Test
    void testEqualsWithEqualObjects() {
        NewsQuery query1 = NewsQuery.builder("test").category("business").build();
        NewsQuery query2 = NewsQuery.builder("test").category("business").build();
        assertEquals(query1, query2);
    }

    @Test
    void testHashCodeConsistency() {
        NewsQuery query1 = NewsQuery.builder("test").category("sports").build();
        NewsQuery query2 = NewsQuery.builder("test").category("sports").build();
        assertEquals(query1.hashCode(), query2.hashCode());
    }

    @Test
    void testToString() {
        NewsQuery query = NewsQuery.builder("test").build();
        assertNotNull(query.toString());
    }
}

