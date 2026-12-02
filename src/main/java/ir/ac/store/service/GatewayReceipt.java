package ir.ac.store.service;

import ir.ac.store.model.Money;

/** Result returned by the trusted gateway adapter, never entered as a customer amount. */
public record GatewayReceipt(int orderId, Money amount, String reference, boolean verified) {}
