package ir.ac.store.model;

import java.time.Instant;
import java.util.List;

/** Entity snapshot; legal transitions are enforced by transitionTo. */
public record Order(
        int id,
        int userId,
        List<OrderItem> items,
        Address shippingAddress,
        OrderStatus status,
        Instant createdAt) {
    public Order {
        Rules.require(
                id > 0 && userId > 0 && items != null && !items.isEmpty(),
                "سفارش خالی یا نامعتبر است");
        Rules.require(
                shippingAddress != null && status != null && createdAt != null,
                "اطلاعات سفارش ناقص است");
        items = List.copyOf(items);
    }

    public Money total() {
        return items.stream().map(OrderItem::lineTotal).reduce(Money.zero(), Money::add);
    }

    public Order transitionTo(OrderStatus next) {
        boolean allowed =
                switch (status) {
                    case PENDING_PAYMENT ->
                            next == OrderStatus.PAID || next == OrderStatus.CANCELLED;
                    case PAID -> next == OrderStatus.SHIPPED;
                    case SHIPPED -> next == OrderStatus.DELIVERED;
                    default -> false;
                };
        Rules.require(allowed, "تغییر وضعیت سفارش مجاز نیست");
        return new Order(id, userId, items, shippingAddress, next, createdAt);
    }

    public boolean isPurchased() {
        return status == OrderStatus.PAID
                || status == OrderStatus.SHIPPED
                || status == OrderStatus.DELIVERED;
    }
}
