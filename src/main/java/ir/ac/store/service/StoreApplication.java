package ir.ac.store.service;

import ir.ac.store.repository.*;
import ir.ac.store.model.Category;
import ir.ac.store.model.Money;
import ir.ac.store.model.Role;

import java.time.Clock;
import java.util.List;

/** Composition root for one isolated store session. */
public final class StoreApplication {
    private final UserService users;
    private final ProductService products;
    private final CartService carts;
    private final OrderService orders;
    private final PaymentService payments;
    private final ReviewService reviews;

    public StoreApplication(
            PasswordHasher hasher, ResetNotifier notifier, PaymentGateway gateway, Clock clock) {
        UserRepository accounts = new InMemoryUserRepository();
        CartRepository baskets = new InMemoryCartRepository();
        ReviewRepository feedback = new InMemoryReviewRepository();
        OrderRepository purchases = new InMemoryOrderRepository();
        PaymentRepository ledger = new InMemoryPaymentRepository();
        ProductRepository catalog = new InMemoryProductRepository(feedback,
                List.of(new Category(1, "کتاب", true), new Category(2, "کالای دیجیتال", true)));

        users = new UserService(accounts, baskets, hasher, notifier, clock);
        products = new ProductService(catalog, purchases, feedback, users, clock);
        carts = new CartService(baskets, users, products);
        orders = new OrderService(purchases, users, products, carts, clock);
        payments = new PaymentService(ledger, orders, gateway, clock);
        reviews = new ReviewService(feedback, users, products, orders::hasPurchased, clock);
    }

    public UserService users() {
        return users;
    }

    public ProductService products() {
        return products;
    }

    public CartService carts() {
        return carts;
    }

    public OrderService orders() {
        return orders;
    }

    public PaymentService payments() {
        return payments;
    }

    public ReviewService reviews() {
        return reviews;
    }

    public void seedDemoData(String adminPassword) {
        users.createAccount("مدیر آزمایشی", "admin@store.test", adminPassword, Role.ADMIN);
        users.login("admin@store.test", adminPassword);
        try {
            products.createProduct(
                    "کتاب طراحی نرم‌افزار",
                    "کتاب آموزشی اصول طراحی",
                    Money.of("2500000"),
                    8,
                    1,
                    "دانش",
                    List.of("images/software-book.svg"));
            products.createProduct(
                    "صفحه‌کلید",
                    "صفحه‌کلید مناسب کار روزانه",
                    Money.of("4800000"),
                    5,
                    2,
                    "آوا",
                    List.of("images/keyboard.svg"));
        } finally {
            users.logout();
        }
    }
}
