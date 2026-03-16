package bg.sofia.uni.fmi.mjt.order.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.format.DateTimeParseException;

import org.junit.jupiter.api.Test;

class OrderInvalidTest {

    @Test
    void testNullLine() {
        assertThrows(IllegalArgumentException.class, () -> Order.of(null));
    }

    @Test
    void testInvalidLineFormat() {
        String invalidLine = "ORD123,2025-11-30 12:34:56,CUST456";
        assertThrows(IllegalArgumentException.class, () -> Order.of(invalidLine));
    }

    @Test
    void testBlankLine() {
        String blankLine = "   ";
        assertThrows(IllegalArgumentException.class, () -> Order.of(blankLine));
    }

    @Test
    void testInvalidDateFormat() {
        String invalidDateLine = "ORD001,invalid-date,Laptop,ELECTRONICS,1299.99," +
                "2,2599.98,John Doe,New York,CREDIT_CARD,COMPLETED";
        assertThrows(DateTimeParseException.class, () -> Order.of(invalidDateLine));
    }

    @Test
    void testInvalidCategory() {
        String invalidCategoryLine = "ORD001,15-11-25,Laptop,raliCategory," +
                "1299.99,2,2599.98,John Doe,New York,CREDIT_CARD,COMPLETED";
        assertThrows(IllegalArgumentException.class, () -> Order.of(invalidCategoryLine));
    }

    @Test
    void testInvalidPaymentMethod() {
        String invalidPaymentMethodLine = "OORD001,15-11-25,Laptop,ELECTRONICS,1299.99," +
                "2,2599.98,John Doe,New York,raliCard,COMPLETED";
        assertThrows(IllegalArgumentException.class, () -> Order.of(invalidPaymentMethodLine));
    }

    @Test
    void testInvalidStatus() {
        String invalidStatusLine = "ORD001,15-11-25,Laptop,ELECTRONICS,1299.99,2,2599.98," +
                "John Doe,New York,CREDIT_CARD,not-completed";
        assertThrows(IllegalArgumentException.class, () -> Order.of(invalidStatusLine));
    }

    @Test
    void invalidIntegerField() {
        String invalidIntegerLine = "ORD001,15-11-25,Laptop,ELECTRONICS,1299.99," +
                "two,2599.98,John Doe,New York,CREDIT_CARD,COMPLETED";
        assertThrows(NumberFormatException.class, () -> Order.of(invalidIntegerLine));
    }

    @Test
    void invalidDoubleField() {
        String invalidDoubleLine = "ORD001,15-11-25,Laptop,ELECTRONICS,one-thousand," +
                "2,2599.98,John Doe,New York,CREDIT_CARD,COMPLETED";
        assertThrows(NumberFormatException.class, () -> Order.of(invalidDoubleLine));
    }
}