package ir.ac.store.service;

import ir.ac.store.model.Category;
import ir.ac.store.model.InventoryChange;
import ir.ac.store.model.Order;
import ir.ac.store.model.Payment;
import ir.ac.store.model.Product;
import ir.ac.store.model.Review;
import ir.ac.store.model.ShoppingCart;
import ir.ac.store.model.User;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Service-internal in-memory data, not a persistence layer. Single-threaded CLI only. */
final class StoreState {
    final Map<Integer, User> users = new LinkedHashMap<>();
    final Map<Integer, Category> categories = new LinkedHashMap<>();
    final Map<Integer, Product> products = new LinkedHashMap<>();
    final Map<Integer, ShoppingCart> carts = new LinkedHashMap<>();
    final Map<Integer, Order> orders = new LinkedHashMap<>();
    final Map<Integer, Payment> payments = new LinkedHashMap<>();
    final Map<Integer, Review> reviews = new LinkedHashMap<>();
    final List<InventoryChange> inventoryChanges = new ArrayList<>();
    final Set<String> successfulReferences = new HashSet<>();
    int nextUserId = 1;
    int nextProductId = 1;
    int nextOrderId = 1;
    int nextPaymentId = 1;
    int nextReviewId = 1;
}
