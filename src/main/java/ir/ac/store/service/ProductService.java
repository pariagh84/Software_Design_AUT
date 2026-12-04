package ir.ac.store.service;

import ir.ac.store.model.Category;
import ir.ac.store.model.InventoryChange;
import ir.ac.store.model.Money;
import ir.ac.store.model.OrderItem;
import ir.ac.store.model.OrderStatus;
import ir.ac.store.model.Product;
import ir.ac.store.model.ProductFilter;
import ir.ac.store.model.Review;
import ir.ac.store.model.Rules;
import ir.ac.store.model.SortOption;
import ir.ac.store.model.User;

import java.time.Clock;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Catalog queries and administrator-controlled product/inventory changes. */
public final class ProductService {
    private final StoreState state;
    private final UserService users;
    private final Clock clock;

    ProductService(StoreState state, UserService users, Clock clock) {
        this.state = state;
        this.users = users;
        this.clock = clock;
    }

    public List<Category> categories() {
        return state.categories.values().stream().filter(Category::active).toList();
    }

    Category requireCategory(int id) {
        Category category = state.categories.get(id);
        Rules.require(category != null && category.active(), "دسته فعال وجود ندارد");
        return category;
    }

    Product requireProduct(int id) {
        Product product = state.products.get(id);
        Rules.require(product != null, "محصول وجود ندارد");
        return product;
    }

    Product requireAvailable(int id, int quantity) {
        Product product = requireProduct(id);
        Rules.require(product.active(), "محصول غیرفعال است");
        Rules.require(quantity > 0 && quantity <= product.stock(), "موجودی کافی نیست");
        return product;
    }

    public Product details(int id) {
        Product product = requireProduct(id);
        Rules.require(product.active(), "محصول غیرفعال است");
        return product;
    }

    public List<Product> search(String query, ProductFilter filter, SortOption sort) {
        Rules.require(query != null && query.length() <= 100, "جستجو حداکثر صد نویسه دارد");
        Rules.require(filter != null && sort != null, "فیلتر یا ترتیب نامعتبر است");
        if (filter.categoryId() != null) {
            requireCategory(filter.categoryId());
        }
        boolean needsReviewStats =
                filter.minimumRating() != null
                        || sort == SortOption.MOST_POPULAR
                        || sort == SortOption.TOP_RATED;

        Map<Integer, ReviewStats> reviewStats =
                needsReviewStats ? aggregateReviewStats() : Map.of();

        String searchTerm = query.trim().toLowerCase(Locale.ROOT);
        return state.products.values().stream()
                .filter(Product::active)
                .filter(
                        product ->
                                (product.name() + " " + product.description())
                                        .toLowerCase(Locale.ROOT)
                                        .contains(searchTerm))
                .filter(
                        product ->
                                filter.categoryId() == null
                                        || product.categoryId() == filter.categoryId())
                .filter(
                        product ->
                                filter.minimum() == null
                                        || product.price().compareTo(filter.minimum()) >= 0)
                .filter(
                        product ->
                                filter.maximum() == null
                                        || product.price().compareTo(filter.maximum()) <= 0)
                .filter(
                        product ->
                                filter.brand() == null
                                        || product.brand().equalsIgnoreCase(filter.brand()))
                .filter(
                        product ->
                                filter.minimumRating() == null
                                        || reviewStats.getOrDefault(
                                                        product.id(), EMPTY_REVIEW_STATS)
                                                .averageRating()
                                                >= filter.minimumRating())
                .filter(product -> !filter.inStockOnly() || product.stock() > 0)
                .sorted(comparator(sort, reviewStats).thenComparingInt(Product::id))
                .toList();
    }

    public List<Product> productsInCategory(int id) {
        requireCategory(id);
        return search("", new ProductFilter(id, null, null, null, null, false), SortOption.NEWEST);
    }

    public double averageRating(int productId) {
        requireProduct(productId);
        return state.reviews.values().stream()
                .filter(review -> review.productId() == productId && review.rating() != null)
                .mapToInt(Review::rating)
                .average()
                .orElse(0.0);
    }

    private static final ReviewStats EMPTY_REVIEW_STATS =
            new ReviewStats(0, 0, 0);

    private Map<Integer, ReviewStats> aggregateReviewStats() {
        Map<Integer, ReviewStats> stats = new HashMap<>();

        for (Review review : state.reviews.values()) {
            boolean hasRating = review.rating() != null;

            ReviewStats current = new ReviewStats(
                    1,
                    hasRating ? review.rating() : 0,
                    hasRating ? 1 : 0
            );

            stats.merge(review.productId(), current, ReviewStats::plus);
        }

        return stats;
    }

    private Comparator<Product> comparator(
            SortOption option,
            Map<Integer, ReviewStats> reviewStats) {

        return switch (option) {
            case CHEAPEST ->
                    Comparator.comparing(Product::price);

            case MOST_EXPENSIVE ->
                    Comparator.comparing(Product::price).reversed();

            case NEWEST ->
                    Comparator.comparing(Product::createdAt).reversed();

            case MOST_POPULAR ->
                    Comparator.<Product>comparingLong(
                            product -> reviewStats.getOrDefault(
                                    product.id(), EMPTY_REVIEW_STATS).reviewCount()
                    ).reversed();

            case TOP_RATED ->
                    Comparator.<Product>comparingDouble(
                            product -> reviewStats.getOrDefault(
                                    product.id(), EMPTY_REVIEW_STATS).averageRating()
                    ).reversed();
        };
    }

    private record ReviewStats(
            long reviewCount,
            long ratingTotal,
            long ratingCount) {

        ReviewStats plus(ReviewStats other) {
            return new ReviewStats(
                    reviewCount + other.reviewCount,
                    ratingTotal + other.ratingTotal,
                    ratingCount + other.ratingCount
            );
        }

        double averageRating() {
            return ratingCount == 0
                    ? 0.0
                    : (double) ratingTotal / ratingCount;
        }
    }

    public Product createProduct(
            String name,
            String description,
            Money price,
            int stock,
            int categoryId,
            String brand,
            List<String> images) {
        User admin = users.requireAdmin();
        requireCategory(categoryId);
        Product product =
                new Product(
                        state.nextProductId,
                        name,
                        description,
                        price,
                        stock,
                        categoryId,
                        brand,
                        images,
                        true,
                        clock.instant());
        state.products.put(product.id(), product);
        state.nextProductId++;
        recordStockChange(product.id(), admin.id(), 0, stock, "CREATE");
        return product;
    }

    public Product editProduct(
            int id,
            String name,
            String description,
            Money price,
            int categoryId,
            String brand,
            List<String> images) {
        users.requireAdmin();
        Product existingProduct = requireProduct(id);
        requireCategory(categoryId);
        Product updatedProduct =
                new Product(
                        id,
                        name,
                        description,
                        price,
                        existingProduct.stock(),
                        categoryId,
                        brand,
                        images,
                        existingProduct.active(),
                        existingProduct.createdAt());
        state.products.put(id, updatedProduct);
        return updatedProduct;
    }

    public void deactivateProduct(int id) {
        users.requireAdmin();
        state.products.put(id, requireProduct(id).deactivate());
    }

    public List<Product> inventory() {
        users.requireAdmin();
        return List.copyOf(state.products.values());
    }

    public void changeStock(int id, int newStock, String reason) {
        User admin = users.requireAdmin();
        Product existingProduct = requireProduct(id);

        String validatedReason = Rules.text(reason, "دلیل تغییر", 200);

        long reservedStock = state.orders.values().stream()
                .filter(order -> order.status() == OrderStatus.PENDING_PAYMENT)
                .flatMap(order -> order.items().stream())
                .filter(item -> item.productId() == id)
                .mapToLong(item -> item.quantity().value())
                .sum();

        Rules.require(
                (long) newStock + reservedStock <= Integer.MAX_VALUE,
                "با احتساب موجودی رزروشده، مقدار موجودی از محدوده عددی خارج می‌شود"
        );

        Product updatedProduct = existingProduct.withStock(newStock);
        state.products.put(id, updatedProduct);

        recordStockChange(
                id, admin.id(), existingProduct.stock(), newStock, validatedReason);
    }

    public List<InventoryChange> inventoryHistory() {
        users.requireAdmin();
        return List.copyOf(state.inventoryChanges);
    }

    void reserve(List<OrderItem> items, int actorId) {
        for (OrderItem item : items) {
            requireAvailable(item.productId(), item.quantity().value());
        }
        for (OrderItem item : items) {
            Product product = requireProduct(item.productId());
            int updatedStock = product.stock() - item.quantity().value();
            state.products.put(product.id(), product.withStock(updatedStock));
            recordStockChange(
                    product.id(), actorId, product.stock(), updatedStock, "RESERVE_FOR_ORDER");
        }
    }

    void release(List<OrderItem> items, int actorId) {
        Map<Integer, Integer> stockAfterRelease = new LinkedHashMap<>();
        for (OrderItem item : items) {
            long updatedStock =
                    (long) requireProduct(item.productId()).stock() + item.quantity().value();
            Rules.require(updatedStock <= Integer.MAX_VALUE, "موجودی از محدوده عددی خارج می‌شود");
            stockAfterRelease.put(item.productId(), (int) updatedStock);
        }
        for (OrderItem item : items) {
            Product product = requireProduct(item.productId());
            int updatedStock = stockAfterRelease.get(product.id());
            state.products.put(product.id(), product.withStock(updatedStock));
            recordStockChange(
                    product.id(),
                    actorId,
                    product.stock(),
                    updatedStock,
                    "RELEASE_CANCELLED_ORDER");
        }
    }

    private void recordStockChange(
            int productId, int actorId, int previousStock, int updatedStock, String reason) {
        state.inventoryChanges.add(
                new InventoryChange(
                        productId, actorId, previousStock, updatedStock, reason, clock.instant()));
    }
}
