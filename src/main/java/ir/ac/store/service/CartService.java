package ir.ac.store.service;

import ir.ac.store.repository.*;

import ir.ac.store.model.Money;
import ir.ac.store.model.OrderItem;
import ir.ac.store.model.Product;
import ir.ac.store.model.Quantity;
import ir.ac.store.model.Rules;
import ir.ac.store.model.ShoppingCart;

import java.util.List;

/** No owner ID or price is accepted from the caller: identity comes from the session. */
public final class CartService {
    private final CartRepository cartRepo;
    private final UserService users;
    private final ProductService products;

    CartService(CartRepository cartRepo, UserService users, ProductService products) {
        this.cartRepo = cartRepo;
        this.users = users;
        this.products = products;
    }

    ShoppingCart currentCart() {
        return cartRepo.findByOwner(users.requireUser().id())
                .orElseThrow(() -> new DataAccessException("دسترسی به سبد ممکن نیست"));
    }

    public void addProduct(int productId, int quantity) {
        ShoppingCart cart = currentCart();
        Quantity additional = new Quantity(quantity);
        long total = (long) cart.quantityOf(productId) + additional.value();
        Rules.require(total <= Integer.MAX_VALUE, "تعداد بیش از حد مجاز است");
        products.requireAvailable(productId, (int) total);
        cart.put(productId, new Quantity((int) total));
        cartRepo.save(cart);
    }

    public void changeQuantity(int productId, int quantity) {
        ShoppingCart cart = currentCart();
        Rules.require(cart.quantityOf(productId) > 0, "محصول در سبد نیست");
        Quantity checked = new Quantity(quantity);
        products.requireAvailable(productId, checked.value());
        cart.put(productId, checked);
        cartRepo.save(cart);
    }

    public void removeProduct(int productId) {
        ShoppingCart cart = currentCart();
        cart.remove(productId);
        cartRepo.save(cart);
    }

    public void clear() {
        ShoppingCart cart = currentCart();
        cart.clear();
        cartRepo.save(cart);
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
