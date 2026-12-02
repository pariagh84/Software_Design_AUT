package ir.ac.store.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Value object: a nonnegative amount in IRR, with no fractional rial. */
public record Money(BigDecimal amount) implements Comparable<Money> {
    public Money {
        Rules.require(amount != null && amount.signum() >= 0, "مبلغ منفی یا نامعتبر است");
        try {
            amount = amount.setScale(0, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new DomainException("مبلغ باید ریال صحیح باشد");
        }
    }

    public static Money of(String amount) {
        return new Money(new BigDecimal(amount));
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO);
    }

    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money multiply(int quantity) {
        Rules.require(quantity >= 0, "تعداد منفی است");
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)));
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " IRR";
    }
}
