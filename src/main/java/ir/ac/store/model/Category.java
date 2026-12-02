package ir.ac.store.model;

public record Category(int id, String name, boolean active) {
    public Category {
        Rules.require(id > 0, "شناسه دسته نامعتبر است");
        name = Rules.text(name, "نام دسته", 100);
    }
}
