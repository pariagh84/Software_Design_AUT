package ir.ac.store.cli;

import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.store.service.Pbkdf2PasswordHasher;
import ir.ac.store.service.SimulatedPaymentGateway;
import ir.ac.store.service.StoreApplication;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Scanner;

class StoreCliTest {
    @Test
    void malformedMenuInputDoesNotTerminateSession() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ConsoleIo io =
                new ConsoleIo(
                        new Scanner("bad\n99\n0\n"),
                        new PrintStream(bytes, true, StandardCharsets.UTF_8));
        StoreApplication app =
                new StoreApplication(
                        new Pbkdf2PasswordHasher(),
                        (contact, token) -> {},
                        new SimulatedPaymentGateway(),
                        Clock.systemUTC());
        new StoreCli(app, io).run();
        String result = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(result.contains("عدد معتبر وارد کنید"));
        assertTrue(result.contains("گزینه نامعتبر"));
        assertTrue(result.contains("پایان برنامه"));
    }

    @Test
    void endOfInputExitsCleanly() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ConsoleIo io =
                new ConsoleIo(
                        new Scanner(""), new PrintStream(bytes, true, StandardCharsets.UTF_8));
        StoreApplication app =
                new StoreApplication(
                        new Pbkdf2PasswordHasher(),
                        (contact, token) -> {},
                        new SimulatedPaymentGateway(),
                        Clock.systemUTC());
        new StoreCli(app, io).run();
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("پایان ورودی"));
    }

    @Test
    void customerSeesTheOriginalAdminMenuDenialAndCanExit() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ConsoleIo io = new ConsoleIo(new Scanner("6\n0\n"),
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        StoreApplication app = new StoreApplication(new Pbkdf2PasswordHasher(),
                (contact, token) -> {}, new SimulatedPaymentGateway(), Clock.systemUTC());
        app.users().register("Buyer", "buyer@example.test", "Password1!");
        app.users().login("buyer@example.test", "Password1!");
        new StoreCli(app, io).run();
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("این بخش فقط برای مدیر است"));
        assertTrue(output.contains("پایان برنامه"));
    }
}
