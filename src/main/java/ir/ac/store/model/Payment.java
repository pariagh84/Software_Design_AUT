package ir.ac.store.model;

import java.time.Instant;

/** One payment attempt. A retry creates a new identity. */
public record Payment(
        int id,
        int orderId,
        Money amount,
        PaymentStatus status,
        String reference,
        Instant createdAt) {
    public Payment {
        Rules.require(
                id > 0 && orderId > 0 && amount != null && status != null && createdAt != null,
                "پرداخت نامعتبر است");
        reference = Rules.text(reference, "مرجع پرداخت", 120);
    }
}
