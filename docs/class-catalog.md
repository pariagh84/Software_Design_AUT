# شناسنامه کامل کلاس‌ها

امضاها از فایل‌های کامپایل‌شده همین نسخه استخراج شده‌اند. اعضای مصنوعی کامپایلر و اعضای ارث‌رسیده Object حذف شده‌اند.

## ir.ac.store.Main

نقطه ورود؛ ساخت ورودی و خروجی، اتصال پیاده‌سازی‌های واقعیِ این نسخه، داده نمونه و آغاز منو.

### فیلدها

```java

```

### سازنده‌ها و متدها

```java
private Main()
public static void main(String[] args)
```

## ir.ac.store.cli.AccountMenu

گزینه‌های حساب، پروفایل و نشانی را به UserService نگاشت می‌کند؛ قیمت یا قواعد دامنه در منو محاسبه نمی‌شود.

### فیلدها

```java
private final UserService users
private final ConsoleIo io
```

### سازنده‌ها و متدها

```java
public AccountMenu(UserService users, ConsoleIo io)
public void open()
```

## ir.ac.store.cli.AdminMenu

منوی موجودی، محصول و سفارش‌های مدیر؛ کنترل نقش دوباره در سرویس هم انجام می‌شود.

### فیلدها

```java
private final ProductService products
private final OrderService orders
private final UserService users
private final ConsoleIo io
```

### سازنده‌ها و متدها

```java
public AdminMenu(ProductService products, OrderService orders, UserService users, ConsoleIo io)
private void createProduct()
private void editProduct()
private List<String> images()
public void open()
```

## ir.ac.store.cli.CartMenu

دریافت شناسه و تعداد، اجرای عملیات سبد و نمایش نتیجه محاسبه‌شده توسط سرویس.

### فیلدها

```java
private final CartService carts
private final ConsoleIo io
```

### سازنده‌ها و متدها

```java
public CartMenu(CartService carts, ConsoleIo io)
public void open()
```

## ir.ac.store.cli.CatalogMenu

نمایش و جستجوی محصول، جزئیات، دسته‌ها و جمع‌آوری معیارهای فیلتر و ترتیب.

### فیلدها

```java
private final ProductService products
private final ReviewService reviews
private final ConsoleIo io
```

### سازنده‌ها و متدها

```java
public CatalogMenu(ProductService products, ReviewService reviews, ConsoleIo io)
private void details()
private void filter()
public void open()
```

## ir.ac.store.cli.ConsoleIo

مرز ورودی و خروجی؛ تبدیل عدد، خواندن رمز، نمایش اشیای دامنه به صورت خوانا و دریافت نشانی.

### فیلدها

```java
private final Scanner input
private final PrintStream output
```

### سازنده‌ها و متدها

```java
public ConsoleIo(Scanner input, PrintStream output)
public Address address()
private void item(OrderItem item)
public void list(List<?> values)
public Money money(String prompt)
public int number(String prompt)
public <E extends Enum<E>> E option(String prompt, Class<E> type)
public Money optionalMoney(String prompt)
public Integer optionalNumber(String prompt)
public void order(Order order)
public String password(String prompt)
private void product(Product product)
public String read(String prompt)
public void show(Object value)
private void showCart(CartView cart)
private void showInventoryChange(InventoryChange change)
private void showPayment(Payment payment)
private void showReview(ReviewView review)
private void showUserProfile(UserProfile profile)
public boolean yes(String prompt)
```

## ir.ac.store.cli.ConsoleResetNotifier

آداپتور نمایشی تحویل کد بازیابی روی همان کنسول؛ صرفاً برای نمایش دانشگاهی و آزمون است.

### فیلدها

```java
private final ConsoleIo io
```

### سازنده‌ها و متدها

```java
public ConsoleResetNotifier(ConsoleIo io)
public void send(Contact contact, String token)
```

## ir.ac.store.cli.OrderMenu

انتخاب نشانی، ثبت سفارش، مشاهده مبلغ و تاریخچه، پرداخت آزمایشی و لغو سفارش پرداخت‌نشده.

### فیلدها

```java
private final OrderService orders
private final PaymentService payments
private final UserService users
private final ConsoleIo io
```

### سازنده‌ها و متدها

```java
public OrderMenu(OrderService orders, PaymentService payments, UserService users, ConsoleIo io)
public void open()
```

## ir.ac.store.cli.ReviewMenu

دریافت متن یا امتیاز و نمایش نظرهای عمومی؛ احراز خرید بر عهده ReviewService است.

### فیلدها

```java
private final ReviewService reviews
private final ConsoleIo io
```

### سازنده‌ها و متدها

```java
public ReviewMenu(ReviewService reviews, ConsoleIo io)
public void open()
```

## ir.ac.store.cli.StoreCli

حلقه منوی اصلی، اتصال منوهای تخصصی و مدیریت خطای دامنه، ورودی عددی نامعتبر و پایان ورودی.

### فیلدها

```java
private final ConsoleIo io
private final AccountMenu accounts
private final CatalogMenu catalog
private final CartMenu cart
private final OrderMenu orders
private final ReviewMenu reviews
private final AdminMenu admin
```

### سازنده‌ها و متدها

```java
public StoreCli(StoreApplication app, ConsoleIo io)
public void run()
```

## ir.ac.store.model.Address

شیء مقداری تغییرناپذیر برای اطلاعات ارسال؛ اعتبارسنجی گیرنده، تلفن، کشور، شهر، نشانی، کد پستی و عنوان.

### فیلدها

```java
private final String recipient
private final String phone
private final String country
private final String city
private final String street
private final String postalCode
private final String title
```

### سازنده‌ها و متدها

```java
public Address(String recipient, String phone, String country, String city, String street, String postalCode, String title)
public String city()
public String country()
public final boolean equals(Object o)
public final int hashCode()
public String phone()
public String postalCode()
public String recipient()
public String street()
public String title()
public final String toString()
```

## ir.ac.store.model.CartItem

شیء مقداریِ ردیف سبد: شناسه محصول و تعداد مثبت؛ قیمت در این ردیف نگهداری نمی‌شود.

### فیلدها

```java
private final int productId
private final Quantity quantity
```

### سازنده‌ها و متدها

```java
public CartItem(int productId, Quantity quantity)
public final boolean equals(Object o)
public final int hashCode()
public int productId()
public Quantity quantity()
public final String toString()
```

## ir.ac.store.model.Category

موجودیت دسته‌بندی با هویت مستقل، نام غیرخالی و وضعیت فعال؛ دسته‌های اولیه در راه‌اندازی ساخته می‌شوند.

### فیلدها

```java
private final int id
private final String name
private final boolean active
```

### سازنده‌ها و متدها

```java
public Category(int id, String name, boolean active)
public boolean active()
public final boolean equals(Object o)
public final int hashCode()
public int id()
public String name()
public final String toString()
```

## ir.ac.store.model.Contact

شیء مقداری برای یک ایمیل یا یک شماره تلفن؛ حذف فاصله ابتدا و انتها و یکسان‌سازی حروف ایمیل.

### فیلدها

```java
private final String value
```

### سازنده‌ها و متدها

```java
public Contact(String value)
public final boolean equals(Object o)
public final int hashCode()
public final String toString()
public String value()
```

## ir.ac.store.model.DomainException

خطای قابل انتظار دامنه؛ پیام آن در مرز CLI نمایش داده می‌شود و برنامه به منو بازمی‌گردد.

### فیلدها

```java

```

### سازنده‌ها و متدها

```java
public DomainException(String message)
```

## ir.ac.store.model.InventoryChange

رویداد تغییرناپذیر ثبت موجودی؛ محصول، عامل، مقدار قبل و بعد، دلیل و زمان را نگه می‌دارد.

### فیلدها

```java
private final int productId
private final int actorId
private final int before
private final int after
private final String reason
private final Instant createdAt
```

### سازنده‌ها و متدها

```java
public InventoryChange(int productId, int actorId, int before, int after, String reason, Instant createdAt)
public int actorId()
public int after()
public int before()
public Instant createdAt()
public final boolean equals(Object o)
public final int hashCode()
public int productId()
public String reason()
public final String toString()
```

## ir.ac.store.model.Money

شیء مقداری مبلغ بر حسب ریال صحیح؛ مقدار منفی و اعشار غیرصفر پذیرفته نمی‌شود؛ جمع و ضرب دقیق است.

### فیلدها

```java
private final BigDecimal amount
```

### سازنده‌ها و متدها

```java
public Money(BigDecimal amount)
public Money add(Money other)
public BigDecimal amount()
public int compareTo(Money other)
public final boolean equals(Object o)
public final int hashCode()
public Money multiply(int quantity)
public static Money of(String amount)
public String toString()
public static Money zero()
```

## ir.ac.store.model.Order

موجودیت سفارش؛ ردیف‌ها و نشانی به صورت نسخه ثابت نگهداری می‌شوند؛ مجموع و گذارهای قانونی وضعیت در مدل قرار دارند.

### فیلدها

```java
private final int id
private final int userId
private final List<OrderItem> items
private final Address shippingAddress
private final OrderStatus status
private final Instant createdAt
```

### سازنده‌ها و متدها

```java
public Order(int id, int userId, List<OrderItem> items, Address shippingAddress, OrderStatus status, Instant createdAt)
public Instant createdAt()
public final boolean equals(Object o)
public final int hashCode()
public int id()
public boolean isPurchased()
public List<OrderItem> items()
public Address shippingAddress()
public OrderStatus status()
public final String toString()
public Money total()
public Order transitionTo(OrderStatus next)
public int userId()
```

## ir.ac.store.model.OrderItem

شیء مقداری ردیف سفارش؛ نام و قیمت زمان ثبت را حفظ می‌کند و مبلغ ردیف را محاسبه می‌کند.

### فیلدها

```java
private final int productId
private final String productName
private final Money unitPrice
private final Quantity quantity
```

### سازنده‌ها و متدها

```java
public OrderItem(int productId, String productName, Money unitPrice, Quantity quantity)
public final boolean equals(Object o)
public final int hashCode()
public Money lineTotal()
public int productId()
public String productName()
public Quantity quantity()
public final String toString()
public Money unitPrice()
```

## ir.ac.store.model.OrderStatus

حالت‌های محدود سفارش؛ تعریف مقدارهای enum به معنی مجاز بودن همه گذارها نیست.

### فیلدها

```java
public static final OrderStatus PENDING_PAYMENT
public static final OrderStatus PAID
public static final OrderStatus SHIPPED
public static final OrderStatus DELIVERED
public static final OrderStatus CANCELLED
```

### سازنده‌ها و متدها

```java
private OrderStatus(String $enum$name, int $enum$ordinal)
public static OrderStatus valueOf(String name)
public static OrderStatus[] values()
```

## ir.ac.store.model.Payment

موجودیت تلاش پرداخت؛ هر تلاش شناسه جدا دارد و نتیجه تأییدشده یا ناموفق ثبت می‌شود.

### فیلدها

```java
private final int id
private final int orderId
private final Money amount
private final PaymentStatus status
private final String reference
private final Instant createdAt
```

### سازنده‌ها و متدها

```java
public Payment(int id, int orderId, Money amount, PaymentStatus status, String reference, Instant createdAt)
public Money amount()
public Instant createdAt()
public final boolean equals(Object o)
public final int hashCode()
public int id()
public int orderId()
public String reference()
public PaymentStatus status()
public final String toString()
```

## ir.ac.store.model.PaymentStatus

نتیجه ثبت‌شده یک تلاش: FAILED یا VERIFIED. وضعیت در انتظار متعلق به سفارش است.

### فیلدها

```java
public static final PaymentStatus FAILED
public static final PaymentStatus VERIFIED
```

### سازنده‌ها و متدها

```java
private PaymentStatus(String $enum$name, int $enum$ordinal)
public static PaymentStatus valueOf(String name)
public static PaymentStatus[] values()
```

## ir.ac.store.model.Product

موجودیت محصول با نسخه‌های تغییرناپذیر؛ تغییر موجودی یا غیرفعال‌سازی نسخه جدید با همان شناسه می‌سازد.

### فیلدها

```java
private final int id
private final String name
private final String description
private final Money price
private final int stock
private final int categoryId
private final String brand
private final List<String> images
private final boolean active
private final Instant createdAt
```

### سازنده‌ها و متدها

```java
public Product(int id, String name, String description, Money price, int stock, int categoryId, String brand, List<String> images, boolean active, Instant createdAt)
public boolean active()
public String brand()
public int categoryId()
public Instant createdAt()
public Product deactivate()
public String description()
public final boolean equals(Object o)
public final int hashCode()
public int id()
public List<String> images()
public String name()
public Money price()
public int stock()
public final String toString()
public Product withStock(int value)
```

## ir.ac.store.model.ProductFilter

شیء مقداری معیارهای فیلتر؛ null یعنی بدون محدودیت و امتیاز به معنای حداقل امتیاز است.

### فیلدها

```java
private final Integer categoryId
private final Money minimum
private final Money maximum
private final String brand
private final Integer minimumRating
private final boolean inStockOnly
```

### سازنده‌ها و متدها

```java
public ProductFilter(Integer categoryId, Money minimum, Money maximum, String brand, Integer minimumRating, boolean inStockOnly)
public static ProductFilter all()
public String brand()
public Integer categoryId()
public final boolean equals(Object o)
public final int hashCode()
public boolean inStockOnly()
public Money maximum()
public Money minimum()
public Integer minimumRating()
public final String toString()
```

## ir.ac.store.model.Quantity

شیء مقداری تعداد مثبت؛ صفر برای ردیف سبد مجاز نیست و سرریز جمع تعداد کنترل می‌شود.

### فیلدها

```java
private final int value
```

### سازنده‌ها و متدها

```java
public Quantity(int value)
public Quantity add(Quantity other)
public final boolean equals(Object o)
public final int hashCode()
public final String toString()
public int value()
```

## ir.ac.store.model.Review

موجودیت نظر و امتیاز برای یک خریدار و محصول؛ متن و امتیاز می‌توانند جداگانه ثبت شوند ولی هر دو هم‌زمان خالی نیستند.

### فیلدها

```java
private final int id
private final int userId
private final int productId
private final String text
private final Integer rating
private final Instant createdAt
```

### سازنده‌ها و متدها

```java
public Review(int id, int userId, int productId, String text, Integer rating, Instant createdAt)
public Instant createdAt()
public final boolean equals(Object o)
public final int hashCode()
public int id()
public int productId()
public Integer rating()
public String text()
public final String toString()
public int userId()
```

## ir.ac.store.model.Role

دو نقش CUSTOMER و ADMIN؛ مهمان، نبود نشست است و حساب جداگانه‌ای ندارد.

### فیلدها

```java
public static final Role CUSTOMER
public static final Role ADMIN
```

### سازنده‌ها و متدها

```java
private Role(String $enum$name, int $enum$ordinal)
public static Role valueOf(String name)
public static Role[] values()
```

## ir.ac.store.model.Rules

قواعد مشترک اعتبارسنجی دامنه؛ وابسته به سرویس یا ورودی و خروجی نیست.

### فیلدها

```java

```

### سازنده‌ها و متدها

```java
private Rules()
public static String phone(String value)
public static void require(boolean condition, String message)
public static String text(String value, String label, int maximum)
```

## ir.ac.store.model.ShoppingCart

موجودیت سبد با هویت مالک؛ نگاشت خصوصی محصول به تعداد مثبت، بدون تکرار شناسه و با خروجی کپی‌شده.

### فیلدها

```java
private final int userId
private final Map<Integer, CartItem> items
```

### سازنده‌ها و متدها

```java
public ShoppingCart(int userId)
public void clear()
public List<CartItem> items()
public void put(int productId, Quantity quantity)
public int quantityOf(int productId)
public void remove(int productId)
public int userId()
```

## ir.ac.store.model.SortOption

پنج ترتیب مجاز؛ ارزان‌ترین، گران‌ترین، جدیدترین، محبوب‌ترین و بالاترین امتیاز.

### فیلدها

```java
public static final SortOption CHEAPEST
public static final SortOption MOST_EXPENSIVE
public static final SortOption NEWEST
public static final SortOption MOST_POPULAR
public static final SortOption TOP_RATED
```

### سازنده‌ها و متدها

```java
private SortOption(String $enum$name, int $enum$ordinal)
public static SortOption valueOf(String name)
public static SortOption[] values()
```

## ir.ac.store.model.User

موجودیت حساب با شناسه پایدار؛ نام، تماس و هش رمز قابل تغییرند. نشانی‌ها در Map خصوصی و کلید پیش‌فرض معتبر نگهداری می‌شوند.

### فیلدها

```java
private final int id
private final Role role
private Contact contact
private String name
private String passwordHash
private final Map<Integer, Address> addresses
private Integer defaultAddressId
private int nextAddressId
```

### سازنده‌ها و متدها

```java
public User(int id, Contact contact, String name, String passwordHash, Role role)
public int addAddress(Address address, boolean makeDefault)
public Address address(int key)
public Map<Integer, Address> addresses()
public void changePasswordHash(String hash)
public Contact contact()
public Integer defaultAddressId()
public void editAddress(int key, Address address, boolean makeDefault)
public int id()
public String name()
public String passwordHash()
public void removeAddress(int key)
public Role role()
public void updateProfile(String name, Contact contact)
```

## ir.ac.store.service.CartService

هماهنگ‌کننده عملیات سبد مالک فعلی، کنترل موجودی، قیمت‌گذاری از کاتالوگ و پیش‌نمایش خرید.

### فیلدها

```java
private final StoreState state
private final UserService users
private final ProductService products
```

### سازنده‌ها و متدها

```java
CartService(StoreState state, UserService users, ProductService products)
public void addProduct(int productId, int quantity)
public void changeQuantity(int productId, int quantity)
public void clear()
ShoppingCart currentCart()
public void removeProduct(int productId)
public CartView startCheckout()
public CartView view()
```

## ir.ac.store.service.CartView

نمای تغییرناپذیر سبد برای نمایش؛ ردیف‌های قیمت‌گذاری‌شده و مبلغ محاسبه‌شده را برمی‌گرداند.

### فیلدها

```java
private final List<OrderItem> items
private final Money total
```

### سازنده‌ها و متدها

```java
public CartView(List<OrderItem> items, Money total)
public final boolean equals(Object o)
public final int hashCode()
public List<OrderItem> items()
public final String toString()
public Money total()
```

## ir.ac.store.service.GatewayReceipt

داده خروجی آداپتور درگاه؛ شماره سفارش، مبلغ، مرجع و نتیجه تأیید را به سرویس پرداخت می‌رساند.

### فیلدها

```java
private final int orderId
private final Money amount
private final String reference
private final boolean verified
```

### سازنده‌ها و متدها

```java
public GatewayReceipt(int orderId, Money amount, String reference, boolean verified)
public Money amount()
public final boolean equals(Object o)
public final int hashCode()
public int orderId()
public String reference()
public final String toString()
public boolean verified()
```

## ir.ac.store.service.OrderService

ثبت و مشاهده سفارش، کنترل مالکیت، رزرو و آزادسازی موجودی و ثبت ارسال یا تحویل توسط مدیر.

### فیلدها

```java
private final StoreState state
private final UserService users
private final ProductService products
private final CartService carts
private final Clock clock
```

### سازنده‌ها و متدها

```java
OrderService(StoreState state, UserService users, ProductService products, CartService carts, Clock clock)
public Order adminDetails(int id)
public void advanceOrder(int id, OrderStatus status)
public List<Order> allOrders(OrderStatus status)
public void cancel(int id)
public Order checkout(int addressId)
public Order details(int id)
boolean hasPurchased(int userId, int productId)
public List<Order> myOrders()
Order requireOrder(int id)
```

## ir.ac.store.service.PasswordHasher

مرز الگوریتم رمز؛ ساخت هش و بررسی رمز از منطق حساب جدا شده است.

### فیلدها

```java

```

### سازنده‌ها و متدها

```java
public abstract String hash(String password)
public abstract boolean verify(String password, String encodedHash)
```

## ir.ac.store.service.PaymentGateway

قرارداد کوچک درگاه؛ فقط نتیجه پرداخت را برمی‌گرداند و مجاز به تغییر سفارش محلی نیست.

### فیلدها

```java

```

### سازنده‌ها و متدها

```java
public abstract GatewayReceipt charge(int orderId, Money amount)
```

## ir.ac.store.service.PaymentService

تنها مسیر سرویس برای پرداخت‌شده کردن سفارش؛ مالکیت، وضعیت، مبلغ، شناسه سفارش و یکتایی مرجع را کنترل می‌کند.

### فیلدها

```java
private final StoreState state
private final OrderService orders
private final PaymentGateway gateway
private final Clock clock
```

### سازنده‌ها و متدها

```java
PaymentService(StoreState state, OrderService orders, PaymentGateway gateway, Clock clock)
public List<Payment> history(int orderId)
private boolean isValidReceipt(GatewayReceipt receipt, Order order)
public Payment pay(int orderId)
```

## ir.ac.store.service.Pbkdf2PasswordHasher

پیاده‌سازی مشتق‌سازی یک‌طرفه رمز با PBKDF2WithHmacSHA256، نمک تصادفی و مقایسه بایت‌ها.

### فیلدها

```java
private static final int ITERATIONS
private static final int MIN_PASSWORD_LENGTH
private static final int MAX_PASSWORD_LENGTH
private static final int SALT_LENGTH_BYTES
private static final int KEY_LENGTH_BITS
private final SecureRandom random
```

### سازنده‌ها و متدها

```java
public Pbkdf2PasswordHasher()
private byte[] derive(String password, byte[] salt, int iterations)
public String hash(String password)
public boolean verify(String password, String encodedHash)
```

## ir.ac.store.service.ProductService

پرس‌وجوی کاتالوگ، فیلتر و مرتب‌سازی، عملیات مدیر روی محصول و ثبت تغییرات موجودی؛ رزرو و آزادسازی داخلی است.

### فیلدها

```java
private final StoreState state
private final UserService users
private final Clock clock
```

### سازنده‌ها و متدها

```java
ProductService(StoreState state, UserService users, Clock clock)
public double averageRating(int productId)
public List<Category> categories()
public void changeStock(int id, int newStock, String reason)
private Comparator<Product> comparator(SortOption option)
public Product createProduct(String name, String description, Money price, int stock, int categoryId, String brand, List<String> images)
public void deactivateProduct(int id)
public Product details(int id)
public Product editProduct(int id, String name, String description, Money price, int categoryId, String brand, List<String> images)
public List<Product> inventory()
public List<InventoryChange> inventoryHistory()
private int popularity(int productId)
public List<Product> productsInCategory(int id)
private void recordStockChange(int productId, int actorId, int previousStock, int updatedStock, String reason)
void release(List<OrderItem> items, int actorId)
Product requireAvailable(int id, int quantity)
Category requireCategory(int id)
Product requireProduct(int id)
void reserve(List<OrderItem> items, int actorId)
public List<Product> search(String query, ProductFilter filter, SortOption sort)
```

## ir.ac.store.service.ResetChallenge

داده داخلی سرویس برای کد بازیابی یک‌بارمصرف و زمان انقضا؛ به پروفایل عمومی وارد نمی‌شود.

### فیلدها

```java
private final int userId
private final String token
private final Instant expiresAt
```

### سازنده‌ها و متدها

```java
ResetChallenge(int userId, String token, Instant expiresAt)
public final boolean equals(Object o)
public Instant expiresAt()
public final int hashCode()
public final String toString()
public String token()
public int userId()
```

## ir.ac.store.service.ResetNotifier

قرارداد تحویل کد بازیابی؛ سرویس حساب به کانال مشخص ایمیل، پیامک یا کنسول وابسته نیست.

### فیلدها

```java

```

### سازنده‌ها و متدها

```java
public abstract void send(Contact contact, String token)
```

## ir.ac.store.service.ReviewService

کنترل خرید تأییدشده و ثبت یا اصلاح نظر و امتیاز؛ هر زوج کاربر و محصول تنها یک رکورد دارد.

### فیلدها

```java
private final StoreState state
private final UserService users
private final ProductService products
private final OrderService orders
private final Clock clock
```

### سازنده‌ها و متدها

```java
ReviewService(StoreState state, UserService users, ProductService products, OrderService orders, Clock clock)
public ReviewView addComment(int productId, String text)
public ReviewView rateProduct(int productId, int rating)
public List<ReviewView> reviews(int productId)
private ReviewView save(int productId, String text, Integer rating)
```

## ir.ac.store.service.ReviewView

نمای عمومی نظر؛ شناسه داخلی کاربر، ایمیل، تلفن و اطلاعات اعتبارنامه در آن وجود ندارد.

### فیلدها

```java
private final int id
private final String text
private final Integer rating
```

### سازنده‌ها و متدها

```java
public ReviewView(int id, String text, Integer rating)
public final boolean equals(Object o)
public final int hashCode()
public int id()
public Integer rating()
public String text()
public final String toString()
```

## ir.ac.store.service.SimulatedPaymentGateway

درگاه آموزشی محلی؛ برای هر سفارش تلاش اول شکست می‌خورد و تلاش بعدی رسید تأییدشده می‌دهد.

### فیلدها

```java
private final Set<Integer> attemptedOrders
```

### سازنده‌ها و متدها

```java
public SimulatedPaymentGateway()
public GatewayReceipt charge(int orderId, Money amount)
```

## ir.ac.store.service.StoreApplication

ترکیب سرویس‌ها و دریافت وابستگی‌ها از بیرون؛ داده‌های نمونه را با همان قواعد سرویس‌ها می‌سازد.

### فیلدها

```java
private final UserService users
private final ProductService products
private final CartService carts
private final OrderService orders
private final PaymentService payments
private final ReviewService reviews
```

### سازنده‌ها و متدها

```java
public StoreApplication(PasswordHasher hasher, ResetNotifier notifier, PaymentGateway gateway, Clock clock)
public CartService carts()
public OrderService orders()
public PaymentService payments()
public ProductService products()
public ReviewService reviews()
public void seedDemoData(String adminPassword)
public UserService users()
```

## ir.ac.store.service.StoreState

ساختار داخلی بسته service برای Map و Listهای حافظه؛ لایه مستقل Repository یا Storage ایجاد نشده است.

### فیلدها

```java
final Map<Integer, User> users
final Map<Integer, Category> categories
final Map<Integer, Product> products
final Map<Integer, ShoppingCart> carts
final Map<Integer, Order> orders
final Map<Integer, Payment> payments
final Map<Integer, Review> reviews
final List<InventoryChange> inventoryChanges
final Set<String> successfulReferences
 int nextUserId
 int nextProductId
 int nextOrderId
 int nextPaymentId
 int nextReviewId
```

### سازنده‌ها و متدها

```java
StoreState()
```

## ir.ac.store.service.UserProfile

نمای امن پروفایل همراه کپی نشانی‌ها؛ هش رمز و کد بازیابی عمداً در این قرارداد نیست.

### فیلدها

```java
private final int id
private final String name
private final Contact contact
private final Role role
private final Map<Integer, Address> addresses
private final Integer defaultAddressId
```

### سازنده‌ها و متدها

```java
public UserProfile(int id, String name, Contact contact, Role role, Map<Integer, Address> addresses, Integer defaultAddressId)
public Map<Integer, Address> addresses()
public Contact contact()
public Integer defaultAddressId()
public final boolean equals(Object o)
public final int hashCode()
public int id()
public String name()
public Role role()
public final String toString()
```

## ir.ac.store.service.UserService

ثبت‌نام، ورود و خروج، کنترل نشست و نقش، پروفایل، نشانی و چرخه بازیابی رمز را هماهنگ می‌کند.

### فیلدها

```java
private static final Duration RESET_TOKEN_LIFETIME
private final StoreState state
private final PasswordHasher hasher
private final ResetNotifier notifier
private final Clock clock
private final Map<Integer, ResetChallenge> challenges
private Integer currentUserId
```

### سازنده‌ها و متدها

```java
UserService(StoreState state, PasswordHasher hasher, ResetNotifier notifier, Clock clock)
public int addAddress(Address address, boolean makeDefault)
public Map<Integer, Address> addresses()
UserProfile createAccount(String name, String contact, String password, Role role)
public void editAddress(int key, Address address, boolean makeDefault)
private void ensureUnique(Contact contact, Integer exceptId)
private User findByContact(Contact contact)
public UserProfile login(String contact, String password)
public void logout()
public UserProfile profile()
private UserProfile profileOf(User user)
public UserProfile register(String name, String contact, String password)
public void removeAddress(int key)
public void requestPasswordReset(String contact)
User requireAdmin()
User requireUser()
public void resetPassword(String contact, String token, String newPassword)
public UserProfile updateProfile(String name, String contact)
```
