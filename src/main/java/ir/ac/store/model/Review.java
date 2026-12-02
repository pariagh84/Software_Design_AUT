package ir.ac.store.model;

import java.time.Instant;

/** One customer review per product; text and score may be submitted separately. */
public record Review(
        int id, int userId, int productId, String text, Integer rating, Instant createdAt) {
    public Review {
        Rules.require(
                id > 0 && userId > 0 && productId > 0 && createdAt != null, "نظر نامعتبر است");
        if (text != null) {
            text = Rules.text(text, "متن نظر", 1000);
        }
        if (rating != null) {
            Rules.require(rating >= 1 && rating <= 5, "امتیاز باید بین یک تا پنج باشد");
        }
        Rules.require(text != null || rating != null, "نظر یا امتیاز الزامی است");
    }
}
