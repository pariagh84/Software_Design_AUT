package ir.ac.store.service;

import ir.ac.store.model.Address;
import ir.ac.store.model.Contact;
import ir.ac.store.model.Role;

import java.util.Map;

/** Safe presentation projection: no password hash or reset token. */
public record UserProfile(
        int id,
        String name,
        Contact contact,
        Role role,
        Map<Integer, Address> addresses,
        Integer defaultAddressId) {
    public UserProfile {
        addresses = Map.copyOf(addresses);
    }
}
