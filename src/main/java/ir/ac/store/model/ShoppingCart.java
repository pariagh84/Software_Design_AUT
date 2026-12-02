package ir.ac.store.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AF: items maps product identity to a positive quantity; absence means zero. RI: each map key
 * equals its CartItem.productId; values are non-null and immutable.
 */
public final class ShoppingCart {
    private final int userId;
    private final Map<Integer, CartItem> items = new LinkedHashMap<>();

    public ShoppingCart(int userId) {
        Rules.require(userId > 0, "شناسه مالک نامعتبر است");
        this.userId = userId;
    }

    public int userId() {
        return userId;
    }

    public List<CartItem> items() {
        return List.copyOf(items.values());
    }

    public int quantityOf(int productId) {
        CartItem item = items.get(productId);
        return item == null ? 0 : item.quantity().value();
    }

    public void put(int productId, Quantity quantity) {
        items.put(productId, new CartItem(productId, quantity));
    }

    public void remove(int productId) {
        Rules.require(items.containsKey(productId), "محصول در سبد نیست");
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }
}
