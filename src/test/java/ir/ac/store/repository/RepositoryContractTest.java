package ir.ac.store.repository;

import ir.ac.store.model.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryContractTest {
    @Test
    void replacementKeepsIdentityAndDoesNotConsumeAnId() {
        ReviewRepository reviews = new InMemoryReviewRepository();
        assertTrue(reviews.find(4, 7).isEmpty());
        reviews.save(new Review(reviews.nextId(), 4, 7, "good", null, Instant.EPOCH));
        List<Review> before = reviews.forProduct(7);
        reviews.save(new Review(1, 4, 7, "good", 5, Instant.EPOCH));
        assertNull(before.get(0).rating());
        assertEquals(5, reviews.find(4, 7).orElseThrow().rating());
        assertEquals(2, reviews.nextId());
        assertTrue(reviews.find(5, 7).isEmpty());
        assertThrows(UnsupportedOperationException.class, before::clear);
    }

    @Test
    void catalogReadsSharedRatingsAndSkipsInactiveProducts() {
        ReviewRepository feedback = new InMemoryReviewRepository();
        ProductRepository catalog = new InMemoryProductRepository(feedback, List.of());
        for (int id = 1; id <= 3; id++) {
            catalog.save(new Product(id, "Book " + id, "Text", Money.of("100"), 3,
                    1, "AUT", List.of(), id != 3, Instant.EPOCH));
        }
        feedback.save(new Review(1, 2, 2, null, 4, Instant.EPOCH));
        feedback.save(new Review(2, 1, 3, null, 5, Instant.EPOCH));
        assertEquals(List.of(2, 1), catalog.search("BOOK", ProductFilter.all(), SortOption.TOP_RATED)
                .stream().map(Product::id).toList());
        assertTrue(catalog.search("absent", ProductFilter.all(), SortOption.NEWEST).isEmpty());
    }

    @Test
    void resetRemovalIsScopedToOneAccount() {
        UserRepository users = new InMemoryUserRepository();
        users.saveChallenge(new ResetChallenge(1, "first", Instant.EPOCH));
        users.saveChallenge(new ResetChallenge(2, "second", Instant.EPOCH));
        users.clearChallenge(1);
        assertTrue(users.challengeFor(1).isEmpty());
        assertEquals("second", users.challengeFor(2).orElseThrow().token());
    }

    @Test
    void cartLookupUsesOwnerAndEachStoreHasItsOwnData() {
        CartRepository carts = new InMemoryCartRepository();
        ShoppingCart cart = new ShoppingCart(2);
        cart.put(5, new Quantity(3));
        carts.save(cart);
        assertEquals(3, carts.findByOwner(2).orElseThrow().quantityOf(5));
        assertTrue(carts.findByOwner(3).isEmpty());
        assertTrue(new InMemoryCartRepository().findByOwner(2).isEmpty());
    }

    @Test
    void sparseKeysStayAvailableUntilSavedInEachRepository() {
        UserRepository users = new InMemoryUserRepository();
        ReviewRepository reviews = new InMemoryReviewRepository();
        ProductRepository products = new InMemoryProductRepository(reviews, List.of());
        OrderRepository orders = new InMemoryOrderRepository();
        PaymentRepository payments = new InMemoryPaymentRepository();
        Address address = new Address("Buyer", "09123456789", "Iran", "Tehran",
                "Main", "12345", "Home");
        Money price = Money.of("100");
        OrderItem item = new OrderItem(1, "Book", price, new Quantity(1));

        for (int id : List.of(2, Integer.MAX_VALUE, 1)) {
            users.save(new User(id, new Contact("buyer" + id + "@example.test"),
                    "Buyer", "hash", Role.CUSTOMER));
            products.save(new Product(id, "Book", "Text", price, 1, 1,
                    "AUT", List.of(), true, Instant.EPOCH));
            reviews.save(new Review(id, id, 1, "Good", 5, Instant.EPOCH));
            orders.save(new Order(id, id, List.of(item), address,
                    OrderStatus.PENDING_PAYMENT, Instant.EPOCH));
            payments.append(new Payment(id, id, price, PaymentStatus.FAILED,
                    "FAILED-" + id, Instant.EPOCH));

            int expected = id == 1 ? 3 : 1;
            assertEquals(expected, users.nextId());
            assertEquals(expected, products.nextId());
            assertEquals(expected, reviews.nextId());
            assertEquals(expected, orders.nextId());
            assertEquals(expected, payments.nextId());
            assertEquals(expected, payments.nextId());
        }
        assertEquals(2, payments.history(2).get(0).id());
    }
}
