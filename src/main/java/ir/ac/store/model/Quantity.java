package ir.ac.store.model;

/** Positive cart/order quantity; warehouse stock may separately be zero. */
public record Quantity(int value) {
    public Quantity {
        Rules.require(value > 0, "تعداد باید حداقل یک باشد");
    }

    public Quantity add(Quantity other) {
        try {
            return new Quantity(Math.addExact(value, other.value));
        } catch (ArithmeticException exception) {
            throw new DomainException("تعداد بیش از حد مجاز است");
        }
    }
}
