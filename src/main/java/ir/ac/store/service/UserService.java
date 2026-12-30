package ir.ac.store.service;

import ir.ac.store.repository.*;
import ir.ac.store.model.ResetChallenge;

import ir.ac.store.model.Address;
import ir.ac.store.model.Contact;
import ir.ac.store.model.Role;
import ir.ac.store.model.Rules;
import ir.ac.store.model.ShoppingCart;
import ir.ac.store.model.User;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

/** Accounts, one active CLI session, and profile/address ownership. */
public final class UserService {
    private static final Duration RESET_TOKEN_LIFETIME = Duration.ofMinutes(10);

    private final UserRepository userRepo;
    private final CartRepository cartRepo;
    private final PasswordHasher hasher;
    private final ResetNotifier notifier;
    private final Clock clock;
    private Integer currentUserId;

    UserService(UserRepository userRepo,
            CartRepository cartRepo, PasswordHasher hasher, ResetNotifier notifier, Clock clock) {
        this.userRepo = userRepo;
        this.cartRepo = cartRepo;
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
                new User(userRepo.nextId(), normalizedContact, name, hasher.hash(password), role);
        userRepo.save(user);
        cartRepo.save(new ShoppingCart(user.id()));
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
        return userRepo.findById(currentUserId).orElseThrow(() -> new DataAccessException("دسترسی به حساب ممکن نیست"));
    }

    public void checkAdminAccess() {
        requireAdmin("این بخش فقط برای مدیر است");
    }

    User requireAdmin() {
        return requireAdmin("این عملیات فقط برای مدیر مجاز است");
    }

    private User requireAdmin(String denialMessage) {
        User user = requireUser();
        Rules.require(user.role() == Role.ADMIN, denialMessage);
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
        userRepo.save(user);
        userRepo.clearChallenge(user.id());
        return profileOf(user);
    }

    public int addAddress(Address address, boolean makeDefault) {
        User user = requireUser();
        int key = user.addAddress(address, makeDefault);
        userRepo.save(user);
        return key;
    }

    public void editAddress(int key, Address address, boolean makeDefault) {
        User user = requireUser();
        user.editAddress(key, address, makeDefault);
        userRepo.save(user);
    }

    public void removeAddress(int key) {
        User user = requireUser();
        user.removeAddress(key);
        userRepo.save(user);
    }

    public Map<Integer, Address> addresses() {
        return requireUser().addresses();
    }

    public void requestPasswordReset(String contact) {
        User user = findByContact(new Contact(contact));
        Rules.require(user != null, "این اطلاعات تماس ثبت نشده است");
        String token = UUID.randomUUID().toString();
        userRepo.saveChallenge(
                new ResetChallenge(user.id(), token, clock.instant().plus(RESET_TOKEN_LIFETIME)));
        notifier.send(user.contact(), token);
    }

    public void resetPassword(String contact, String token, String newPassword) {
        User user = findByContact(new Contact(contact));
        Rules.require(user != null, "این اطلاعات تماس ثبت نشده است");
        ResetChallenge challenge = userRepo.challengeFor(user.id()).orElse(null);
        Rules.require(
                challenge != null
                        && challenge.token().equals(token)
                        && clock.instant().isBefore(challenge.expiresAt()),
                "کد بازیابی نامعتبر یا منقضی است");
        String hash = hasher.hash(newPassword);
        user.changePasswordHash(hash);
        userRepo.save(user);
        userRepo.clearChallenge(user.id());
        if (Integer.valueOf(user.id()).equals(currentUserId)) {
            logout();
        }
    }

    private User findByContact(Contact contact) {
        return userRepo.findByContact(contact).orElse(null);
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
