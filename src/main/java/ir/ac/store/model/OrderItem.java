package ir.ac.store.model;

/** Historical product name and price; never aliases the live catalog. */
public record OrderItem(int productId, String productName, Money unitPrice, Quantity quantity) {
    public OrderItem {
        Rules.require(
                productId > 0 && unitPrice != null && quantity != null, "ردیف سفارش نامعتبر است");
        productName = Rules.text(productName, "نام محصول", 120);
    }

    public Money lineTotal() {
        return unitPrice.multiply(quantity.value());
    }
}
