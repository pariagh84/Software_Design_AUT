package ir.ac.store.model;

/** Shared domain validation; never depends on presentation or services. */
public final class Rules {
    private Rules() {}

    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new DomainException(message);
        }
    }

    public static String text(String value, String label, int maximum) {
        require(value != null, label + " الزامی است");

        String result = value.trim();

        require(!result.isBlank(), label + " الزامی است");
        require(result.length() <= maximum, label + " بیش از حد طولانی است");

        return result;
    }

    public static String phone(String value) {
        String result = text(value, "تلفن", 16);
        require(result.matches("\\+?[0-9]{10,15}"), "شماره تلفن نامعتبر است");
        return result;
    }
}
