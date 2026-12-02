package ir.ac.store.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** Entity. RI: saved-address keys are unique; the default key is present or null. */
public final class User {
    private final int id;
    private final Role role;
    private Contact contact;
    private String name;
    private String passwordHash;
    private final Map<Integer, Address> addresses = new LinkedHashMap<>();
    private Integer defaultAddressId;
    private int nextAddressId = 1;

    public User(int id, Contact contact, String name, String passwordHash, Role role) {
        Rules.require(id > 0 && role != null && contact != null, "کاربر نامعتبر است");
        this.id = id;
        this.role = role;
        updateProfile(name, contact);
        changePasswordHash(passwordHash);
    }

    public int id() {
        return id;
    }

    public Role role() {
        return role;
    }

    public Contact contact() {
        return contact;
    }

    public String name() {
        return name;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public Map<Integer, Address> addresses() {
        return Map.copyOf(addresses);
    }

    public Integer defaultAddressId() {
        return defaultAddressId;
    }

    public void updateProfile(String name, Contact contact) {
        String checkedName = Rules.text(name, "نام", 100);
        Rules.require(contact != null, "اطلاعات تماس نامعتبر است");
        this.name = checkedName;
        this.contact = contact;
    }

    public void changePasswordHash(String hash) {
        passwordHash = Rules.text(hash, "هش رمز", 500);
    }

    public int addAddress(Address address, boolean makeDefault) {
        Rules.require(address != null, "نشانی الزامی است");
        int key = nextAddressId++;
        addresses.put(key, address);
        if (defaultAddressId == null || makeDefault) {
            defaultAddressId = key;
        }
        return key;
    }

    public Address address(int key) {
        Rules.require(addresses.containsKey(key), "نشانی متعلق به شما نیست یا وجود ندارد");
        return addresses.get(key);
    }

    public void editAddress(int key, Address address, boolean makeDefault) {
        address(key);
        Rules.require(address != null, "نشانی الزامی است");
        addresses.put(key, address);
        if (makeDefault) {
            defaultAddressId = key;
        }
    }

    public void removeAddress(int key) {
        address(key);
        addresses.remove(key);
        if (Integer.valueOf(key).equals(defaultAddressId)) {
            defaultAddressId = addresses.keySet().stream().findFirst().orElse(null);
        }
    }
}
