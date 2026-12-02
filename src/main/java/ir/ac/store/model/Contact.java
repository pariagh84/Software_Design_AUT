package ir.ac.store.model;

import java.util.Locale;

/** Normalized identity: exactly one email address or telephone number. */
public record Contact(String value) {
    public Contact {
        value = Rules.text(value, "ایمیل یا تلفن", 254).toLowerCase(Locale.ROOT);
        if (value.contains("@")) {
            Rules.require(value.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), "ایمیل نامعتبر است");
        } else {
            value = Rules.phone(value);
        }
    }
}
