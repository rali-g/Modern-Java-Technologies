package bg.sofia.uni.fmi.mjt.news.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class SourceTest {

    @Test
    void testDefaultConstructor() {
        Source source = new Source();
        assertNull(source.getId());
        assertNull(source.getName());
    }

    @Test
    void testParameterizedConstructor() {
        Source source = new Source("bbc-news", "BBC News");
        assertEquals("bbc-news", source.getId());
        assertEquals("BBC News", source.getName());
    }

    @Test
    void testSettersAndGetters() {
        Source source = new Source();
        source.setId("cnn");
        source.setName("CNN");

        assertEquals("cnn", source.getId());
        assertEquals("CNN", source.getName());
    }

    @Test
    void testEqualsWithSameObject() {
        Source source = new Source("nbc", "NBC News");
        assertEquals(source, source);
    }

    @Test
    void testEqualsWithEqualObjects() {
        Source source1 = new Source("abc", "ABC News");
        Source source2 = new Source("abc", "ABC News");
        assertEquals(source1, source2);
    }

    @Test
    void testEqualsWithDifferentObjects() {
        Source source1 = new Source("fox", "Fox News");
        Source source2 = new Source("msnbc", "MSNBC");
        assertNotEquals(source1, source2);
    }

    @Test
    void testHashCodeConsistency() {
        Source source1 = new Source("reuters", "Reuters");
        Source source2 = new Source("reuters", "Reuters");
        assertEquals(source1.hashCode(), source2.hashCode());
    }

    @Test
    void testToString() {
        Source source = new Source("test-id", "Test Name");
        assertNotNull(source.toString());
    }
}

