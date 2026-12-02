package ir.ac.store.model;

/** Immutable delivery value; identity of a saved address is its key in User.addresses. */
public record Address(
        String recipient,
        String phone,
        String country,
        String city,
        String street,
        String postalCode,
        String title) {
    public Address {
        recipient = Rules.text(recipient, "گیرنده", 100);
        phone = Rules.phone(phone);
        country = Rules.text(country, "کشور", 80);
        city = Rules.text(city, "شهر", 80);
        street = Rules.text(street, "نشانی", 500);
        postalCode = Rules.text(postalCode, "کد پستی", 20);
        Rules.require(postalCode.matches("[A-Za-z0-9 -]{3,20}"), "کد پستی نامعتبر است");
        title = Rules.text(title, "عنوان نشانی", 80);
    }
}
