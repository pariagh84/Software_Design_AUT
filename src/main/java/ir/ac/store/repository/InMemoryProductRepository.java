package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

public final class InMemoryProductRepository implements ProductRepository {
    private final AvailableId availableId = new AvailableId();
    private final Map<Integer, Product> rows = new LinkedHashMap<>();
    private final List<InventoryChange> changes = new ArrayList<>();
    private final Map<Integer, Category> categories = new LinkedHashMap<>();
    private final ReviewRepository reviews;

    public InMemoryProductRepository(ReviewRepository reviews, List<Category> initial) {
        this.reviews = Objects.requireNonNull(reviews);
        for (Category category : initial) {
            categories.put(category.id(), category);
        }
    }

    @Override
    public int nextId() {
        return availableId.findIn(rows.keySet());
    }

    @Override
    public void save(Product value) {
        rows.put(value.id(), value);
    }

    @Override
    public Optional<Product> findById(int id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public List<Category> activeCategories() {
        return categories.values().stream().filter(Category::active).toList();
    }

    @Override
    public Optional<Category> category(int id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Product> search(String query, ProductFilter filter, SortOption sort) {
        boolean needsReviewStats =
                filter.minimumRating() != null
                        || sort == SortOption.MOST_POPULAR
                        || sort == SortOption.TOP_RATED;

        Map<Integer, ReviewStats> reviewStats =
                needsReviewStats ? aggregateReviewStats() : Map.of();

        String searchTerm = query.trim().toLowerCase(Locale.ROOT);
        return rows.values().stream()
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

    @Override
    public List<Product> all() {
        return List.copyOf(rows.values());
    }

    @Override
    public void log(InventoryChange change) {
        changes.add(change);
    }

    @Override
    public List<InventoryChange> history() {
        return List.copyOf(changes);
    }

    private static final ReviewStats EMPTY_REVIEW_STATS =
            new ReviewStats(0, 0, 0);

    private Map<Integer, ReviewStats> aggregateReviewStats() {
        Map<Integer, ReviewStats> stats = new HashMap<>();

        for (Review review : reviews.all()) {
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
}
