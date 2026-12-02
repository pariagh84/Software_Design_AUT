package ir.ac.store.service;

import ir.ac.store.model.Money;
import ir.ac.store.model.OrderItem;

import java.util.List;

/** Priced immutable snapshot; the amount is calculated from current catalog prices. */
public record CartView(List<OrderItem> items, Money total) {
    public CartView {
        items = List.copyOf(items);
    }
}
