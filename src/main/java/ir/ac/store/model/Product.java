package ir.ac.store.model;

import java.time.Instant;
import java.util.List;

/** Immutable entity snapshot. All replacements preserve id and createdAt. */
public record Product(
        int id,
        String name,
        String description,
        Money price,
        int stock,
        int categoryId,
        String brand,
        List<String> images,
        boolean active,
        Instant createdAt) {
    public Product {
        Rules.require(id > 0 && categoryId > 0, "شناسه محصول یا دسته نامعتبر است");
        name = Rules.text(name, "نام محصول", 120);
        description = Rules.text(description, "شرح محصول", 2000);
        brand = Rules.text(brand, "برند", 100);
        Rules.require(
                price != null && stock >= 0 && createdAt != null, "قیمت یا موجودی نامعتبر است");
        Rules.require(images != null, "فهرست تصاویر نامعتبر است");
        images = List.copyOf(images);
        for (String image : images) {
            Rules.text(image, "نشانی تصویر", 1000);
        }
    }

    public Product withStock(int value) {
        return new Product(
                id, name, description, price, value, categoryId, brand, images, active, createdAt);
    }

    public Product deactivate() {
        return new Product(
                id, name, description, price, stock, categoryId, brand, images, false, createdAt);
    }
}
