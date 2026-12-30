package ir.ac.store.service;

import ir.ac.store.repository.*;

import ir.ac.store.model.Address;
import ir.ac.store.model.Order;
import ir.ac.store.model.OrderStatus;
import ir.ac.store.model.Rules;
import ir.ac.store.model.User;

import java.time.Clock;
import java.util.List;

/** Order orchestration in a single-threaded process. */
public final class OrderService {
    private final OrderRepository orderRepo;
    private final UserService users;
    private final ProductService products;
    private final CartService carts;
    private final Clock clock;

    OrderService(
            OrderRepository orderRepo,
            UserService users,
            ProductService products,
            CartService carts,
            Clock clock) {
        this.orderRepo = orderRepo;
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
                        orderRepo.nextId(),
                        user.id(),
                        view.items(),
                        address,
                        OrderStatus.PENDING_PAYMENT,
                        clock.instant());
        products.reserve(order.items(), user.id());
        orderRepo.save(order);
        carts.clear();
        return order;
    }

    public List<Order> myOrders() {
        int owner = users.requireUser().id();
        return orderRepo.forOwner(owner);
    }

    public Order details(int id) {
        int owner = users.requireUser().id();
        Order order = requireOrder(id);
        Rules.require(order.userId() == owner, "سفارش متعلق به شما نیست");
        return order;
    }

    Order requireOrder(int id) {
        Order order = orderRepo.findById(id).orElse(null);
        Rules.require(order != null, "سفارش وجود ندارد");
        return order;
    }

    public List<Order> allOrders(OrderStatus status) {
        users.requireAdmin();
        return orderRepo.byStatus(status);
    }

    public Order adminDetails(int id) {
        users.requireAdmin();
        return requireOrder(id);
    }

    void markPaid(Order order) {
        orderRepo.save(order.transitionTo(OrderStatus.PAID));
    }

    public void advanceOrder(int id, OrderStatus status) {
        users.requireAdmin();
        Rules.require(
                status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED,
                "مدیر فقط ارسال و تحویل را ثبت می‌کند");
        orderRepo.save(requireOrder(id).transitionTo(status));
    }

    public void cancel(int id) {
        Order order = details(id);
        Order cancelled = order.transitionTo(OrderStatus.CANCELLED);
        products.release(order.items(), order.userId());
        orderRepo.save(cancelled);
    }

    boolean hasPurchased(int userId, int productId) {
        return orderRepo.hasPurchased(userId, productId);
    }
}
