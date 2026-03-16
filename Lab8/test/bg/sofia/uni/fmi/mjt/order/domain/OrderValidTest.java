package bg.sofia.uni.fmi.mjt.order.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.stream.Stream;

public class OrderValidTest {

    public static Stream<Arguments> data() {
        return Stream.of(
                Arguments.of(
                        new Order(
                                "ORD001",
                                LocalDate.of(2025, 11, 15),
                                "Laptop",
                                Category.ELECTRONICS,
                                1299.99,
                                2,
                                2599.98,
                                "John Doe",
                                "New York",
                                PaymentMethod.CREDIT_CARD,
                                Status.COMPLETED
                        ),
                        "ORD001,15-11-25,Laptop,ELECTRONICS,1299.99,2,2599.98,John Doe,New York,CREDIT_CARD,COMPLETED"
                ),
                Arguments.of(
                        new Order(
                                "ORD002",
                                LocalDate.of(2025, 10, 20),
                                "T-Shirt",
                                Category.CLOTHING,
                                29.99,
                                5,
                                149.95,
                                "Jane Smith",
                                "Los Angeles",
                                PaymentMethod.PAYPAL,
                                Status.PENDING
                        ),
                        "ORD002,20-10-25,T-Shirt,CLOTHING,29.99,5,149.95,Jane Smith,Los Angeles,PAYPAL,PENDING"
                ),
                Arguments.of(
                        new Order(
                                "ORD003",
                                LocalDate.of(2025, 9, 5),
                                "Running Shoes",
                                Category.FOOTWEAR,
                                89.99,
                                1,
                                89.99,
                                "Mike Johnson",
                                "Chicago",
                                PaymentMethod.DEBIT_CARD,
                                Status.CANCELLED
                        ),
                        "ORD003,05-09-25,Running Shoes,FOOTWEAR,89.99,1,89.99,Mike Johnson,Chicago,DEBIT_CARD,CANCELLED"
                ),
                Arguments.of(
                        new Order(
                                "ORD004",
                                LocalDate.of(2025, 8, 12),
                                "Coffee Maker",
                                Category.HOME_APPLIANCES,
                                149.50,
                                3,
                                448.50,
                                "Sarah Williams",
                                "Houston",
                                PaymentMethod.AMAZON_PAY,
                                Status.COMPLETED
                        ),
                        "ORD004,12-08-25,Coffee Maker,HOME_APPLIANCES,149.50,3,448.50,Sarah Williams,Houston,AMAZON_PAY,COMPLETED"
                ),
                Arguments.of(
                        new Order(
                                "ORD005",
                                LocalDate.of(2025, 7, 22),
                                "The Great Gatsby",
                                Category.BOOKS,
                                15.99,
                                10,
                                159.90,
                                "David Brown",
                                "Phoenix",
                                PaymentMethod.GIFT_CARD,
                                Status.COMPLETED
                        ),
                        "ORD005,22-07-25,The Great Gatsby,BOOKS,15.99,10,159.90,David Brown,Phoenix,GIFT_CARD,COMPLETED"
                ),
                Arguments.of(
                        new Order(
                                "ORD006",
                                LocalDate.of(2025, 6, 30),
                                "Smartphone",
                                Category.ELECTRONICS,
                                799.00,
                                1,
                                799.00,
                                "Emily Davis",
                                "Philadelphia",
                                PaymentMethod.CREDIT_CARD,
                                Status.PENDING
                        ),
                        "ORD006,30-06-25,Smartphone,ELECTRONICS,799.00,1,799.00,Emily Davis,Philadelphia,CREDIT_CARD,PENDING"
                ),
                Arguments.of(
                        new Order(
                                "ORD007",
                                LocalDate.of(2025, 5, 18),
                                "Winter Jacket",
                                Category.CLOTHING,
                                199.99,
                                2,
                                399.98,
                                "Robert Miller",
                                "San Antonio",
                                PaymentMethod.PAYPAL,
                                Status.COMPLETED
                        ),
                        "ORD007,18-05-25,Winter Jacket,CLOTHING,199.99,2,399.98,Robert Miller,San Antonio,PAYPAL,COMPLETED"
                ),
                Arguments.of(
                        new Order(
                                "ORD008",
                                LocalDate.of(2025, 4, 9),
                                "Sneakers",
                                Category.FOOTWEAR,
                                120.00,
                                4,
                                480.00,
                                "Lisa Anderson",
                                "San Diego",
                                PaymentMethod.DEBIT_CARD,
                                Status.CANCELLED
                        ),
                        "ORD008,09-04-25,Sneakers,FOOTWEAR,120.00,4,480.00,Lisa Anderson,San Diego,DEBIT_CARD,CANCELLED"
                ),
                Arguments.of(
                        new Order(
                                "ORD009",
                                LocalDate.of(2025, 3, 25),
                                "Microwave Oven",
                                Category.HOME_APPLIANCES,
                                299.99,
                                1,
                                299.99,
                                "James Wilson",
                                "Dallas",
                                PaymentMethod.AMAZON_PAY,
                                Status.COMPLETED
                        ),
                        "ORD009,25-03-25,Microwave Oven,HOME_APPLIANCES,299.99,1,299.99,James Wilson,Dallas,AMAZON_PAY,COMPLETED"
                ),
                Arguments.of(
                        new Order(
                                "ORD010",
                                LocalDate.of(2025, 2, 14),
                                "Clean Code",
                                Category.BOOKS,
                                45.00,
                                6,
                                270.00,
                                "Patricia Taylor",
                                "San Jose",
                                PaymentMethod.GIFT_CARD,
                                Status.PENDING
                        ),
                        "ORD010,14-02-25,Clean Code,BOOKS,45.00,6,270.00,Patricia Taylor,San Jose,GIFT_CARD,PENDING"
                )
        );
    }

    @ParameterizedTest
    @MethodSource("data")
    public void testValidOrderParsing(Order expectedOrder, String orderStringLine) {
        Order parsedOrder = Order.of(orderStringLine);
        assertEquals(expectedOrder, parsedOrder);
    }
}

