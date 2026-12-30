package ir.ac.store.service;

import ir.ac.store.repository.PaymentRepository;
import ir.ac.store.model.Order;
import ir.ac.store.model.OrderStatus;
import ir.ac.store.model.Payment;
import ir.ac.store.model.PaymentStatus;
import ir.ac.store.model.Rules;

import java.time.Clock;
import java.util.List;

/** The only service allowed to mark an order PAID. */
public final class PaymentService {
    private final PaymentRepository ledger;
    private final OrderService orders;
    private final PaymentGateway gateway;
    private final Clock clock;

    PaymentService(PaymentRepository ledger, OrderService orders, PaymentGateway gateway, Clock clock) {
        this.ledger = ledger;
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
        int id = ledger.nextId();
        boolean verified = matchesOrder(receipt, order)
                && !ledger.hasVerified(receipt.reference().trim());
        Payment payment = new Payment(id, order.id(), order.total(),
                verified ? PaymentStatus.VERIFIED : PaymentStatus.FAILED,
                verified ? receipt.reference() : "FAILED-" + id, clock.instant());
        ledger.append(payment);
        if (payment.status() == PaymentStatus.VERIFIED) {
            orders.markPaid(order);
        }
        return payment;
    }

    public List<Payment> history(int orderId) {
        orders.details(orderId);
        return ledger.history(orderId);
    }

    private boolean matchesOrder(GatewayReceipt receipt, Order order) {
        return receipt != null && receipt.verified() && receipt.orderId() == order.id()
                && order.total().equals(receipt.amount()) && receipt.reference() != null
                && !receipt.reference().isBlank() && receipt.reference().length() <= 120;
    }
}
