package ir.ac.store.model;

/** Nullable fields mean no restriction; rating is a minimum, not an exact match. */
public record ProductFilter(
        Integer categoryId,
        Money minimum,
        Money maximum,
        String brand,
        Integer minimumRating,
        boolean inStockOnly) {
    public ProductFilter {
        if (minimum != null && maximum != null) {
            Rules.require(minimum.compareTo(maximum) <= 0, "حداقل قیمت از حداکثر بیشتر است");
        }
        if (minimumRating != null) {
            Rules.require(minimumRating >= 1 && minimumRating <= 5, "امتیاز نامعتبر است");
        }
        if (categoryId != null) {
            Rules.require(categoryId > 0, "دسته نامعتبر است");
        }
        if (brand != null) {
            brand = Rules.text(brand, "برند", 100);
        }
    }

    public static ProductFilter all() {
        return new ProductFilter(null, null, null, null, null, false);
    }
}
