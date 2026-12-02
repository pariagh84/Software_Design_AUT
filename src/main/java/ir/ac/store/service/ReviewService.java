package ir.ac.store.service;

import ir.ac.store.model.Review;
import ir.ac.store.model.Rules;
import ir.ac.store.model.User;

import java.time.Clock;
import java.util.List;

/** Purchase eligibility is checked for both text and rating. */
public final class ReviewService {
    private final StoreState state;
    private final UserService users;
    private final ProductService products;
    private final PurchaseHistory purchases;
    private final Clock clock;

    ReviewService(
            StoreState state,
            UserService users,
            ProductService products,
            PurchaseHistory purchases,
            Clock clock) {
        this.state = state;
        this.users = users;
        this.products = products;
        this.purchases = purchases;
        this.clock = clock;
    }

    public ReviewView addComment(int productId, String text) {
        return save(productId, Rules.text(text, "متن نظر", 1000), null);
    }

    public ReviewView rateProduct(int productId, int rating) {
        Rules.require(rating >= 1 && rating <= 5, "امتیاز باید بین یک تا پنج باشد");
        return save(productId, null, rating);
    }

    private ReviewView save(int productId, String text, Integer rating) {
        User user = users.requireUser();
        products.requireProduct(productId);
        Rules.require(
                purchases.hasPurchased(user.id(), productId),
                "فقط خریدار محصول می‌تواند نظر یا امتیاز بدهد");
        Review previous =
                state.reviews.values().stream()
                        .filter(
                                review ->
                                        review.userId() == user.id()
                                                && review.productId() == productId)
                        .findFirst()
                        .orElse(null);
        int id = previous == null ? state.nextReviewId : previous.id();
        Review review =
                new Review(
                        id,
                        user.id(),
                        productId,
                        text != null ? text : previous == null ? null : previous.text(),
                        rating != null ? rating : previous == null ? null : previous.rating(),
                        clock.instant());
        state.reviews.put(id, review);
        if (previous == null) {
            state.nextReviewId++;
        }
        return new ReviewView(review.id(), review.text(), review.rating());
    }

    public List<ReviewView> reviews(int productId) {
        products.requireProduct(productId);
        return state.reviews.values().stream()
                .filter(review -> review.productId() == productId)
                .map(review -> new ReviewView(review.id(), review.text(), review.rating()))
                .toList();
    }
}
