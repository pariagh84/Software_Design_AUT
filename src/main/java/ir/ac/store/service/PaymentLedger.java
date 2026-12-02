package ir.ac.store.service;

import ir.ac.store.model.Order;
import ir.ac.store.model.Payment;
import ir.ac.store.model.PaymentStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class PaymentLedger {
    private final List<Payment> attempts = new ArrayList<>();
    private final Set<String> verifiedReferences = new HashSet<>();

    
Payment record(Order order, GatewayReceipt receipt, Instant at) {
    int id = attempts.size() + 1;

    String reference = receipt.reference() == null
            ? null
            : receipt.reference().trim();

    boolean verified = matchesOrder(receipt, order)
            && !verifiedReferences.contains(reference);

    Payment payment = new Payment(id, order.id(), order.total(),
            verified ? PaymentStatus.VERIFIED : PaymentStatus.FAILED,
            verified ? reference : "FAILED-" + id, at);

    attempts.add(payment);

    if (verified) {
        verifiedReferences.add(reference);
    }

    return payment;
}

    List<Payment> history(int orderId) {
        return attempts.stream().filter(payment -> payment.orderId() == orderId).toList();
    }

    private boolean matchesOrder(GatewayReceipt receipt, Order order) {
        return receipt != null && receipt.verified() && receipt.orderId() == order.id()
                && order.total().equals(receipt.amount()) && receipt.reference() != null
                && !receipt.reference().isBlank() && receipt.reference().length() <= 120;
    }
}
