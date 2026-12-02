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
    private final PaymentLedger ledger = new PaymentLedger();
    private final OrderService orders;
    private final PaymentGateway gateway;
    private final Clock clock;

    PaymentService(OrderService orders, PaymentGateway gateway, Clock clock) {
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
        Payment payment = ledger.record(order, receipt, clock.instant());
        if (payment.status() == PaymentStatus.VERIFIED) {
            orders.markPaid(order);
        }
        return payment;
    }

    public List<Payment> history(int orderId) {
        orders.details(orderId);
        return ledger.history(orderId);
    }
}
