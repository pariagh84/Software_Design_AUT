package ir.ac.store.cli;

import ir.ac.store.service.CartService;

public final class CartMenu {
    private final CartService carts;
    private final ConsoleIo io;

    public CartMenu(CartService carts, ConsoleIo io) {
        this.carts = carts;
        this.io = io;
    }

    public void open() {
        io.show(
                "1 افزودن محصول | 2 نمایش سبد | 3 تغییر تعداد | 4 حذف محصول | 5 خالی کردن | 6 شروع"
                        + " خرید و محاسبه مبلغ");
        switch (io.number("انتخاب")) {
            case 1 -> {
                carts.addProduct(io.number("شناسه محصول"), io.number("تعداد"));
                io.show(carts.view());
            }
            case 2 -> io.show(carts.view());
            case 3 -> {
                carts.changeQuantity(io.number("شناسه محصول"), io.number("تعداد جدید"));
                io.show(carts.view());
            }
            case 4 -> {
                carts.removeProduct(io.number("شناسه محصول"));
                io.show(carts.view());
            }
            case 5 -> {
                carts.clear();
                io.show(carts.view());
            }
            case 6 -> io.show(carts.startCheckout());
            default -> io.show("گزینه نامعتبر است.");
        }
    }
}
