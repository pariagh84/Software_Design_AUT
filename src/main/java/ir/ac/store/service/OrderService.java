package ir.ac.store.service;

import ir.ac.store.model.Address;
import ir.ac.store.model.Order;
import ir.ac.store.model.OrderStatus;
import ir.ac.store.model.Rules;
import ir.ac.store.model.User;

import java.time.Clock;
import java.util.List;

/** Order orchestration in a single-threaded process. */
public final class OrderService {
    private final StoreState state;
    private final UserService users;
    private final ProductService products;
    private final CartService carts;
    private final Clock clock;

    OrderService(
            StoreState state,
            UserService users,
            ProductService products,
            CartService carts,
            Clock clock) {
        this.state = state;
        this.users = users;
        this.products = products;
        this.carts = carts;
        this.clock = clock;
    }

    /**
     * REQUIRES: authenticated owner, owned address, nonempty purchasable cart. MODIFIES: orders,
     * available stock, inventory log, current cart. EFFECTS: freezes name/price/address, reserves
     * stock, empties cart. Validation failure changes none.
     */
    public Order checkout(int addressId) {
        User user = users.requireUser();
        Address address = user.address(addressId);
        CartView view = carts.startCheckout();
        Order order =
                new Order(
                        state.nextOrderId,
                        user.id(),
                        view.items(),
                        address,
                        OrderStatus.PENDING_PAYMENT,
                        clock.instant());
        products.reserve(order.items(), user.id());
        state.orders.put(order.id(), order);
        state.nextOrderId++;
        carts.clear();
        return order;
    }

    public List<Order> myOrders() {
        int owner = users.requireUser().id();
        return state.orders.values().stream().filter(order -> order.userId() == owner).toList();
    }

    public Order details(int id) {
        int owner = users.requireUser().id();
        Order order = requireOrder(id);
        Rules.require(order.userId() == owner, "سفارش متعلق به شما نیست");
        return order;
    }

    Order requireOrder(int id) {
        Order order = state.orders.get(id);
        Rules.require(order != null, "سفارش وجود ندارد");
        return order;
    }

    public List<Order> allOrders(OrderStatus status) {
        users.requireAdmin();
        return state.orders.values().stream()
                .filter(order -> status == null || order.status() == status)
                .toList();
    }

    public Order adminDetails(int id) {
        users.requireAdmin();
        return requireOrder(id);
    }

    void markPaid(Order order) {
        state.orders.put(order.id(), order.transitionTo(OrderStatus.PAID));
    }

    public void advanceOrder(int id, OrderStatus status) {
        users.requireAdmin();
        Rules.require(
                status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED,
                "مدیر فقط ارسال و تحویل را ثبت می‌کند");
        state.orders.put(id, requireOrder(id).transitionTo(status));
    }

    public void cancel(int id) {
        Order order = details(id);
        Order cancelled = order.transitionTo(OrderStatus.CANCELLED);
        products.release(order.items(), order.userId());
        state.orders.put(id, cancelled);
    }

    boolean hasPurchased(int userId, int productId) {
        return state.orders.values().stream()
                .anyMatch(
                        order ->
                                order.userId() == userId
                                        && order.isPurchased()
                                        && order.items().stream()
                                                .anyMatch(item -> item.productId() == productId));
    }
}
