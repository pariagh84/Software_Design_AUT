package ir.ac.store.service;
import ir.ac.store.model.ResetChallenge;

import ir.ac.store.model.Address;
import ir.ac.store.model.Contact;
import ir.ac.store.model.Role;
import ir.ac.store.model.Rules;
import ir.ac.store.model.ShoppingCart;
import ir.ac.store.model.User;

import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Accounts, one active CLI session, and profile/address ownership. */
public final class UserService {
    private static final Duration RESET_TOKEN_LIFETIME = Duration.ofMinutes(10);

    private final StoreState state;
    private final PasswordHasher hasher;
    private final ResetNotifier notifier;
    private final Clock clock;
    private final Map<Integer, ResetChallenge> challenges = new HashMap<>();
    private Integer currentUserId;

    UserService(StoreState state, PasswordHasher hasher, ResetNotifier notifier, Clock clock) {
        this.state = state;
        this.hasher = hasher;
        this.notifier = notifier;
        this.clock = clock;
    }

    public UserProfile register(String name, String contact, String password) {
        return createAccount(name, contact, password, Role.CUSTOMER);
    }

    UserProfile createAccount(String name, String contact, String password, Role role) {
        Contact normalizedContact = new Contact(contact);
        ensureUnique(normalizedContact, null);
        User user =
                new User(state.nextUserId, normalizedContact, name, hasher.hash(password), role);
        state.users.put(user.id(), user);
        state.carts.put(user.id(), new ShoppingCart(user.id()));
        state.nextUserId++;
        return profileOf(user);
    }

    public UserProfile login(String contact, String password) {
        Rules.require(currentUserId == null, "ابتدا از حساب فعلی خارج شوید");
        Contact normalizedContact = new Contact(contact);
        User user = findByContact(normalizedContact);
        Rules.require(
                user != null && hasher.verify(password, user.passwordHash()),
                "اطلاعات ورود اشتباه است");
        currentUserId = user.id();
        return profileOf(user);
    }

    public void logout() {
        currentUserId = null;
    }

    User requireUser() {
        Rules.require(currentUserId != null, "ابتدا وارد حساب شوید");
        return state.users.get(currentUserId);
    }

    User requireAdmin() {
        User user = requireUser();
        Rules.require(user.role() == Role.ADMIN, "این عملیات فقط برای مدیر مجاز است");
        return user;
    }

    public UserProfile profile() {
        return profileOf(requireUser());
    }

    public UserProfile updateProfile(String name, String contact) {
        User user = requireUser();
        Contact normalizedContact = new Contact(contact);
        ensureUnique(normalizedContact, user.id());
        user.updateProfile(name, normalizedContact);
        challenges.remove(user.id());
        return profileOf(user);
    }

    public int addAddress(Address address, boolean makeDefault) {
        return requireUser().addAddress(address, makeDefault);
    }

    public void editAddress(int key, Address address, boolean makeDefault) {
        requireUser().editAddress(key, address, makeDefault);
    }

    public void removeAddress(int key) {
        requireUser().removeAddress(key);
    }

    public Map<Integer, Address> addresses() {
        return requireUser().addresses();
    }

    public void requestPasswordReset(String contact) {
        User user = findByContact(new Contact(contact));
        Rules.require(user != null, "این اطلاعات تماس ثبت نشده است");
        String token = UUID.randomUUID().toString();
        challenges.put(
                user.id(),
                new ResetChallenge(user.id(), token, clock.instant().plus(RESET_TOKEN_LIFETIME)));
        notifier.send(user.contact(), token);
    }

    public void resetPassword(String contact, String token, String newPassword) {
        User user = findByContact(new Contact(contact));
        Rules.require(user != null, "این اطلاعات تماس ثبت نشده است");
        ResetChallenge challenge = challenges.get(user.id());
        Rules.require(
                challenge != null
                        && challenge.token().equals(token)
                        && clock.instant().isBefore(challenge.expiresAt()),
                "کد بازیابی نامعتبر یا منقضی است");
        String hash = hasher.hash(newPassword);
        user.changePasswordHash(hash);
        challenges.remove(user.id());
        if (Integer.valueOf(user.id()).equals(currentUserId)) {
            logout();
        }
    }

    private User findByContact(Contact contact) {
        return state.users.values().stream()
                .filter(user -> user.contact().equals(contact))
                .findFirst()
                .orElse(null);
    }

    private void ensureUnique(Contact contact, Integer exceptId) {
        User existing = findByContact(contact);
        Rules.require(
                existing == null || Integer.valueOf(existing.id()).equals(exceptId),
                "ایمیل یا تلفن تکراری است");
    }

    private UserProfile profileOf(User user) {
        return new UserProfile(
                user.id(),
                user.name(),
                user.contact(),
                user.role(),
                user.addresses(),
                user.defaultAddressId());
    }
}
