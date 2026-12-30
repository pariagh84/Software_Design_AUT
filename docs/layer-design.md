# طراحی لایه‌های فروشگاه

کنترل‌گرهای پکیج cli ورودی را از ConsoleIo می‌گیرند و اعداد و گزینه‌ها را به نوع مناسب تبدیل می‌کنند. سرویس‌ها مالکیت، مجوز و قواعد خرید را بررسی می‌کنند. مخزن مسئول جست‌وجو و ثبت است. برای اختصار، پسوند Repository از نام مخزن‌ها در جدول اول حذف شده است. در مسیرهای نیازمند ورود، شناسهٔ نشست با UserRepository.findById به حساب تبدیل می‌شود.

ردیف ستاره‌دار مسیر لغو در همان فرایند خرید است.

## قابلیت‌ها

| شناسه | هدف کاربر | کنترل‌گر و منو | ورودی کنترل‌گر | متد سرویس و دامنه | قاعده و نتیجهٔ مورد انتظار | عملیات مخزن با حذف پسوند Repository |
|---|---|---|---|---|---|---|
| US01 | ثبت‌نام | AccountMenu / حساب / ۱ | نام، تماس، رمز | UserService.register | ایمیل یا تلفن معتبر و یکتا؛ رمز غیرخالی و هش‌شده؛ ایجاد حساب و سبد. | User.findByContact, nextId, save / Cart.save |
| US02 | ورود | AccountMenu / حساب / ۲ | تماس و رمز | UserService.login | تماس و رمز صحیح؛ خطای مناسب برای ورودی خالی یا نادرست. | User.findByContact |
| US03 | خروج | AccountMenu / حساب / ۳ | بدون ورودی | UserService.logout | نشست حذف می‌شود؛ پروفایل، سبد و سفارش بدون ورود قابل دسترسی نیست. | پاک کردن نشست در UserService بدون مراجعه به مخزن |
| US04 | فراموشی رمز | AccountMenu / حساب / ۴ و ۵ | تماس، کد و رمز جدید | UserService.requestPasswordReset; resetPassword | تماس ثبت‌شده، کد یک‌بارمصرف و انقضای ده‌دقیقه‌ای؛ ابطال نشست همان حساب. | User.findByContact, saveChallenge, challengeFor, save, clearChallenge |
| US05 | مشاهده پروفایل | AccountMenu / حساب / ۶ | بدون ورودی | UserService.profile | نمای UserProfile بدون رمز، هش یا کد بازیابی. | User.findById |
| US06 | ویرایش پروفایل | AccountMenu / حساب / ۷ | نام و تماس جدید | UserService.updateProfile | نام و تماس معتبر؛ جلوگیری از تماس تکراری و تغییر ناقص. | User.findById, findByContact, save, clearChallenge |
| US07 | مدیریت نشانی | AccountMenu / حساب / ۸ تا ۱۱ | کلید، نشانی و گزینهٔ پیش‌فرض | UserService.addAddress; editAddress; removeAddress; addresses | نشانی معتبر و متعلق به کاربر؛ نگهداری یک نشانی پیش‌فرض. | User.findById, save |
| US08 | مشاهده محصولات | CatalogMenu / محصولات / ۱ | بدون ورودی | ProductService.search | فقط فعال‌ها؛ قیمت و موجودی نامنفی در سازنده Product. | Product.search |
| US09 | جزئیات محصول | CatalogMenu / محصولات / ۲ | شناسهٔ محصول | ProductService.details; averageRating; ReviewService.reviews | نام، شرح، قیمت، مسیر تصاویر، موجودی، دسته، امتیاز و نظرات. | Product.findById / Review.forProduct |
| US10 | جستجو | CatalogMenu / محصولات / ۳ | عبارت جست‌وجو | ProductService.search | حداکثر ۱۰۰ نویسه، فقط فعال‌ها و پیام روشن برای نتیجه خالی. | Product.search |
| US11 | فیلتر | CatalogMenu / محصولات / ۴ | دسته، بازهٔ قیمت، برند، امتیاز و موجودی | ProductFilter; ProductService.search | دسته موجود، قیمت نامنفی و بازه صحیح، برند، حداقل امتیاز و موجود بودن. | Product.category در صورت تعیین دسته، search / Review.all فقط برای فیلتر امتیاز یا ترتیب محبوبیت و امتیاز |
| US12 | مرتب‌سازی | CatalogMenu / محصولات / ۴ | گزینهٔ مرتب‌سازی | ProductService.search | فقط پنج مقدار SortOption؛ شناسه معیار رفع تساوی است. | Product.search / Review.all فقط برای فیلتر امتیاز یا ترتیب محبوبیت و امتیاز |
| US13 | مشاهده دسته‌ها | CatalogMenu / محصولات / ۵ | بدون ورودی | ProductService.categories | فقط دسته فعال با نام غیرخالی. | Product.activeCategories |
| US14 | محصولات یک دسته | CatalogMenu / محصولات / ۶ | شناسهٔ دسته | ProductService.productsInCategory | وجود و فعال بودن دسته، محصول فعال و پیام نتیجه خالی. | Product.category, search |
| US15 | افزودن به سبد | CartMenu / سبد / ۱ | شناسهٔ محصول و تعداد | CartService.addProduct | تعداد تجمیعی از موجودی بیشتر نمی‌شود؛ ردیف تکراری ایجاد نمی‌شود. | Cart.findByOwner, save / Product.findById |
| US16 | مشاهده سبد | CartMenu / سبد / ۲ | بدون ورودی | CartService.view | مالک از نشست؛ مبلغ از قیمت کاتالوگ، بدون ورودی قیمت از مشتری. | Cart.findByOwner / Product.findById |
| US17 | تغییر تعداد | CartMenu / سبد / ۳ | محصول و تعداد جدید | CartService.changeQuantity | حداقل یک، حداکثر موجودی و فقط سبد همان نشست. | Cart.findByOwner, save / Product.findById |
| US18 | حذف محصول از سبد | CartMenu / سبد / ۴ | شناسهٔ محصول | CartService.removeProduct | وجود ردیف و مالکیت؛ نبود ردیف خطاست. | Cart.findByOwner, save / Product.findById (view) |
| US19 | خالی کردن سبد | CartMenu / سبد / ۵ | بدون ورودی | CartService.clear | سبد همان مالک خالی و مبلغ صفر می‌شود. | Cart.findByOwner, save |
| US20 | شروع خرید | CartMenu / سبد / ۶ | بدون ورودی | CartService.startCheckout | ورود، سبد غیرخالی و بازبینی فعال بودن و موجودی تمام ردیف‌ها. | Cart.findByOwner / Product.findById |
| US21 | انتخاب نشانی ارسال | OrderMenu / سفارش / ۱ | کلید نشانی ارسال | OrderService.checkout; User.address | کلید نشانی فقط در نشانی‌های کاربر فعلی جستجو می‌شود. رزرو موجودی، ثبت سفارش و تخلیهٔ سبد انجام می‌شود. | User.findById / Cart.findByOwner, save / Product.findById, save, log / Order.nextId, save |
| US22 | مشاهده مبلغ نهایی | OrderMenu / سفارش / ۱ و ۴ | ۱ کلید نشانی، ۴ شناسهٔ سفارش | OrderService.checkout یا OrderService.details سپس Order.total | قیمت ثبت‌شده سرور، مبلغ مشتق‌شده و نداشتن setter برای مبلغ. | ۱ همان US21، ۴ Order.findById |
| US23 | پرداخت سفارش | OrderMenu / سفارش / ۲ | شناسهٔ سفارش | PaymentService.pay | فقط سفارش در انتظار متعلق به مشتری؛ پرداخت موفق مجدد رد می‌شود. | Order.findById, save / Payment.nextId, hasVerified, append |
| US24 | پرداخت ناموفق | OrderMenu / سفارش / ۲ و ۵ | شناسهٔ سفارش | PaymentService.pay; history | FAILED؛ سفارش در انتظار می‌ماند و تلاش دوباره امکان‌پذیر است. | Order.findById / Payment.nextId, hasVerified (برای رسید معتبر), append / history فقط در گزینهٔ ۵ |
| US25 | تأیید پرداخت | OrderMenu / درون سرویس پرداخت | رسید درگاه در مسیر پرداخت | PaymentGateway.charge; PaymentService.pay | رسید تأییدشده، مبلغ و سفارش منطبق، مرجع موفق استفاده‌نشده. | Order.findById / Payment.nextId, hasVerified, append / Order.save در موفقیت |
| US26 | مشاهده سفارش‌ها | OrderMenu / سفارش / ۳ | بدون ورودی | OrderService.myOrders | فقط سفارش‌های مالک فعلی همراه وضعیت. | Order.forOwner |
| US27 | جزئیات سفارش | OrderMenu / سفارش / ۴ | شناسهٔ سفارش | OrderService.details | وجود و مالکیت؛ ردیف، تعداد، قیمت، مبلغ، نشانی و وضعیت. | Order.findById |
| US28 | مشاهده موجودی | AdminMenu / مدیریت / ۱ | بدون ورودی | ProductService.inventory | گزارش کامل انبار فقط برای مدیر؛ موجودی قابل فروش به‌روز است. | Product.all |
| US29 | تغییر موجودی | AdminMenu / مدیریت / ۲ و ۳ | محصول، مقدار و علت | ProductService.changeStock; inventoryHistory | فقط مدیر، محصول موجود، مقدار نامنفی و ثبت قبل/بعد و دلیل. | Product.findById, save, log, history / Order.reservedFor |
| US30 | ثبت نظر | ReviewMenu / نظرات / ۱ | محصول و متن نظر | ReviewService.addComment | ورود و خرید پرداخت‌شده؛ متن غیرخالی و حداکثر ۱۰۰۰ نویسه. | Order.hasPurchased / Product.findById / Review.find, nextId, save |
| US31 | ثبت امتیاز | ReviewMenu / نظرات / ۲ | محصول و امتیاز | ReviewService.rateProduct | خرید پرداخت‌شده و عدد ۱ تا ۵؛ اصلاح امتیاز قبلی همان خریدار. | Order.hasPurchased / Product.findById / Review.find, nextId, save |
| US32 | مشاهده نظرات | ReviewMenu / نظرات / ۳ | شناسهٔ محصول | ReviewService.reviews | نمایش رکورد معتبر بدون اطلاعات تماس و شناسه کاربر. | Product.findById / Review.forProduct |
| US33 | ایجاد محصول | AdminMenu / مدیریت / ۴ | نام، شرح، قیمت، تعداد، دسته، برند و تصویر | ProductService.categories; createProduct | فقط مدیر؛ نام، قیمت، موجودی و دسته معتبر. | Product.activeCategories, category, nextId, save, log |
| US34 | ویرایش محصول | AdminMenu / مدیریت / ۵ و ۲ | شناسه و مشخصات جدید | ProductService.editProduct; changeStock | کنترل نقش و وجود؛ حفظ شناسه و تاریخ؛ موجودی با سابقه جدا تغییر می‌کند. | Product.findById, category, save, log / Order.reservedFor |
| US35 | غیرفعال‌سازی محصول | AdminMenu / مدیریت / ۶ | شناسهٔ محصول | ProductService.deactivateProduct | خرید تازه متوقف می‌شود؛ ردیف‌های سفارش‌های قدیمی باقی می‌مانند. | Product.findById, save |
| US36 | مدیریت سفارش‌ها | AdminMenu / مدیریت / ۷ تا ۱۰ | شناسه، وضعیت یا فیلتر | OrderService.allOrders; adminDetails; advanceOrder | فقط مدیر؛ فیلتر وضعیت؛ بدون اطلاعات حساس پرداخت؛ گذار معتبر ارسال و تحویل. | Order.byStatus, findById, save |
| US21* | لغو سفارش در انتظار | OrderMenu / سفارش / ۶ | شناسهٔ سفارش | OrderService.cancel | فقط مالک می‌تواند پیش از پرداخت لغو کند. موجودی به انبار بازمی‌گردد. | Order.findById, save / Product.findById, save, log |

## قراردادها

| مخزن | امضای متد | داستان‌ها | قرارداد ورودی و نتیجه | خطای دسترسی |
|---|---|---|---|---|
| CartRepository | Optional<ShoppingCart> findByOwner(int userId) | US15–21 | Return the owner’s cart or empty for an unknown owner. | DataAccessException |
| CartRepository | void save(ShoppingCart cart) | US01,15,17–19,21 | Store the current contents by owner, replacing any previous cart. | DataAccessException |
| OrderRepository | int nextId() | US21 | Return the smallest unused positive ID without reserving it. | DataAccessException |
| OrderRepository | void save(Order value) | US21*,23,25,36 | Insert or replace by ID. Subsequent reads see this value. | DataAccessException |
| OrderRepository | Optional<Order> findById(int id) | US21*,22–25,27,36 | Return the record for this ID or empty if absent. | DataAccessException |
| OrderRepository | List<Order> forOwner(int userId) | US26 | Return orders belonging to this user or an empty list. | DataAccessException |
| OrderRepository | List<Order> byStatus(OrderStatus status) | US36 | Return matching orders, all for null, or an empty list. | DataAccessException |
| OrderRepository | boolean hasPurchased(int userId, int productId) | US30,31 | Return true for a qualifying purchase by this user, false otherwise. | DataAccessException |
| OrderRepository | long reservedFor(int productId) | US29,34 | Sum pending units of this product, zero when none. | DataAccessException |
| PaymentRepository | int nextId() | US23–25 | Return smallest unused positive ID without consuming it. | DataAccessException |
| PaymentRepository | boolean hasVerified(String reference) | US23–25 | True if a successful attempt used this normalized reference, false otherwise. | DataAccessException |
| PaymentRepository | void append(Payment payment) | US23–25 | Record a new attempt in history. A duplicate attempt ID fails. | DataAccessException |
| PaymentRepository | List<Payment> history(int orderId) | US24 | Return this order’s attempts or an empty list. | DataAccessException |
| ProductRepository | int nextId() | US33 | Return the smallest unused positive ID without reserving it. | DataAccessException |
| ProductRepository | void save(Product value) | US21*,29,33–35 | Insert or replace by ID. Subsequent reads see this value. | DataAccessException |
| ProductRepository | Optional<Product> findById(int id) | US09,15–18,20,21*,29–32,34,35 | Return the record for this ID or empty if absent. | DataAccessException |
| ProductRepository | List<Category> activeCategories() | US13,33 | Return active categories or an empty list. | DataAccessException |
| ProductRepository | Optional<Category> category(int id) | US11,14,33,34 | Return category by ID or empty. | DataAccessException |
| ProductRepository | List<Product> search(String query, ProductFilter filter, SortOption sort) | US08,10–12,14 | Match active products by text and filter, ordered by sort then ID. Empty list if none. | DataAccessException |
| ProductRepository | List<Product> all() | US28 | Return inventory including inactive products or an empty list. | DataAccessException |
| ProductRepository | void log(InventoryChange change) | US21*,29,33,34 | Append this stock event to history. | DataAccessException |
| ProductRepository | List<InventoryChange> history() | US29 | Return all stock events or an empty list. | DataAccessException |
| ReviewRepository | int nextId() | US30,31 | Return the smallest unused positive ID without reserving it. | DataAccessException |
| ReviewRepository | void save(Review value) | US30,31 | Insert or replace by ID. Subsequent reads see this value. | DataAccessException |
| ReviewRepository | Optional<Review> find(int userId, int productId) | US30,31 | Return this buyer’s review for this product or empty. | DataAccessException |
| ReviewRepository | List<Review> forProduct(int productId) | US09,32 | Return this product’s reviews or an empty list. | DataAccessException |
| ReviewRepository | List<Review> all() | US11,12 | Return all reviews for one-pass ranking, empty if none. | DataAccessException |
| UserRepository | int nextId() | US01 | Return the smallest unused positive ID without reserving it. | DataAccessException |
| UserRepository | void save(User value) | US01,04,06,07 | Insert or replace by ID. Subsequent reads see this value. | DataAccessException |
| UserRepository | Optional<User> findById(int id) | US05–07,15–31,33–36 | Return the record for this ID or empty if absent. | DataAccessException |
| UserRepository | Optional<User> findByContact(Contact contact) | US01,02,04,06 | Return the account matching normalized contact or empty. | DataAccessException |
| UserRepository | void saveChallenge(ResetChallenge challenge) | US04 | Replace the previous token for this account. | DataAccessException |
| UserRepository | Optional<ResetChallenge> challengeFor(int userId) | US04 | Return the stored challenge for this account or empty. | DataAccessException |
| UserRepository | void clearChallenge(int userId) | US04,06 | Remove this account’s token if present. Future reads return empty. | DataAccessException |
