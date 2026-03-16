package bg.sofia.uni.fmi.mjt.order.analyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.order.domain.Category;
import bg.sofia.uni.fmi.mjt.order.domain.Order;
import bg.sofia.uni.fmi.mjt.order.domain.PaymentMethod;

class OrderAnalyzerImplTest {
    OrderAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        List<Order> orders = List.of(
                Order.of("ORD001,15-11-25,Laptop,ELECTRONICS,1299.99," +
                        "2,2599.98,Pavel,New York,CREDIT_CARD,COMPLETED"),
                Order.of("ORD002,15-11-25,T-Shirt,CLOTHING,29.99," +
                        "5,149.95,Pavel,Los Angeles,PAYPAL,PENDING"),
                Order.of("ORD003,05-09-25,Running Shoes,FOOTWEAR," +
                        "89.99,1,89.99,Pavel,Chicago,DEBIT_CARD,CANCELLED"),
                Order.of("ORD004,12-08-25,Coffee Maker,HOME_APPLIANCES," +
                        "149.50,3,448.50,Rali,Houston,AMAZON_PAY,COMPLETED"),
                Order.of("ORD005,22-07-25,The Great Gatsby,ELECTRONICS,15.99," +
                        "10,159.90,Rali,New York,GIFT_CARD,COMPLETED")
        );

        analyzer = new OrderAnalyzerImpl(orders);
    }

    @Test
    void testOrdersByCustomer() {
        assertEquals(3, analyzer.ordersByCustomer("Pavel").size());
        assertEquals(2, analyzer.ordersByCustomer("Rali").size());
        assertEquals(0, analyzer.ordersByCustomer("NonExisting").size());
    }

    @Test
    void testDateWithMostOrders() {
        assertEquals(LocalDate.of(2025, 11, 15), analyzer.dateWithMostOrders().getKey());
    }

    @Test
    void testEmptyDateWithMostOrders() {
        OrderAnalyzer emptyAnalyzer = new OrderAnalyzerImpl(List.of());
        assertNull(emptyAnalyzer.dateWithMostOrders());
    }

    @Test
    void testTopNMostOrderedProducts() {
        List<String> topProducts = analyzer.topNMostOrderedProducts(2);
        assertEquals(2, topProducts.size());
        assertEquals("Coffee Maker", topProducts.get(0));
        assertEquals("Laptop", topProducts.get(1));
    }

    @Test
    void testTopNMostOrderedProductsWithNZero() {
        List<String> topProducts = analyzer.topNMostOrderedProducts(0);
        assertEquals(0, topProducts.size());
    }

    @Test
    void testTopNMostOrderedProductsWithNNegative() {
        assertThrows(IllegalArgumentException.class, () -> analyzer.topNMostOrderedProducts(-1));
    }

    @Test
    void testRevenueByCategory() {
        assertEquals(2759.88, analyzer.revenueByCategory().get(Category.ELECTRONICS));
        assertEquals(149.95, analyzer.revenueByCategory().get(Category.CLOTHING));
        assertEquals(89.99, analyzer.revenueByCategory().get(Category.FOOTWEAR));
        assertEquals(448.50, analyzer.revenueByCategory().get(Category.HOME_APPLIANCES));
    }

    @Test
    void testSuspiciousCustomers() {
        assertEquals(0, analyzer.suspiciousCustomers().size());
    }

    @Test
    void testMostUsedPaymentMethodForCategory() {
        assertEquals(PaymentMethod.CREDIT_CARD, analyzer.mostUsedPaymentMethodForCategory().get(Category.ELECTRONICS));
        assertEquals(PaymentMethod.PAYPAL, analyzer.mostUsedPaymentMethodForCategory().get(Category.CLOTHING));
        assertEquals(PaymentMethod.DEBIT_CARD, analyzer.mostUsedPaymentMethodForCategory().get(Category.FOOTWEAR));
        assertEquals(PaymentMethod.AMAZON_PAY, analyzer.mostUsedPaymentMethodForCategory().get(Category.HOME_APPLIANCES));
    }

    @Test
    void testMostOrderedPaymentMethosEmpty() {
        OrderAnalyzer emptyAnalyzer = new OrderAnalyzerImpl(List.of());
        var mostUsed = emptyAnalyzer.mostUsedPaymentMethodForCategory();
        assertEquals(0, mostUsed.size());
    }

    @Test
    void testLocationWithMostOrders() {
        assertEquals("New York", analyzer.locationWithMostOrders());
    }

    @Test
    void testEmptyLocationWithMostOrders() {
        OrderAnalyzer emptyAnalyzer = new OrderAnalyzerImpl(List.of());
        assertNull(emptyAnalyzer.locationWithMostOrders());
    }

    @Test
    void testGroupByCategoryAndStatus() {
        var grouped = analyzer.groupByCategoryAndStatus();
        assertEquals(2, grouped.get(Category.ELECTRONICS).get(bg.sofia.uni.fmi.mjt.order.domain.Status.COMPLETED).intValue());
        assertEquals(1, grouped.get(Category.CLOTHING).get(bg.sofia.uni.fmi.mjt.order.domain.Status.PENDING).intValue());
        assertEquals(1, grouped.get(Category.FOOTWEAR).get(bg.sofia.uni.fmi.mjt.order.domain.Status.CANCELLED).intValue());
        assertEquals(1, grouped.get(Category.HOME_APPLIANCES).get(
                bg.sofia.uni.fmi.mjt.order.domain.Status.COMPLETED).intValue());
    }

    @Test
    void testGroupByCategoryAndStatusEmpty() {
        OrderAnalyzer emptyAnalyzer = new OrderAnalyzerImpl(List.of());
        var grouped = emptyAnalyzer.groupByCategoryAndStatus();
        assertEquals(0, grouped.size());
    }

    @Test
    void testAllOrders() {
        assertEquals(5, analyzer.allOrders().size());
    }
}