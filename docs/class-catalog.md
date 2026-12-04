# شناسنامه کلاس‌های نسخه فعلی

این فهرست از کلاس‌های کامپایل‌شده استخراج شده است. اعضای تولیدشده توسط کامپایلر نیز ممکن است نمایش داده شوند.

## ir.ac.store.service.UserService

```java
Compiled from "UserService.java"
public final class ir.ac.store.service.UserService {
  private static final java.time.Duration RESET_TOKEN_LIFETIME;
  private final ir.ac.store.service.StoreState state;
  private final ir.ac.store.service.PasswordHasher hasher;
  private final ir.ac.store.service.ResetNotifier notifier;
  private final java.time.Clock clock;
  private final java.util.Map<java.lang.Integer, ir.ac.store.service.ResetChallenge> challenges;
  private java.lang.Integer currentUserId;
  ir.ac.store.service.UserService(ir.ac.store.service.StoreState, ir.ac.store.service.PasswordHasher, ir.ac.store.service.ResetNotifier, java.time.Clock);
  public ir.ac.store.service.UserProfile register(java.lang.String, java.lang.String, java.lang.String);
  ir.ac.store.service.UserProfile createAccount(java.lang.String, java.lang.String, java.lang.String, ir.ac.store.model.Role);
  public ir.ac.store.service.UserProfile login(java.lang.String, java.lang.String);
  public void logout();
  ir.ac.store.model.User requireUser();
  ir.ac.store.model.User requireAdmin();
  public ir.ac.store.service.UserProfile profile();
  public ir.ac.store.service.UserProfile updateProfile(java.lang.String, java.lang.String);
  public int addAddress(ir.ac.store.model.Address, boolean);
  public void editAddress(int, ir.ac.store.model.Address, boolean);
  public void removeAddress(int);
  public java.util.Map<java.lang.Integer, ir.ac.store.model.Address> addresses();
  public void requestPasswordReset(java.lang.String);
  public void resetPassword(java.lang.String, java.lang.String, java.lang.String);
  private ir.ac.store.model.User findByContact(ir.ac.store.model.Contact);
  private void ensureUnique(ir.ac.store.model.Contact, java.lang.Integer);
  private ir.ac.store.service.UserProfile profileOf(ir.ac.store.model.User);
  private static boolean lambda$findByContact$0(ir.ac.store.model.Contact, ir.ac.store.model.User);
  static {};
}
```

