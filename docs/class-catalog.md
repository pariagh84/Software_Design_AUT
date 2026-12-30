# شناسنامه کلاس‌های نسخه فعلی

این فهرست با `javap -package` از کلاس‌های کامپایل‌شدهٔ فاز سوم استخراج شده است. اعضای عمومی و اعضای در سطح بسته نمایش داده می‌شوند و اعضای خصوصی حذف شده‌اند. نام بسته‌ها برای خوانایی کوتاه شده است.

## ریشه · `ir.ac.store`

### Main

```java
public final class Main {
  public static void main(String[]);
}
```

## رابط کنسول · `ir.ac.store.cli`

### AccountMenu

```java
public final class AccountMenu {
  public AccountMenu(UserService, ConsoleIo);
  public void open();
}
```

### AdminMenu

```java
public final class AdminMenu {
  public AdminMenu(ProductService, OrderService, UserService, ConsoleIo);
  public void open();
}
```

### CartMenu

```java
public final class CartMenu {
  public CartMenu(CartService, ConsoleIo);
  public void open();
}
```

### CatalogMenu

```java
public final class CatalogMenu {
  public CatalogMenu(ProductService, ReviewService, ConsoleIo);
  public void open();
}
```

### ConsoleIo

```java
public final class ConsoleIo {
  public ConsoleIo(Scanner, PrintStream);
  public String read(String);
  public String password(String);
  public int number(String);
  public Integer optionalNumber(String);
  public boolean yes(String);
  public Money money(String);
  public Money optionalMoney(String);
  public void show(Object);
  public void list(List<?>);
  public Address address();
  public <E extends Enum<E>> E option(String, Class<E>);
  public void order(Order);
}
```

### ConsoleResetNotifier

```java
public final class ConsoleResetNotifier implements ResetNotifier {
  public ConsoleResetNotifier(ConsoleIo);
  public void send(Contact, String);
}
```

### OrderMenu

```java
public final class OrderMenu {
  public OrderMenu(OrderService, PaymentService, UserService, ConsoleIo);
  public void open();
}
```

### ReviewMenu

```java
public final class ReviewMenu {
  public ReviewMenu(ReviewService, ConsoleIo);
  public void open();
}
```

### StoreCli

```java
public final class StoreCli {
  public StoreCli(StoreApplication, ConsoleIo);
  public void run();
}
```

## سرویس‌ها · `ir.ac.store.service`

### CartService

```java
public final class CartService {
  CartService(CartRepository, UserService, ProductService);
  ShoppingCart currentCart();
  public void addProduct(int, int);
  public void changeQuantity(int, int);
  public void removeProduct(int);
  public void clear();
  public CartView view();
  public CartView startCheckout();
}
```

### CartView

```java
public final class CartView extends Record {
  public CartView(List<OrderItem>, Money);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public List<OrderItem> items();
  public Money total();
}
```

### GatewayReceipt

```java
public final class GatewayReceipt extends Record {
  public GatewayReceipt(int, Money, String, boolean);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int orderId();
  public Money amount();
  public String reference();
  public boolean verified();
}
```

### OrderService

```java
public final class OrderService {
  OrderService(OrderRepository, UserService, ProductService, CartService, Clock);
  public Order checkout(int);
  public List<Order> myOrders();
  public Order details(int);
  Order requireOrder(int);
  public List<Order> allOrders(OrderStatus);
  public Order adminDetails(int);
  void markPaid(Order);
  public void advanceOrder(int, OrderStatus);
  public void cancel(int);
  boolean hasPurchased(int, int);
}
```

### PasswordHasher

```java
public interface PasswordHasher {
  public abstract String hash(String);
  public abstract boolean verify(String, String);
}
```

### PaymentGateway

```java
public interface PaymentGateway {
  public abstract GatewayReceipt charge(int, Money);
}
```

### PaymentService

```java
public final class PaymentService {
  PaymentService(PaymentRepository, OrderService, PaymentGateway, Clock);
  public Payment pay(int);
  public List<Payment> history(int);
}
```

### Pbkdf2PasswordHasher

```java
public final class Pbkdf2PasswordHasher implements PasswordHasher {
  public Pbkdf2PasswordHasher();
  public String hash(String);
  public boolean verify(String, String);
}
```

### ProductService

```java
public final class ProductService {
  ProductService(ProductRepository, OrderRepository, ReviewRepository, UserService, Clock);
  public List<Category> categories();
  Category requireCategory(int);
  Product requireProduct(int);
  Product requireAvailable(int, int);
  public Product details(int);
  public List<Product> search(String, ProductFilter, SortOption);
  public List<Product> productsInCategory(int);
  public double averageRating(int);
  public Product createProduct(String, String, Money, int, int, String, List<String>);
  public Product editProduct(int, String, String, Money, int, String, List<String>);
  public void deactivateProduct(int);
  public List<Product> inventory();
  public void changeStock(int, int, String);
  public List<InventoryChange> inventoryHistory();
  void reserve(List<OrderItem>, int);
  void release(List<OrderItem>, int);
}
```

### PurchaseHistory

```java
interface PurchaseHistory {
  public abstract boolean hasPurchased(int, int);
}
```

### ResetNotifier

```java
public interface ResetNotifier {
  public abstract void send(Contact, String);
}
```

### ReviewService

```java
public final class ReviewService {
  ReviewService(ReviewRepository, UserService, ProductService, PurchaseHistory, Clock);
  public ReviewView addComment(int, String);
  public ReviewView rateProduct(int, int);
  public List<ReviewView> reviews(int);
}
```

### ReviewView

```java
public final class ReviewView extends Record {
  public ReviewView(int, String, Integer);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int id();
  public String text();
  public Integer rating();
}
```

### SimulatedPaymentGateway

```java
public final class SimulatedPaymentGateway implements PaymentGateway {
  public SimulatedPaymentGateway();
  public GatewayReceipt charge(int, Money);
}
```

### StoreApplication

```java
public final class StoreApplication {
  public StoreApplication(PasswordHasher, ResetNotifier, PaymentGateway, Clock);
  public UserService users();
  public ProductService products();
  public CartService carts();
  public OrderService orders();
  public PaymentService payments();
  public ReviewService reviews();
  public void seedDemoData(String);
}
```

### UserProfile

```java
public final class UserProfile extends Record {
  public UserProfile(int, String, Contact, Role, Map<Integer, Address>, Integer);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int id();
  public String name();
  public Contact contact();
  public Role role();
  public Map<Integer, Address> addresses();
  public Integer defaultAddressId();
}
```

### UserService

```java
public final class UserService {
  UserService(UserRepository, CartRepository, PasswordHasher, ResetNotifier, Clock);
  public UserProfile register(String, String, String);
  UserProfile createAccount(String, String, String, Role);
  public UserProfile login(String, String);
  public void logout();
  User requireUser();
  public void checkAdminAccess();
  User requireAdmin();
  public UserProfile profile();
  public UserProfile updateProfile(String, String);
  public int addAddress(Address, boolean);
  public void editAddress(int, Address, boolean);
  public void removeAddress(int);
  public Map<Integer, Address> addresses();
  public void requestPasswordReset(String);
  public void resetPassword(String, String, String);
}
```

## مخزن‌ها · `ir.ac.store.repository`

### AvailableId

```java
final class AvailableId {
  AvailableId();
  int findIn(Set<Integer>);
}
```

### CartRepository

```java
public interface CartRepository {
  public abstract Optional<ShoppingCart> findByOwner(int);
  public abstract void save(ShoppingCart);
}
```

### DataAccessException

```java
public final class DataAccessException extends DomainException {
  public DataAccessException(String);
  public DataAccessException(String, Throwable);
}
```

### InMemoryCartRepository

```java
public final class InMemoryCartRepository implements CartRepository {
  public InMemoryCartRepository();
  public Optional<ShoppingCart> findByOwner(int);
  public void save(ShoppingCart);
}
```

### InMemoryOrderRepository

```java
public final class InMemoryOrderRepository implements OrderRepository {
  public InMemoryOrderRepository();
  public int nextId();
  public void save(Order);
  public Optional<Order> findById(int);
  public List<Order> forOwner(int);
  public List<Order> byStatus(OrderStatus);
  public boolean hasPurchased(int, int);
  public long reservedFor(int);
}
```

### InMemoryPaymentRepository

```java
public final class InMemoryPaymentRepository implements PaymentRepository {
  public InMemoryPaymentRepository();
  public int nextId();
  public boolean hasVerified(String);
  public void append(Payment);
  public List<Payment> history(int);
}
```

### InMemoryProductRepository

```java
public final class InMemoryProductRepository implements ProductRepository {
  public InMemoryProductRepository(ReviewRepository, List<Category>);
  public int nextId();
  public void save(Product);
  public Optional<Product> findById(int);
  public List<Category> activeCategories();
  public Optional<Category> category(int);
  public List<Product> search(String, ProductFilter, SortOption);
  public List<Product> all();
  public void log(InventoryChange);
  public List<InventoryChange> history();
}
```

### InMemoryReviewRepository

```java
public final class InMemoryReviewRepository implements ReviewRepository {
  public InMemoryReviewRepository();
  public int nextId();
  public void save(Review);
  public Optional<Review> find(int, int);
  public List<Review> forProduct(int);
  public List<Review> all();
}
```

### InMemoryUserRepository

```java
public final class InMemoryUserRepository implements UserRepository {
  public InMemoryUserRepository();
  public int nextId();
  public void save(User);
  public Optional<User> findById(int);
  public Optional<User> findByContact(Contact);
  public void saveChallenge(ResetChallenge);
  public Optional<ResetChallenge> challengeFor(int);
  public void clearChallenge(int);
}
```

### OrderRepository

```java
public interface OrderRepository {
  public abstract int nextId();
  public abstract void save(Order);
  public abstract Optional<Order> findById(int);
  public abstract List<Order> forOwner(int);
  public abstract List<Order> byStatus(OrderStatus);
  public abstract boolean hasPurchased(int, int);
  public abstract long reservedFor(int);
}
```

### PaymentRepository

```java
public interface PaymentRepository {
  public abstract int nextId();
  public abstract boolean hasVerified(String);
  public abstract void append(Payment);
  public abstract List<Payment> history(int);
}
```

### ProductRepository

```java
public interface ProductRepository {
  public abstract int nextId();
  public abstract void save(Product);
  public abstract Optional<Product> findById(int);
  public abstract List<Category> activeCategories();
  public abstract Optional<Category> category(int);
  public abstract List<Product> search(String, ProductFilter, SortOption);
  public abstract List<Product> all();
  public abstract void log(InventoryChange);
  public abstract List<InventoryChange> history();
}
```

### ReviewRepository

```java
public interface ReviewRepository {
  public abstract int nextId();
  public abstract void save(Review);
  public abstract Optional<Review> find(int, int);
  public abstract List<Review> forProduct(int);
  public abstract List<Review> all();
}
```

### UserRepository

```java
public interface UserRepository {
  public abstract int nextId();
  public abstract void save(User);
  public abstract Optional<User> findById(int);
  public abstract Optional<User> findByContact(Contact);
  public abstract void saveChallenge(ResetChallenge);
  public abstract Optional<ResetChallenge> challengeFor(int);
  public abstract void clearChallenge(int);
}
```

## مدل دامنه · `ir.ac.store.model`

### Address

```java
public final class Address extends Record {
  public Address(String, String, String, String, String, String, String);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public String recipient();
  public String phone();
  public String country();
  public String city();
  public String street();
  public String postalCode();
  public String title();
}
```

### CartItem

```java
public final class CartItem extends Record {
  public CartItem(int, Quantity);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int productId();
  public Quantity quantity();
}
```

### Category

```java
public final class Category extends Record {
  public Category(int, String, boolean);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int id();
  public String name();
  public boolean active();
}
```

### Contact

```java
public final class Contact extends Record {
  public Contact(String);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public String value();
}
```

### DomainException

```java
public class DomainException extends RuntimeException {
  public DomainException(String);
}
```

### InventoryChange

```java
public final class InventoryChange extends Record {
  public InventoryChange(int, int, int, int, String, Instant);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int productId();
  public int actorId();
  public int before();
  public int after();
  public String reason();
  public Instant createdAt();
}
```

### Money

```java
public final class Money extends Record implements Comparable<Money> {
  public Money(BigDecimal);
  public static Money of(String);
  public static Money zero();
  public Money add(Money);
  public Money multiply(int);
  public int compareTo(Money);
  public String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public BigDecimal amount();
  public int compareTo(Object);
}
```

### Order

```java
public final class Order extends Record {
  public Order(int, int, List<OrderItem>, Address, OrderStatus, Instant);
  public Money total();
  public Order transitionTo(OrderStatus);
  public boolean isPurchased();
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int id();
  public int userId();
  public List<OrderItem> items();
  public Address shippingAddress();
  public OrderStatus status();
  public Instant createdAt();
}
```

### OrderItem

```java
public final class OrderItem extends Record {
  public OrderItem(int, String, Money, Quantity);
  public Money lineTotal();
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int productId();
  public String productName();
  public Money unitPrice();
  public Quantity quantity();
}
```

### OrderStatus

```java
public final class OrderStatus extends Enum<OrderStatus> {
  public static final OrderStatus PENDING_PAYMENT;
  public static final OrderStatus PAID;
  public static final OrderStatus SHIPPED;
  public static final OrderStatus DELIVERED;
  public static final OrderStatus CANCELLED;
  public static OrderStatus[] values();
  public static OrderStatus valueOf(String);
}
```

### Payment

```java
public final class Payment extends Record {
  public Payment(int, int, Money, PaymentStatus, String, Instant);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int id();
  public int orderId();
  public Money amount();
  public PaymentStatus status();
  public String reference();
  public Instant createdAt();
}
```

### PaymentStatus

```java
public final class PaymentStatus extends Enum<PaymentStatus> {
  public static final PaymentStatus FAILED;
  public static final PaymentStatus VERIFIED;
  public static PaymentStatus[] values();
  public static PaymentStatus valueOf(String);
}
```

### Product

```java
public final class Product extends Record {
  public Product(int, String, String, Money, int, int, String, List<String>, boolean, Instant);
  public Product withStock(int);
  public Product deactivate();
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int id();
  public String name();
  public String description();
  public Money price();
  public int stock();
  public int categoryId();
  public String brand();
  public List<String> images();
  public boolean active();
  public Instant createdAt();
}
```

### ProductFilter

```java
public final class ProductFilter extends Record {
  public ProductFilter(Integer, Money, Money, String, Integer, boolean);
  public static ProductFilter all();
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public Integer categoryId();
  public Money minimum();
  public Money maximum();
  public String brand();
  public Integer minimumRating();
  public boolean inStockOnly();
}
```

### Quantity

```java
public final class Quantity extends Record {
  public Quantity(int);
  public Quantity add(Quantity);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int value();
}
```

### ResetChallenge

```java
public final class ResetChallenge extends Record {
  public ResetChallenge(int, String, Instant);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int userId();
  public String token();
  public Instant expiresAt();
}
```

### Review

```java
public final class Review extends Record {
  public Review(int, int, int, String, Integer, Instant);
  public final String toString();
  public final int hashCode();
  public final boolean equals(Object);
  public int id();
  public int userId();
  public int productId();
  public String text();
  public Integer rating();
  public Instant createdAt();
}
```

### Role

```java
public final class Role extends Enum<Role> {
  public static final Role CUSTOMER;
  public static final Role ADMIN;
  public static Role[] values();
  public static Role valueOf(String);
}
```

### Rules

```java
public final class Rules {
  public static void require(boolean, String);
  public static String text(String, String, int);
  public static String phone(String);
}
```

### ShoppingCart

```java
public final class ShoppingCart {
  public ShoppingCart(int);
  public int userId();
  public List<CartItem> items();
  public int quantityOf(int);
  public void put(int, Quantity);
  public void remove(int);
  public void clear();
}
```

### SortOption

```java
public final class SortOption extends Enum<SortOption> {
  public static final SortOption CHEAPEST;
  public static final SortOption MOST_EXPENSIVE;
  public static final SortOption NEWEST;
  public static final SortOption MOST_POPULAR;
  public static final SortOption TOP_RATED;
  public static SortOption[] values();
  public static SortOption valueOf(String);
}
```

### User

```java
public final class User {
  public User(int, Contact, String, String, Role);
  public int id();
  public Role role();
  public Contact contact();
  public String name();
  public String passwordHash();
  public Map<Integer, Address> addresses();
  public Integer defaultAddressId();
  public void updateProfile(String, Contact);
  public void changePasswordHash(String);
  public int addAddress(Address, boolean);
  public Address address(int);
  public void editAddress(int, Address, boolean);
  public void removeAddress(int);
}
```
