package bg.sofia.uni.fmi.mjt.order.loader;

import static org.junit.jupiter.api.Assertions.*;

import bg.sofia.uni.fmi.mjt.order.domain.Category;
import bg.sofia.uni.fmi.mjt.order.domain.Order;
import bg.sofia.uni.fmi.mjt.order.domain.PaymentMethod;
import bg.sofia.uni.fmi.mjt.order.domain.Status;

import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.time.LocalDate;
import java.util.List;

class OrderLoaderTest {
    @Test
    void testInputFileNull() {
        assertThrows(IllegalArgumentException.class, () -> OrderLoader.load(null));
    }

    @Test
    void testLoadWithValidOrders() {
        String input = """
                header line
                ORD001,15-11-24,Laptop,ELECTRONICS,1200.50,2,2401.00,John Doe,New York,CREDIT_CARD,COMPLETED
                ORD002,16-11-24,Shirt,CLOTHING,25.99,1,25.99,Jane Smith,Los Angeles,DEBIT_CARD,PENDING
                """;

        List<Order> orders = OrderLoader.load(new StringReader(input));

        assertEquals(2, orders.size());

        Order firstOrder = orders.getFirst();
        assertEquals("ORD001", firstOrder.id());
        assertEquals(LocalDate.of(2024, 11, 15), firstOrder.date());
        assertEquals("Laptop", firstOrder.product());
        assertEquals(Category.ELECTRONICS, firstOrder.category());
        assertEquals(1200.50, firstOrder.price());
        assertEquals(2, firstOrder.quantity());
        assertEquals(2401.00, firstOrder.totalSales());
        assertEquals("John Doe", firstOrder.customerName());
        assertEquals("New York", firstOrder.customerLocation());
        assertEquals(PaymentMethod.CREDIT_CARD, firstOrder.paymentMethod());
        assertEquals(Status.COMPLETED, firstOrder.status());
    }

    @Test
    void testLoadWithBlankLines() {
        String input = """
                header
                ORD001,15-11-24,Laptop,ELECTRONICS,1200.50,2,2401.00,John Doe,New York,CREDIT_CARD,COMPLETED
                
                ORD002,16-11-24,Shirt,CLOTHING,25.99,1,25.99,Jane Smith,Los Angeles,DEBIT_CARD,PENDING
                
                """;

        List<Order> orders = OrderLoader.load(new StringReader(input));

        assertEquals(2, orders.size());
    }

    @Test
    void testLoadWithEmptyFile() {
        String input = "header\n";

        List<Order> orders = OrderLoader.load(new StringReader(input));

        assertTrue(orders.isEmpty());
    }

    @Test
    void testLoadWithOnlyHeader() {
        String input = "header";

        List<Order> orders = OrderLoader.load(new StringReader(input));

        assertTrue(orders.isEmpty());
    }
}