package ir.ac.store.cli;

import ir.ac.store.model.OrderStatus;
import ir.ac.store.model.Role;
import ir.ac.store.model.Rules;
import ir.ac.store.service.OrderService;
import ir.ac.store.service.ProductService;
import ir.ac.store.service.UserService;

import java.util.Arrays;
import java.util.List;

public final class AdminMenu {
    private final ProductService products;
    private final OrderService orders;
    private final UserService users;
    private final ConsoleIo io;

    public AdminMenu(
            ProductService products, OrderService orders, UserService users, ConsoleIo io) {
        this.products = products;
        this.orders = orders;
        this.users = users;
        this.io = io;
    }

    public void open() {
        Rules.require(users.profile().role() == Role.ADMIN, "این بخش فقط برای مدیر است");
        io.show(
                "1 موجودی | 2 تغییر موجودی | 3 تاریخچه موجودی | 4 ایجاد محصول | 5 ویرایش محصول | 6"
                        + " غیرفعال کردن");
        io.show("7 همه سفارش‌ها | 8 فیلتر وضعیت | 9 جزئیات سفارش | 10 ثبت ارسال یا تحویل");
        switch (io.number("انتخاب")) {
            case 1 -> io.list(products.inventory());
            case 2 -> {
                products.changeStock(
                        io.number("شناسه محصول"),
                        io.number("موجودی قابل فروش جدید"),
                        io.read("دلیل"));
                io.show("موجودی ثبت شد.");
            }
            case 3 -> io.list(products.inventoryHistory());
            case 4 -> createProduct();
            case 5 -> editProduct();
            case 6 -> {
                products.deactivateProduct(io.number("شناسه محصول"));
                io.show("محصول غیرفعال شد.");
            }
            case 7 -> io.list(orders.allOrders(null));
            case 8 -> io.list(orders.allOrders(io.option("وضعیت", OrderStatus.class)));
            case 9 -> io.order(orders.adminDetails(io.number("شناسه سفارش")));
            case 10 -> {
                orders.advanceOrder(
                        io.number("شناسه سفارش"), io.option("وضعیت بعدی", OrderStatus.class));
                io.show("وضعیت ثبت شد.");
            }
            default -> io.show("گزینه نامعتبر است.");
        }
    }

    private List<String> images() {
        String value = io.read("مسیر یا نشانی تصاویر با جداکننده کاما؛ اختیاری");
        return value.isBlank()
                ? List.of()
                : Arrays.stream(value.split(",")).map(String::trim).toList();
    }

    private void createProduct() {
        io.list(products.categories());
        io.show(
                products.createProduct(
                        io.read("نام"),
                        io.read("توضیح"),
                        io.money("قیمت"),
                        io.number("موجودی"),
                        io.number("شناسه دسته"),
                        io.read("برند"),
                        images()));
    }

    private void editProduct() {
        io.show(
                products.editProduct(
                        io.number("شناسه محصول"),
                        io.read("نام جدید"),
                        io.read("توضیح جدید"),
                        io.money("قیمت جدید"),
                        io.number("شناسه دسته"),
                        io.read("برند"),
                        images()));
        io.show("برای تغییر موجودی از گزینه 2 استفاده کنید تا سابقه آن ثبت شود.");
    }
}
