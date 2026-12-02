package ir.ac.store.service;

import ir.ac.store.model.Money;
import ir.ac.store.model.OrderItem;
import ir.ac.store.model.Product;
import ir.ac.store.model.Quantity;
import ir.ac.store.model.Rules;
import ir.ac.store.model.ShoppingCart;

import java.util.List;

/** No owner ID or price is accepted from the caller: identity comes from the session. */
public final class CartService {
    private final StoreState state;
    private final UserService users;
    private final ProductService products;

    CartService(StoreState state, UserService users, ProductService products) {
        this.state = state;
        this.users = users;
        this.products = products;
    }

    ShoppingCart currentCart() {
        return state.carts.get(users.requireUser().id());
    }

    public void addProduct(int productId, int quantity) {
        ShoppingCart cart = currentCart();
        Quantity additional = new Quantity(quantity);
        long total = (long) cart.quantityOf(productId) + additional.value();
        Rules.require(total <= Integer.MAX_VALUE, "تعداد بیش از حد مجاز است");
        products.requireAvailable(productId, (int) total);
        cart.put(productId, new Quantity((int) total));
    }

    public void changeQuantity(int productId, int quantity) {
        ShoppingCart cart = currentCart();
        Rules.require(cart.quantityOf(productId) > 0, "محصول در سبد نیست");
        Quantity checked = new Quantity(quantity);
        products.requireAvailable(productId, checked.value());
        cart.put(productId, checked);
    }

    public void removeProduct(int productId) {
        currentCart().remove(productId);
    }

    public void clear() {
        currentCart().clear();
    }

    public CartView view() {
        List<OrderItem> items =
                currentCart().items().stream()
                        .map(
                                item -> {
                                    Product product = products.requireProduct(item.productId());
                                    return new OrderItem(
                                            product.id(),
                                            product.name(),
                                            product.price(),
                                            item.quantity());
                                })
                        .toList();
        Money total = items.stream().map(OrderItem::lineTotal).reduce(Money.zero(), Money::add);
        return new CartView(items, total);
    }

    public CartView startCheckout() {
        CartView view = view();
        Rules.require(!view.items().isEmpty(), "سبد خالی است");
        for (OrderItem item : view.items()) {
            products.requireAvailable(item.productId(), item.quantity().value());
        }
        return view;
    }
}
