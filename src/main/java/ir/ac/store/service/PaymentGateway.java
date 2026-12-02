package ir.ac.store.service;

import ir.ac.store.model.Money;

/**
 * Small adapter contract. Returns a verified receipt only after provider verification. Does not
 * mutate local orders or inventory. A failed attempt may be retried.
 */
public interface PaymentGateway {
    GatewayReceipt charge(int orderId, Money amount);
}
