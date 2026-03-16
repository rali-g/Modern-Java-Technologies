package bg.sofia.uni.fmi.mjt.order.analyzer;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import bg.sofia.uni.fmi.mjt.order.domain.Category;
import bg.sofia.uni.fmi.mjt.order.domain.Order;
import bg.sofia.uni.fmi.mjt.order.domain.PaymentMethod;
import bg.sofia.uni.fmi.mjt.order.domain.Status;

public class OrderAnalyzerImpl implements OrderAnalyzer {
    private static final double TOTAL_SALES_THRESHOLD = 100.0;
    private static final int SUSPICIOUS_CANCELLED_ORDERS_THRESHOLD = 3;
    private final List<Order> orders;

    public OrderAnalyzerImpl(List<Order> orders) {
        this.orders = orders;
    }

    @Override
    public List<Order> allOrders() {
        return Collections.unmodifiableList(orders);
    }

    @Override
    public List<Order> ordersByCustomer(String customer) {
        if (customer == null || customer.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be null or blank");
        }
        return orders.stream().filter(order -> order.customerName().equals(customer)).toList();
    }

    @Override
    public Map.Entry<LocalDate, Long> dateWithMostOrders() {
        if (orders.isEmpty()) {
            return null;
        }
        return orders.stream().collect(Collectors.groupingBy(Order::date, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.<LocalDate, Long>comparingByValue()
                        .thenComparing(Map.Entry.<LocalDate, Long>comparingByKey().reversed()))
                .orElse(null);
    }

    @Override
    public List<String> topNMostOrderedProducts(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n cannot be negative");
        }

        if (n == 0) {
            return List.of();
        }

        Stream<Map.Entry<String, Long>> sortedProducts = orders.stream()
                .collect(Collectors.groupingBy(Order::product, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()));

        return sortedProducts
                .limit(n).map(Map.Entry::getKey).toList();
    }

    @Override
    public Map<Category, Double> revenueByCategory() {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::category,
                        Collectors.summingDouble(Order::totalSales)));
    }

    @Override
    public Set<String> suspiciousCustomers() {
        return orders.stream()
                .filter(order -> order.status() == Status.CANCELLED
                        && order.totalSales() < TOTAL_SALES_THRESHOLD)
                .collect(Collectors.groupingBy(Order::customerName, Collectors.counting()))
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue() > SUSPICIOUS_CANCELLED_ORDERS_THRESHOLD)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

    @Override
    public Map<Category, PaymentMethod> mostUsedPaymentMethodForCategory() {
        if (orders.isEmpty()) {
            return Map.of();
        }
        return orders.stream()
                .collect(Collectors.groupingBy(Order::category,
                        Collectors.groupingBy(Order::paymentMethod, Collectors.counting())))
                .entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue()
                                .entrySet()
                                .stream()
                                .max(Comparator.<Map.Entry<PaymentMethod, Long>>comparingLong(Map.Entry::getValue)
                                        .thenComparing(e -> e.getKey().name(), Comparator.reverseOrder()))
                                .orElseThrow()
                                .getKey()
                ));
    }

    @Override
    public String locationWithMostOrders() {
        if (orders.isEmpty()) {
            return null;
        }
        return orders.stream()
                .collect(Collectors.groupingBy(Order::customerLocation, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.<String, Long>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey(Comparator.reverseOrder())))
                .orElseThrow()
                .getKey();
    }

    @Override
    public Map<Category, Map<Status, Long>> groupByCategoryAndStatus() {
        if (orders.isEmpty()) {
            return Map.of();
        }
        return orders.stream()
                .collect(Collectors.groupingBy(Order::category,
                        Collectors.groupingBy(Order::status, Collectors.counting())));
    }
}
