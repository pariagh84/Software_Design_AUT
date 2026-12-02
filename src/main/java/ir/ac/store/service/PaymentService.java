package ir.ac.store.service;

import ir.ac.store.model.Order;
import ir.ac.store.model.OrderStatus;
import ir.ac.store.model.Payment;
import ir.ac.store.model.PaymentStatus;
import ir.ac.store.model.Rules;

import java.time.Clock;
import java.util.List;

/** The only service allowed to mark an order PAID. */
public final class PaymentService {
    private final StoreState state;
    private final OrderService orders;
    private final PaymentGateway gateway;
    private final Clock clock;

    PaymentService(StoreState state, OrderService orders, PaymentGateway gateway, Clock clock) {
        this.state = state;
        this.orders = orders;
        this.gateway = gateway;
        this.clock = clock;
    }

    /**
     * REQUIRES: logged-in owner and PENDING_PAYMENT order. MODIFIES: attempts; on verified
     * exact-amount receipt, order status and used references. EFFECTS: repeated success is rejected
     * before gateway invocation; failure leaves order pending.
     */
    public Payment pay(int orderId) {
        Order order = orders.details(orderId);
        Rules.require(order.status() == OrderStatus.PENDING_PAYMENT, "سفارش قابل پرداخت نیست");
        GatewayReceipt receipt = gateway.charge(order.id(), order.total());
        boolean isReceiptValid = isValidReceipt(receipt, order);
        String reference = isReceiptValid ? receipt.reference() : "FAILED-" + state.nextPaymentId;
        Payment payment =
                new Payment(
                        state.nextPaymentId,
                        order.id(),
                        order.total(),
                        isReceiptValid ? PaymentStatus.VERIFIED : PaymentStatus.FAILED,
                        reference,
                        clock.instant());
        state.payments.put(payment.id(), payment);
        state.nextPaymentId++;
        if (isReceiptValid) {
            state.orders.put(order.id(), order.transitionTo(OrderStatus.PAID));
            state.successfulReferences.add(reference);
        }
        return payment;
    }

    private boolean isValidReceipt(GatewayReceipt receipt, Order order) {
        return receipt != null
                && receipt.verified()
                && receipt.orderId() == order.id()
                && order.total().equals(receipt.amount())
                && receipt.reference() != null
                && !receipt.reference().isBlank()
                && receipt.reference().length() <= 120
                && !state.successfulReferences.contains(receipt.reference());
    }

    public List<Payment> history(int orderId) {
        orders.details(orderId);
        return state.payments.values().stream()
                .filter(payment -> payment.orderId() == orderId)
                .toList();
    }
}
