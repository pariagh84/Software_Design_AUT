package ir.ac.store.cli;

import ir.ac.store.model.Address;
import ir.ac.store.model.Category;
import ir.ac.store.model.InventoryChange;
import ir.ac.store.model.Money;
import ir.ac.store.model.Order;
import ir.ac.store.model.OrderItem;
import ir.ac.store.model.Payment;
import ir.ac.store.model.Product;
import ir.ac.store.model.Rules;
import ir.ac.store.service.CartView;
import ir.ac.store.service.ReviewView;
import ir.ac.store.service.UserProfile;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/** All terminal reading and writing is confined to the CLI package. */
public final class ConsoleIo {
    private final Scanner input;
    private final PrintStream output;

    public ConsoleIo(Scanner input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    public String read(String prompt) {
        output.print(prompt + ": ");
        return input.nextLine().trim();
    }

    public String password(String prompt) {
        if (System.console() != null) {
            char[] value = System.console().readPassword("%s: ", prompt);
            if (value == null) {
                throw new java.util.NoSuchElementException();
            }
            String password = new String(value);
            java.util.Arrays.fill(value, '\0');
            return password;
        }
        output.print(prompt + " (در کنسول IDE ورودی قابل مشاهده است): ");
        return input.nextLine();
    }

    public int number(String prompt) {
        return Integer.parseInt(read(prompt));
    }

    public Integer optionalNumber(String prompt) {
        String value = read(prompt + "؛ خالی یعنی همه");
        return value.isEmpty() ? null : Integer.valueOf(value);
    }

    public boolean yes(String prompt) {
        String value = read(prompt + " [1=بله / 0=خیر]");
        Rules.require(value.equals("0") || value.equals("1"), "فقط صفر یا یک وارد کنید");
        return value.equals("1");
    }

    public Money money(String prompt) {
        return Money.of(read(prompt + " (ریال)"));
    }

    public Money optionalMoney(String prompt) {
        String value = read(prompt + "؛ خالی یعنی بدون محدودیت");
        return value.isEmpty() ? null : Money.of(value);
    }

    public void show(Object value) {
        if (value instanceof Product product) {
            product(product);
        } else if (value instanceof UserProfile profile) {
            showUserProfile(profile);
        } else if (value instanceof CartView cart) {
            showCart(cart);
        } else if (value instanceof Order order) {
            order(order);
        } else if (value instanceof Payment payment) {
            showPayment(payment);
        } else if (value instanceof ReviewView review) {
            showReview(review);
        } else if (value instanceof Category category) {
            output.println(category.id() + " - " + category.name());
        } else if (value instanceof InventoryChange change) {
            showInventoryChange(change);
        } else {
            output.println(value);
        }
    }

    private void showUserProfile(UserProfile profile) {
        output.println(
                "کاربر: "
                        + profile.name()
                        + " | "
                        + profile.contact().value()
                        + " | "
                        + profile.role());
        output.println("نشانی پیش‌فرض: " + profile.defaultAddressId());
    }

    private void showCart(CartView cart) {
        if (cart.items().isEmpty()) {
            output.println("سبد خرید خالی است.");
        }
        cart.items().forEach(this::item);
        output.println("مبلغ کل: " + cart.total());
    }

    private void showPayment(Payment payment) {
        output.println(
                "Payment #"
                        + payment.id()
                        + " | Order #"
                        + payment.orderId()
                        + " | "
                        + payment.status()
                        + " | "
                        + payment.amount());
    }

    private void showReview(ReviewView review) {
        output.println(
                "نظر خریدار: "
                        + (review.text() == null ? "متن ثبت نشده" : review.text())
                        + " | امتیاز: "
                        + (review.rating() == null ? "ثبت نشده" : review.rating()));
    }

    private void showInventoryChange(InventoryChange change) {
        output.println(
                "Product #"
                        + change.productId()
                        + " | "
                        + change.before()
                        + " -> "
                        + change.after()
                        + " | "
                        + change.reason()
                        + " | "
                        + change.createdAt());
    }

    private void product(Product product) {
        output.println("Product #" + product.id() + " | " + product.name());
        output.println(
                "قیمت: "
                        + product.price()
                        + " | موجودی: "
                        + product.stock()
                        + " | دسته: "
                        + product.categoryId()
                        + " | برند: "
                        + product.brand()
                        + " | فعال: "
                        + product.active());
        output.println("توضیحات: " + product.description());
        output.println("تصاویر: " + String.join(", ", product.images()));
    }

    private void item(OrderItem item) {
        output.println("Product #" + item.productId() + " | " + item.productName());
        output.println(
                "تعداد: "
                        + item.quantity().value()
                        + " | قیمت واحد: "
                        + item.unitPrice()
                        + " | مبلغ ردیف: "
                        + item.lineTotal());
    }

    public void list(List<?> values) {
        if (values.isEmpty()) {
            show("موردی یافت نشد.");
        } else {
            values.forEach(this::show);
        }
    }

    public Address address() {
        return new Address(
                read("نام گیرنده"),
                read("تلفن"),
                read("کشور"),
                read("شهر"),
                read("خیابان و پلاک"),
                read("کد پستی"),
                read("عنوان نشانی"));
    }

    public <E extends Enum<E>> E option(String prompt, Class<E> type) {
        E[] values = type.getEnumConstants();
        for (int index = 0; index < values.length; index++) {
            show((index + 1) + " - " + values[index]);
        }
        int choice = number(prompt);
        Rules.require(choice >= 1 && choice <= values.length, "گزینه نامعتبر است");
        return values[choice - 1];
    }

    public void order(Order order) {
        show("Order #" + order.id() + " | " + order.status() + " | total=" + order.total());
        order.items().forEach(this::item);
        Address address = order.shippingAddress();
        show("گیرنده: " + address.recipient() + " | تلفن: " + address.phone());
        show("نشانی: " + address.country() + "، " + address.city() + "، " + address.street());
        show("کد پستی: " + address.postalCode());
    }
}
