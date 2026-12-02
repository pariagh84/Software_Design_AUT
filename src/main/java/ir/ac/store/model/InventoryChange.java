package ir.ac.store.model;

import java.time.Instant;

public record InventoryChange(
        int productId, int actorId, int before, int after, String reason, Instant createdAt) {
    public InventoryChange {
        Rules.require(
                productId > 0 && actorId > 0 && before >= 0 && after >= 0 && createdAt != null,
                "تغییر موجودی نامعتبر است");
        reason = Rules.text(reason, "دلیل تغییر", 200);
    }
}
