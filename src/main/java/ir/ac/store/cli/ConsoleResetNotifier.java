package ir.ac.store.cli;

import ir.ac.store.model.Contact;
import ir.ac.store.service.ResetNotifier;

/** DEMO ONLY: console delivery replaces real email/SMS. Not for a deployed store. */
public final class ConsoleResetNotifier implements ResetNotifier {
    private final ConsoleIo io;

    public ConsoleResetNotifier(ConsoleIo io) {
        this.io = io;
    }

    @Override
    public void send(Contact contact, String token) {
        io.show("ارسال شبیه‌سازی‌شده کد بازیابی به " + contact.value() + ": " + token);
    }
}
