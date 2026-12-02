package ir.ac.store;

import ir.ac.store.cli.ConsoleIo;
import ir.ac.store.cli.ConsoleResetNotifier;
import ir.ac.store.cli.StoreCli;
import ir.ac.store.service.Pbkdf2PasswordHasher;
import ir.ac.store.service.SimulatedPaymentGateway;
import ir.ac.store.service.StoreApplication;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Scanner;

/** Application entry point and concrete-adapter wiring. */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        ConsoleIo io = new ConsoleIo(new Scanner(System.in, StandardCharsets.UTF_8), System.out);
        StoreApplication app =
                new StoreApplication(
                        new Pbkdf2PasswordHasher(),
                        new ConsoleResetNotifier(io),
                        new SimulatedPaymentGateway(),
                        Clock.systemUTC());
        app.seedDemoData("Admin123!");
        io.show("حساب مدیر آزمایشی: admin@store.test / Admin123!");
        new StoreCli(app, io).run();
    }
}
