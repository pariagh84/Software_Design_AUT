package ir.ac.store.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.store.model.Address;
import ir.ac.store.model.CartItem;
import ir.ac.store.model.Category;
import ir.ac.store.model.DomainException;
import ir.ac.store.model.InventoryChange;
import ir.ac.store.model.Money;
import ir.ac.store.model.Order;
import ir.ac.store.model.OrderStatus;
import ir.ac.store.model.PaymentStatus;
import ir.ac.store.model.Product;
import ir.ac.store.model.ProductFilter;
import ir.ac.store.model.Quantity;
import ir.ac.store.model.ShoppingCart;
import ir.ac.store.model.SortOption;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

/** Black-box acceptance checks plus package-local inspection for credential isolation. */
class StoreAcceptanceTest {
    private StoreApplication app;
    private String resetToken;
    private final Clock clock = Clock.fixed(Instant.parse("2026-10-31T09:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setup() {
        app =
                new StoreApplication(
                        new Pbkdf2PasswordHasher(),
                        (contact, token) -> resetToken = token,
                        new SimulatedPaymentGateway(),
                        clock);
        app.seedDemoData("Admin123!");
        app.users().register("Alice", "alice@example.test", "Password1!");
        app.users().register("Bob", "09120000002", "Password2!");
    }

    private void alice() {
        app.users().logout();
        app.users().login("alice@example.test", "Password1!");
    }

    private void bob() {
        app.users().logout();
        app.users().login("09120000002", "Password2!");
    }

    private void admin() {
        app.users().logout();
        app.users().login("admin@store.test", "Admin123!");
    }

    private Address address(String city) {
        return new Address("Alice", "09120000001", "Iran", city, "Street 1", "1234567890", "Home");
    }

    private Order checkout(int quantity) {
        alice();
        int addressId = app.users().addAddress(address("Tehran"), true);
        app.carts().addProduct(1, quantity);
        return app.orders().checkout(addressId);
    }

    private Order purchase() {
        Order order = checkout(2);
        assertEquals(PaymentStatus.FAILED, app.payments().pay(order.id()).status());
        assertEquals(PaymentStatus.VERIFIED, app.payments().pay(order.id()).status());
        return app.orders().details(order.id());
    }

    @Test
    void blankPasswordCannotCreateAnUnusableAccount() {
        assertThrows(DomainException.class,
                () -> app.users().register("Blank", "blank@example.test", "        "));
        app.users().register("Blank", "blank@example.test", "Password1!");
        app.users().login("blank@example.test", "Password1!");
        assertEquals("Blank", app.users().profile().name());
    }

    @Test
    void us01RegistrationNormalizesContactAndCreatesCart() {
        UserProfile user = app.users().register("Carol", " CAROL@EXAMPLE.TEST ", "Password3!");
        assertEquals("carol@example.test", user.contact().value());
        app.users().login("carol@example.test", "Password3!");
        assertEquals(Money.zero(), app.carts().view().total());
    }

    @Test
    void us01RejectsDuplicateInvalidAndEmptyRegistration() {
        assertThrows(
                DomainException.class,
                () -> app.users().register("A", "ALICE@EXAMPLE.TEST", "Password1!"));
        assertThrows(
                DomainException.class, () -> app.users().register("A", "bad@email", "Password1!"));
        assertThrows(DomainException.class, () -> app.users().register("A", "", "Password1!"));
        assertThrows(
                DomainException.class, () -> app.users().register("A", "new@example.test", ""));
        assertThrows(
                DomainException.class,
                () -> app.users().register(" ", "new@example.test", "Password1!"));
    }

    @Test
    void us01PasswordHashesAreSaltedAndNotPlaintext() {
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        String first = hasher.hash("Password1!");
        String second = hasher.hash("Password1!");
        assertNotEquals(first, second);
        assertFalse(first.contains("Password1!"));
        assertTrue(hasher.verify("Password1!", first));
        assertFalse(hasher.verify("wrong", first));
    }

    @Test
    void us02LoginValidatesCredentials() {
        assertThrows(DomainException.class, () -> app.users().login("alice@example.test", "wrong"));
        assertThrows(DomainException.class, () -> app.users().login("alice@example.test", ""));
        alice();
        assertEquals("Alice", app.users().profile().name());
    }

    @Test
    void us03LogoutRevokesProtectedAccess() {
        alice();
        app.users().logout();
        assertThrows(DomainException.class, () -> app.users().profile());
        assertThrows(DomainException.class, () -> app.carts().view());
        assertThrows(DomainException.class, () -> app.orders().myOrders());
    }

    @Test
    void us04ResetIsOneUseAndInvalidatesSession() {
        alice();
        assertThrows(
                DomainException.class,
                () -> app.users().requestPasswordReset("missing@example.test"));
        app.users().requestPasswordReset("alice@example.test");
        String token = resetToken;
        assertThrows(
                DomainException.class,
                () -> app.users().resetPassword("alice@example.test", "bad", "Changed123!"));
        app.users().resetPassword("alice@example.test", token, "Changed123!");
        assertThrows(DomainException.class, () -> app.users().profile());
        assertThrows(
                DomainException.class,
                () -> app.users().resetPassword("alice@example.test", token, "Changed456!"));
        assertThrows(
                DomainException.class, () -> app.users().login("alice@example.test", "Password1!"));
        assertEquals("Alice", app.users().login("alice@example.test", "Changed123!").name());
    }

    @Test
    void us04ResetExpiresAtTenMinutes() {
        var accounts = new ir.ac.store.repository.InMemoryUserRepository();
        var baskets = new ir.ac.store.repository.InMemoryCartRepository();
        UserService first =
                new UserService(
                        accounts, baskets,
                        new Pbkdf2PasswordHasher(),
                        (contact, token) -> resetToken = token,
                        clock);
        first.register("A", "a@example.test", "Password1!");
        // A controllable Clock lets the same service observe expiry without sleeping.
        final Instant[] now = {clock.instant()};
        Clock moving =
                new Clock() {
                    public ZoneId getZone() {
                        return ZoneOffset.UTC;
                    }

                    public Clock withZone(ZoneId zone) {
                        return this;
                    }

                    public Instant instant() {
                        return now[0];
                    }
                };
        UserService users =
                new UserService(
                        accounts, baskets,
                        new Pbkdf2PasswordHasher(),
                        (contact, token) -> resetToken = token,
                        moving);
        users.requestPasswordReset("a@example.test");
        now[0] = now[0].plusSeconds(600);
        assertThrows(
                DomainException.class,
                () -> users.resetPassword("a@example.test", resetToken, "Changed123!"));
    }

    @Test
    void us05ProfileContainsNoCredentials() {
        alice();
        String profile = app.users().profile().toString();
        assertFalse(profile.contains("Password1!"));
        assertFalse(profile.contains("passwordHash"));
        assertFalse(profile.contains("210000:"));
    }

    @Test
    void us06ProfileEditIsValidatedAndAtomic() {
        alice();
        assertThrows(
                DomainException.class, () -> app.users().updateProfile("", "new@example.test"));
        assertEquals("alice@example.test", app.users().profile().contact().value());
        assertThrows(DomainException.class, () -> app.users().updateProfile("A", "09120000002"));
        app.users().updateProfile("Alice New", "new@example.test");
        app.users().logout();
        assertEquals("Alice New", app.users().login("new@example.test", "Password1!").name());
    }

    @Test
    void us07AddressAddEditDeleteAndDefaultAreConsistent() {
        alice();
        int first = app.users().addAddress(address("Tehran"), false);
        int second = app.users().addAddress(address("Shiraz"), true);
        assertEquals(second, app.users().profile().defaultAddressId());
        app.users().editAddress(first, address("Tabriz"), true);
        assertEquals("Tabriz", app.users().addresses().get(first).city());
        assertEquals(first, app.users().profile().defaultAddressId());
        app.users().removeAddress(first);
        assertEquals(second, app.users().profile().defaultAddressId());
        app.users().removeAddress(second);
        assertNull(app.users().profile().defaultAddressId());
        assertThrows(DomainException.class, () -> app.users().removeAddress(first));
        assertThrows(
                DomainException.class, () -> new Address("A", "bad", "Iran", "X", "Y", "123", "Z"));
    }

    @Test
    void us08OnlyActiveProductsAreListed() {
        admin();
        app.products().deactivateProduct(1);
        app.users().logout();
        assertEquals(
                List.of(2),
                app.products().search("", ProductFilter.all(), SortOption.NEWEST).stream()
                        .map(Product::id)
                        .toList());
        assertThrows(DomainException.class, () -> Money.of("-1"));
        assertThrows(DomainException.class, () -> new Quantity(0));
    }

    @Test
    void us09DetailsContainAllCatalogInformation() {
        Product product = app.products().details(1);
        assertFalse(product.name().isBlank());
        assertFalse(product.description().isBlank());
        assertFalse(product.images().isEmpty());
        assertEquals(8, product.stock());
        assertEquals(1, product.categoryId());
        assertEquals(0, app.products().averageRating(1));
        assertTrue(app.reviews().reviews(1).isEmpty());
        assertThrows(DomainException.class, () -> app.products().details(999));
    }

    @Test
    void us10SearchLimitsLengthAndReturnsEmptyForNoMatch() {
        assertEquals(
                1, app.products().search("کتاب", ProductFilter.all(), SortOption.CHEAPEST).size());
        assertTrue(
                app.products()
                        .search("nonexistent", ProductFilter.all(), SortOption.CHEAPEST)
                        .isEmpty());
        assertThrows(
                DomainException.class,
                () ->
                        app.products()
                                .search("x".repeat(101), ProductFilter.all(), SortOption.NEWEST));
    }

    @Test
    void us11AllFilterDimensionsAndBoundsWork() {
        purchase();
        app.reviews().rateProduct(1, 5);
        ProductFilter filter =
                new ProductFilter(1, Money.of("2000000"), Money.of("3000000"), "دانش", 4, true);
        assertEquals(1, app.products().search("", filter, SortOption.TOP_RATED).size());
        assertThrows(
                DomainException.class,
                () -> new ProductFilter(null, Money.of("2"), Money.of("1"), null, null, false));
        assertThrows(
                DomainException.class, () -> new ProductFilter(null, null, null, null, 6, false));
        assertThrows(DomainException.class, () -> app.products().productsInCategory(99));
        admin();
        app.products().changeStock(1, 0, "count");
        assertTrue(app.products().search("", filter, SortOption.TOP_RATED).isEmpty());
    }

    @Test
    void us12AllFiveSortOptionsHaveDefinedBehavior() {
        purchase();
        app.reviews().rateProduct(1, 5);
        assertEquals(
                1, app.products().search("", ProductFilter.all(), SortOption.CHEAPEST).get(0).id());
        assertEquals(
                2,
                app.products()
                        .search("", ProductFilter.all(), SortOption.MOST_EXPENSIVE)
                        .get(0)
                        .id());
        assertEquals(
                1,
                app.products().search("", ProductFilter.all(), SortOption.TOP_RATED).get(0).id());
        assertEquals(
                1,
                app.products()
                        .search("", ProductFilter.all(), SortOption.MOST_POPULAR)
                        .get(0)
                        .id());
        assertEquals(2, app.products().search("", ProductFilter.all(), SortOption.NEWEST).size());
        assertThrows(
                DomainException.class, () -> app.products().search("", ProductFilter.all(), null));
    }

    @Test
    void reviewBasedSortingUsesPopularityAndAverageRatingCorrectly() {
        purchase();
        app.reviews().rateProduct(1, 3);

        bob();
        int addressId = app.users().addAddress(address("Shiraz"), true);

        app.carts().addProduct(1, 1);
        Order firstOrder = app.orders().checkout(addressId);
        assertEquals(PaymentStatus.FAILED,
                app.payments().pay(firstOrder.id()).status());
        assertEquals(PaymentStatus.VERIFIED,
                app.payments().pay(firstOrder.id()).status());

        app.reviews().rateProduct(1, 1);

        app.carts().addProduct(2, 1);
        Order secondOrder = app.orders().checkout(addressId);
        assertEquals(PaymentStatus.FAILED,
                app.payments().pay(secondOrder.id()).status());
        assertEquals(PaymentStatus.VERIFIED,
                app.payments().pay(secondOrder.id()).status());

        app.reviews().rateProduct(2, 5);

        assertEquals(
                1,
                app.products().search(
                        "", ProductFilter.all(), SortOption.MOST_POPULAR)
                        .get(0).id()
        );

        assertEquals(
                2,
                app.products().search(
                        "", ProductFilter.all(), SortOption.TOP_RATED)
                        .get(0).id()
        );

        assertEquals(2.0, app.products().averageRating(1));
        assertEquals(5.0, app.products().averageRating(2));
    }

    @Test
    void us13CategoriesAreNamedAndActive() {
        assertEquals(2, app.products().categories().size());
        assertTrue(
                app.products().categories().stream()
                        .allMatch(category -> category.active() && !category.name().isBlank()));
        assertThrows(DomainException.class, () -> new Category(3, " ", true));
    }

    @Test
    void us14CategoryProductsExcludeInactiveItems() {
        assertEquals(1, app.products().productsInCategory(1).size());
        admin();
        app.products().deactivateProduct(1);
        assertTrue(app.products().productsInCategory(1).isEmpty());
    }

    @Test
    void us15AddMergesQuantitiesAndRejectsOverstock() {
        alice();
        app.carts().addProduct(1, 2);
        app.carts().addProduct(1, 3);
        assertEquals(1, app.carts().view().items().size());
        assertEquals(5, app.carts().view().items().get(0).quantity().value());
        assertThrows(DomainException.class, () -> app.carts().addProduct(1, 4));
        assertEquals(5, app.carts().view().items().get(0).quantity().value());
    }

    @Test
    void us16CartUsesServerPriceAndRequiresLogin() {
        assertThrows(DomainException.class, () -> app.carts().view());
        alice();
        app.carts().addProduct(1, 2);
        assertEquals(Money.of("5000000"), app.carts().view().total());
        admin();
        Product product = app.products().details(1);
        app.products()
                .editProduct(
                        1,
                        product.name(),
                        product.description(),
                        Money.of("3000000"),
                        1,
                        product.brand(),
                        product.images());
        alice();
        assertEquals(Money.of("6000000"), app.carts().view().total());
    }

    @Test
    void us17QuantityChangesAreOwnedAndPositive() {
        alice();
        app.carts().addProduct(1, 2);
        assertThrows(DomainException.class, () -> app.carts().changeQuantity(1, 0));
        assertThrows(DomainException.class, () -> app.carts().changeQuantity(1, 9));
        bob();
        assertThrows(DomainException.class, () -> app.carts().changeQuantity(1, 1));
        alice();
        app.carts().changeQuantity(1, 3);
        assertEquals(3, app.carts().view().items().get(0).quantity().value());
    }

    @Test
    void us18RemoveChecksExistenceAndOwnership() {
        alice();
        app.carts().addProduct(1, 2);
        bob();
        assertThrows(DomainException.class, () -> app.carts().removeProduct(1));
        alice();
        app.carts().removeProduct(1);
        assertTrue(app.carts().view().items().isEmpty());
        assertThrows(DomainException.class, () -> app.carts().removeProduct(1));
    }

    @Test
    void us19ClearLeavesZeroTotalAndDoesNotClearOtherCart() {
        alice();
        app.carts().addProduct(1, 2);
        bob();
        app.carts().clear();
        alice();
        assertEquals(Money.of("5000000"), app.carts().view().total());
        app.carts().clear();
        assertEquals(Money.zero(), app.carts().view().total());
        assertTrue(app.carts().view().items().isEmpty());
    }

    @Test
    void us20CheckoutRejectsEmptyAndRechecksStockWithoutPartialEffects() {
        alice();
        int addressId = app.users().addAddress(address("Tehran"), true);
        assertThrows(DomainException.class, () -> app.carts().startCheckout());
        app.carts().addProduct(1, 2);
        app.carts().addProduct(2, 2);
        admin();
        app.products().changeStock(2, 1, "count");
        alice();
        assertThrows(DomainException.class, () -> app.orders().checkout(addressId));
        assertTrue(app.orders().myOrders().isEmpty());
        assertEquals(2, app.carts().view().items().size());
        assertEquals(8, app.products().details(1).stock());
    }

    @Test
    void us21CheckoutRejectsUnownedAddress() {
        alice();
        int addressId = app.users().addAddress(address("Tehran"), true);
        bob();
        app.carts().addProduct(1, 1);
        assertThrows(DomainException.class, () -> app.orders().checkout(addressId));
        assertEquals(8, app.products().details(1).stock());
    }

    @Test
    void us22OrderFreezesPriceNameAndAddress() {
        Order order = checkout(2);
        app.users().editAddress(1, address("Shiraz"), true);
        admin();
        app.products().editProduct(1, "Renamed", "Changed", Money.of("999"), 1, "Brand", List.of());
        alice();
        Order old = app.orders().details(order.id());
        assertEquals(Money.of("5000000"), old.total());
        assertEquals("Tehran", old.shippingAddress().city());
        assertEquals("کتاب طراحی نرم‌افزار", old.items().get(0).productName());
    }

    @Test
    void us23SuccessfulPaymentCannotBeRepeated() {
        Order order = purchase();
        assertEquals(OrderStatus.PAID, order.status());
        assertThrows(DomainException.class, () -> app.payments().pay(order.id()));
        assertEquals(2, app.payments().history(order.id()).size());
        assertEquals(6, app.products().details(1).stock());
    }

    @Test
    void us24FailedPaymentRemainsPendingAndAllowsRetry() {
        Order order = checkout(2);
        assertEquals(PaymentStatus.FAILED, app.payments().pay(order.id()).status());
        assertEquals(OrderStatus.PENDING_PAYMENT, app.orders().details(order.id()).status());
        assertEquals(PaymentStatus.VERIFIED, app.payments().pay(order.id()).status());
    }

    @Test
    void us25WrongAmountOrWrongOrderCannotConfirm() {
        for (PaymentGateway gateway :
                List.<PaymentGateway>of(
                        (id, amount) -> new GatewayReceipt(id, Money.of("1"), "REF", true),
                        (id, amount) -> new GatewayReceipt(id + 1, amount, "REF", true),
                        (id, amount) -> new GatewayReceipt(id, amount, "REF", false),
                        (id, amount) -> null)) {
            app =
                    new StoreApplication(
                            new Pbkdf2PasswordHasher(), (contact, token) -> {}, gateway, clock);
            app.seedDemoData("Admin123!");
            app.users().register("Alice", "alice@example.test", "Password1!");
            Order order = checkout(1);
            assertEquals(PaymentStatus.FAILED, app.payments().pay(order.id()).status());
            assertEquals(OrderStatus.PENDING_PAYMENT, app.orders().details(order.id()).status());
        }
    }

    @Test
    void us25ReceiptReferenceCannotBeReusedAcrossOrders() {
        app =
                new StoreApplication(
                        new Pbkdf2PasswordHasher(),
                        (contact, token) -> {},
                        (id, amount) -> new GatewayReceipt(id, amount, id == 1 ? "SAME-REFERENCE" : " SAME-REFERENCE ", true),
                        clock);
        app.seedDemoData("Admin123!");
        app.users().register("Alice", "alice@example.test", "Password1!");
        Order first = checkout(1);
        assertEquals(PaymentStatus.VERIFIED, app.payments().pay(first.id()).status());
        Order second = checkout(1);
        assertEquals(PaymentStatus.FAILED, app.payments().pay(second.id()).status());
    }

    @Test
    void us26OrderHistoryIsOwnerScoped() {
        purchase();
        bob();
        assertTrue(app.orders().myOrders().isEmpty());
        alice();
        assertEquals(1, app.orders().myOrders().size());
    }

    @Test
    void us27OrderAndPaymentDetailsAreOwnerScoped() {
        Order order = purchase();
        bob();
        assertThrows(DomainException.class, () -> app.orders().details(order.id()));
        assertThrows(DomainException.class, () -> app.payments().history(order.id()));
        assertThrows(DomainException.class, () -> app.payments().pay(order.id()));
        alice();
        assertThrows(DomainException.class, () -> app.orders().details(999));
        assertEquals(2, app.orders().details(order.id()).items().get(0).quantity().value());
    }

    @Test
    void us28InventoryRequiresAdministrator() {
        alice();
        assertThrows(DomainException.class, () -> app.products().inventory());
        admin();
        assertEquals(2, app.products().inventory().size());
    }

    @Test
    void us29StockChangesAreValidatedAndLogged() {
        alice();
        assertThrows(DomainException.class, () -> app.products().changeStock(1, 1, "count"));
        admin();
        int before = app.products().inventoryHistory().size();
        assertThrows(DomainException.class, () -> app.products().changeStock(1, -1, "count"));
        assertThrows(DomainException.class, () -> app.products().changeStock(99, 1, "count"));
        assertThrows(DomainException.class, () -> app.products().changeStock(1, 2, ""));
        assertEquals(8, app.products().details(1).stock());
        assertEquals(before, app.products().inventoryHistory().size());
        app.products().changeStock(1, 4, "stock count");
        InventoryChange change = app.products().inventoryHistory().get(before);
        assertEquals(8, change.before());
        assertEquals(4, change.after());
    }

    @Test
    void us30CommentRequiresPurchaseAndValidText() {
        alice();
        assertThrows(DomainException.class, () -> app.reviews().addComment(1, "good"));
        purchase();
        assertThrows(DomainException.class, () -> app.reviews().addComment(1, " "));
        assertThrows(DomainException.class, () -> app.reviews().addComment(1, "x".repeat(1001)));
        assertEquals("Useful book", app.reviews().addComment(1, "Useful book").text());
    }

    @Test
    void us31RatingRequiresPurchaseAndRangeOneToFive() {
        alice();
        assertThrows(DomainException.class, () -> app.reviews().rateProduct(1, 5));
        purchase();
        assertThrows(DomainException.class, () -> app.reviews().rateProduct(1, 0));
        assertThrows(DomainException.class, () -> app.reviews().rateProduct(1, 6));
        app.reviews().rateProduct(1, 1);
        app.reviews().rateProduct(1, 5);
        assertEquals(5.0, app.products().averageRating(1));
        assertEquals(1, app.reviews().reviews(1).size());
    }

    @Test
    void us32PublicReviewsDoNotExposePersonalInformation() {
        purchase();
        app.reviews().addComment(1, "Good");
        app.reviews().rateProduct(1, 4);
        app.users().logout();
        String view = app.reviews().reviews(1).toString();
        assertFalse(view.contains("alice@example.test"));
        assertFalse(view.contains("Password1!"));
        assertFalse(view.contains("userId"));
        assertTrue(view.contains("Good"));
        assertTrue(view.contains("rating=4"));
    }

    @Test
    void us33ProductCreationIsAdminOnlyAndValidated() {
        alice();
        assertThrows(
                DomainException.class,
                () -> app.products().createProduct("A", "B", Money.of("1"), 1, 1, "C", List.of()));
        admin();
        assertThrows(
                DomainException.class,
                () -> app.products().createProduct("", "B", Money.of("1"), 1, 1, "C", List.of()));
        assertThrows(
                DomainException.class,
                () -> app.products().createProduct("A", "B", Money.of("1"), -1, 1, "C", List.of()));
        assertThrows(
                DomainException.class,
                () -> app.products().createProduct("A", "B", Money.of("1"), 1, 99, "C", List.of()));
        assertEquals(
                3, app.products().createProduct("A", "B", Money.zero(), 0, 1, "C", List.of()).id());
    }

    @Test
    void us34ProductEditsPreserveIdentityAndValidateBeforeMutation() {
        alice();
        assertThrows(
                DomainException.class,
                () -> app.products().editProduct(1, "A", "B", Money.zero(), 1, "C", List.of()));
        admin();
        Product old = app.products().details(1);
        assertThrows(
                DomainException.class,
                () -> app.products().editProduct(1, "", "B", Money.zero(), 1, "C", List.of()));
        assertEquals(old, app.products().details(1));
        Product edited = app.products().editProduct(1, "A", "B", Money.zero(), 1, "C", List.of());
        assertEquals(old.id(), edited.id());
        assertEquals(old.createdAt(), edited.createdAt());
        assertEquals(8, edited.stock());
    }

    @Test
    void us35DeactivationPreventsNewPurchasesButPreservesOrders() {
        Order order = purchase();
        alice();
        assertThrows(DomainException.class, () -> app.products().deactivateProduct(1));
        admin();
        app.products().deactivateProduct(1);
        alice();
        assertThrows(DomainException.class, () -> app.carts().addProduct(1, 1));
        assertEquals(Money.of("5000000"), app.orders().details(order.id()).total());
    }

    @Test
    void us36AdminOrdersFilterAndWorkflowDoNotBypassPayment() {
        Order order = checkout(1);
        assertThrows(DomainException.class, () -> app.orders().allOrders(null));
        admin();
        assertEquals(1, app.orders().allOrders(OrderStatus.PENDING_PAYMENT).size());
        assertTrue(app.orders().allOrders(OrderStatus.PAID).isEmpty());
        assertThrows(
                DomainException.class,
                () -> app.orders().advanceOrder(order.id(), OrderStatus.PAID));
        assertThrows(
                DomainException.class,
                () -> app.orders().advanceOrder(order.id(), OrderStatus.SHIPPED));
        assertThrows(DomainException.class, () -> app.orders().adminDetails(999));
        alice();
        app.payments().pay(order.id());
        app.payments().pay(order.id());
        admin();
        app.orders().advanceOrder(order.id(), OrderStatus.SHIPPED);
        app.orders().advanceOrder(order.id(), OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, app.orders().adminDetails(order.id()).status());
    }

    @Test
    void cancellationReleasesReservationExactlyOnce() {
        Order order = checkout(2);
        assertEquals(6, app.products().details(1).stock());
        app.orders().cancel(order.id());
        assertEquals(8, app.products().details(1).stock());
        assertThrows(DomainException.class, () -> app.orders().cancel(order.id()));
        assertThrows(DomainException.class, () -> app.payments().pay(order.id()));
        assertEquals(8, app.products().details(1).stock());
    }

    @Test
    void stockUpdateCannotMakePendingReservationReleaseOverflow() {
        Order order = checkout(2);

        admin();
        int historyBefore = app.products().inventoryHistory().size();

        assertThrows(
                DomainException.class,
                () -> app.products().changeStock(
                        1, Integer.MAX_VALUE, "inventory audit"));

        assertEquals(6, app.products().details(1).stock());
        assertEquals(historyBefore, app.products().inventoryHistory().size());

        alice();
        app.orders().cancel(order.id());

        assertEquals(8, app.products().details(1).stock());
    }

    @Test
    void productImagePathsAreNormalizedBeforeStorage() {
        Product product = new Product(
                99,
                "Test product",
                "Test description",
                Money.of("100"),
                3,
                1,
                "Test brand",
                List.of("  images/book.png  "),
                true,
                clock.instant()
        );

        assertEquals(
                List.of("images/book.png"),
                product.images()
        );

        assertThrows(
                DomainException.class,
                () -> new Product(
                        100,
                        "Test product",
                        "Test description",
                        Money.of("100"),
                        3,
                        1,
                        "Test brand",
                        List.of("   "),
                        true,
                        clock.instant()
                )
        );
    }

    @Test
    void immutableSnapshotsPreventRepresentationExposure() {
        Order order = checkout(2);
        assertThrows(UnsupportedOperationException.class, () -> order.items().clear());
        assertThrows(UnsupportedOperationException.class, () -> app.users().addresses().clear());
        assertThrows(
                UnsupportedOperationException.class,
                () -> app.products().details(1).images().clear());
        ShoppingCart cart = new ShoppingCart(1);
        cart.put(1, new Quantity(2));
        List<CartItem> snapshot = cart.items();
        cart.clear();
        assertEquals(1, snapshot.size());
    }

    @Test
    void integerOverflowAndFractionalRialsAreRejected() {
        assertThrows(
                DomainException.class, () -> new Quantity(Integer.MAX_VALUE).add(new Quantity(1)));
        assertThrows(DomainException.class, () -> Money.of("1.5"));
        alice();
        app.carts().addProduct(1, 1);
        assertThrows(DomainException.class, () -> app.carts().addProduct(1, Integer.MAX_VALUE));
        assertEquals(1, app.carts().view().items().get(0).quantity().value());
    }
}
