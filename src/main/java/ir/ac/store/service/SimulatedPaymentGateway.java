package ir.ac.store.service;

import ir.ac.store.model.Money;

import java.util.UUID;

/** Educational local adapter. First attempt fails and the next succeeds, per order. */
public final class SimulatedPaymentGateway implements PaymentGateway {
    private final java.util.Set<Integer> attemptedOrders = new java.util.HashSet<>();

    @Override
    public GatewayReceipt charge(int orderId, Money amount) {
        boolean verified = !attemptedOrders.add(orderId);
        return new GatewayReceipt(orderId, amount, "SIM-" + UUID.randomUUID(), verified);
    }
}
