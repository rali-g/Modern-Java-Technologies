package bg.sofia.uni.fmi.mjt.order.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record Order(String id, LocalDate date, String product, Category category, double price,
                    int quantity, double totalSales, String customerName, String customerLocation,
                    PaymentMethod paymentMethod, Status status) {
    private static final String DELIMITER = ",";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yy");
    private static final int EXPECTED_FIELDS = 11;

    public static Order of(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Input line cannot be null or blank");
        }
        String[] parts = line.split(DELIMITER);
        if (parts.length != EXPECTED_FIELDS) {
            throw new IllegalArgumentException("Input line must have exactly 11 fields");
        }
        int index = 0;
        String id = parts[index++];
        LocalDate date = LocalDate.parse(parts[index++], FORMATTER);
        String product = parts[index++];
        Category category = Category.valueOf(normalizeEnumName(parts[index++]));
        double price = Double.parseDouble(parts[index++]);
        int quantity = Integer.parseInt(parts[index++]);
        double totalSales = Double.parseDouble(parts[index++]);
        String customerName = parts[index++];
        String customerLocation = parts[index++];
        PaymentMethod paymentMethod = PaymentMethod.valueOf(normalizeEnumName(parts[index++]));
        Status status = Status.valueOf(normalizeEnumName(parts[index]));

        return new Order(id, date, product, category, price, quantity, totalSales,
                customerName, customerLocation, paymentMethod, status);
    }

    private static String normalizeEnumName(String value) {
        return value.toUpperCase().replace(" ", "_");
    }
}

