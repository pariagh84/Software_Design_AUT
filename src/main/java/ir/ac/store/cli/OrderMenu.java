package ir.ac.store.cli;

import ir.ac.store.service.OrderService;
import ir.ac.store.service.PaymentService;
import ir.ac.store.service.UserService;

public final class OrderMenu {
    private final OrderService orders;
    private final PaymentService payments;
    private final UserService users;
    private final ConsoleIo io;

    public OrderMenu(
            OrderService orders, PaymentService payments, UserService users, ConsoleIo io) {
        this.orders = orders;
        this.payments = payments;
        this.users = users;
        this.io = io;
    }

    public void open() {
        io.show(
                "1 انتخاب نشانی و ثبت سفارش | 2 پرداخت | 3 سفارش‌های من | 4 جزئیات و مبلغ | 5 سابقه"
                        + " پرداخت | 6 لغو سفارش پرداخت‌نشده");
        switch (io.number("انتخاب")) {
            case 1 -> {
                io.show(users.addresses());
                io.order(orders.checkout(io.number("شناسه نشانی ارسال")));
            }
            case 2 -> {
                io.show("درگاه آزمایشی: تلاش اول هر سفارش ناموفق و تلاش دوم موفق است.");
                io.show(payments.pay(io.number("شناسه سفارش")));
            }
            case 3 -> {
                var mine = orders.myOrders();
                if (mine.isEmpty()) {
                    io.show("سفارشی یافت نشد.");
                } else {
                    mine.forEach(io::order);
                }
            }
            case 4 -> io.order(orders.details(io.number("شناسه سفارش")));
            case 5 -> io.list(payments.history(io.number("شناسه سفارش")));
            case 6 -> {
                orders.cancel(io.number("شناسه سفارش"));
                io.show("سفارش لغو و موجودی آزاد شد.");
            }
            default -> io.show("گزینه نامعتبر است.");
        }
    }
}
