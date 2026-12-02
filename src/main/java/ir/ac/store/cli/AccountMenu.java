package ir.ac.store.cli;

import ir.ac.store.service.UserService;

public final class AccountMenu {
    private final UserService users;
    private final ConsoleIo io;

    public AccountMenu(UserService users, ConsoleIo io) {
        this.users = users;
        this.io = io;
    }

    public void open() {
        io.show("1 ثبت‌نام | 2 ورود | 3 خروج | 4 درخواست بازیابی | 5 تعیین رمز جدید");
        io.show(
                "6 پروفایل | 7 ویرایش پروفایل | 8 نشانی‌ها | 9 افزودن نشانی | 10 ویرایش نشانی | 11"
                        + " حذف نشانی");
        switch (io.number("انتخاب")) {
            case 1 ->
                    io.show(
                            users.register(
                                    io.read("نام"), io.read("ایمیل یا تلفن"), io.password("رمز")));
            case 2 -> io.show(users.login(io.read("ایمیل یا تلفن"), io.password("رمز")));
            case 3 -> {
                users.logout();
                io.show("از حساب خارج شدید.");
            }
            case 4 -> {
                users.requestPasswordReset(io.read("ایمیل یا تلفن ثبت‌شده"));
                io.show("درخواست بازیابی ثبت شد.");
            }
            case 5 -> {
                users.resetPassword(
                        io.read("ایمیل یا تلفن"), io.read("کد بازیابی"), io.password("رمز جدید"));
                io.show("رمز تغییر کرد.");
            }
            case 6 -> io.show(users.profile());
            case 7 ->
                    io.show(
                            users.updateProfile(
                                    io.read("نام جدید"), io.read("ایمیل یا تلفن جدید")));
            case 8 -> io.show(users.addresses());
            case 9 ->
                    io.show("Address #" + users.addAddress(io.address(), io.yes("پیش‌فرض باشد؟")));
            case 10 -> {
                users.editAddress(io.number("شناسه نشانی"), io.address(), io.yes("پیش‌فرض باشد؟"));
                io.show("نشانی ویرایش شد.");
            }
            case 11 -> {
                users.removeAddress(io.number("شناسه نشانی"));
                io.show("نشانی حذف شد.");
            }
            default -> io.show("گزینه نامعتبر است.");
        }
    }
}
