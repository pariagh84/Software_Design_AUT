package ir.ac.store.cli;

import ir.ac.store.model.DomainException;
import ir.ac.store.service.StoreApplication;

import java.util.NoSuchElementException;

public final class StoreCli {
    private final ConsoleIo io;
    private final AccountMenu accounts;
    private final CatalogMenu catalog;
    private final CartMenu cart;
    private final OrderMenu orders;
    private final ReviewMenu reviews;
    private final AdminMenu admin;

    public StoreCli(StoreApplication app, ConsoleIo io) {
        this.io = io;
        accounts = new AccountMenu(app.users(), io);
        catalog = new CatalogMenu(app.products(), app.reviews(), io);
        cart = new CartMenu(app.carts(), io);
        orders = new OrderMenu(app.orders(), app.payments(), app.users(), io);
        reviews = new ReviewMenu(app.reviews(), io);
        admin = new AdminMenu(app.products(), app.orders(), app.users(), io);
    }

    public void run() {
        io.show("فروشگاه آموزشی | همه مبلغ‌ها ریال | داده‌ها فقط در حافظه");
        while (true) {
            try {
                io.show(
                        "\n"
                            + "1 حساب | 2 محصولات | 3 سبد | 4 سفارش و پرداخت | 5 نظرات | 6 مدیریت |"
                            + " 0 خروج از برنامه");
                switch (io.number("انتخاب")) {
                    case 0 -> {
                        io.show("پایان برنامه؛ داده‌های موقت حذف می‌شوند.");
                        return;
                    }
                    case 1 -> accounts.open();
                    case 2 -> catalog.open();
                    case 3 -> cart.open();
                    case 4 -> orders.open();
                    case 5 -> reviews.open();
                    case 6 -> admin.open();
                    default -> io.show("گزینه نامعتبر است.");
                }
            } catch (DomainException exception) {
                io.show("خطا: " + exception.getMessage());
            } catch (NumberFormatException exception) {
                io.show("خطا: عدد معتبر وارد کنید.");
            } catch (NoSuchElementException exception) {
                io.show("پایان ورودی.");
                return;
            }
        }
    }
}
