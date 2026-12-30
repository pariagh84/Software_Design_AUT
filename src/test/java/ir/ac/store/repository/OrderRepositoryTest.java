package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.List;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderRepositoryTest {
    private final OrderRepository orders = new InMemoryOrderRepository();

    private Order pending(int owner) {
        Address address = new Address("Buyer", "09123456789", "Iran", "Tehran", "Main", "12345", "Home");
        OrderItem item = new OrderItem(7, "Book", Money.of("80"), new Quantity(2));
        Order order = new Order(orders.nextId(), owner, List.of(item), address,
                OrderStatus.PENDING_PAYMENT, Instant.EPOCH);
        orders.save(order);
        return order;
    }

    @Test
    void payingReleasesReservationAndQualifiesOnlyTheBuyer() {
        Order order = pending(4);
        assertEquals(2, orders.reservedFor(7));
        assertFalse(orders.hasPurchased(4, 7));
        orders.save(order.transitionTo(OrderStatus.PAID));
        assertEquals(0, orders.reservedFor(7));
        assertTrue(orders.hasPurchased(4, 7));
        assertFalse(orders.hasPurchased(3, 7));
        assertFalse(orders.hasPurchased(4, 8));
    }

    @Test
    void cancellationDoesNotAffectAnotherOwnersReservation() {
        Order first = pending(1);
        Order second = pending(2);
        assertEquals(4, orders.reservedFor(7));
        orders.save(first.transitionTo(OrderStatus.CANCELLED));
        assertEquals(2, orders.reservedFor(7));
        assertEquals(List.of(second), orders.byStatus(OrderStatus.PENDING_PAYMENT));
        assertEquals(List.of(second), orders.forOwner(2));
        assertFalse(orders.hasPurchased(1, 7));
        assertTrue(orders.findById(99).isEmpty());
    }
}
