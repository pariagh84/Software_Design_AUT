package ir.ac.store.service;

@FunctionalInterface
interface PurchaseHistory {
    boolean hasPurchased(int userId, int productId);
}
