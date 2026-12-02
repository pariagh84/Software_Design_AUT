package ir.ac.store.service;

import ir.ac.store.model.Contact;

/** Delivery boundary. Production adapters must deliver only to the verified account contact. */
public interface ResetNotifier {
    void send(Contact contact, String token);
}
