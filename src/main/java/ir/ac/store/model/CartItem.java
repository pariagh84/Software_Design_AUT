package ir.ac.store.model;

public record CartItem(int productId, Quantity quantity) {
    public CartItem {
        Rules.require(productId > 0 && quantity != null, "ردیف سبد نامعتبر است");
    }
}
