package ir.ac.store.cli;

import ir.ac.store.model.Money;
import ir.ac.store.model.ProductFilter;
import ir.ac.store.model.SortOption;
import ir.ac.store.service.ProductService;
import ir.ac.store.service.ReviewService;

public final class CatalogMenu {
    private final ProductService products;
    private final ReviewService reviews;
    private final ConsoleIo io;

    public CatalogMenu(ProductService products, ReviewService reviews, ConsoleIo io) {
        this.products = products;
        this.reviews = reviews;
        this.io = io;
    }

    public void open() {
        io.show(
                "1 همه محصولات | 2 جزئیات | 3 جستجو | 4 فیلتر و مرتب‌سازی | 5 دسته‌ها | 6 محصولات"
                        + " یک دسته");
        switch (io.number("انتخاب")) {
            case 1 -> io.list(products.search("", ProductFilter.all(), SortOption.NEWEST));
            case 2 -> details();
            case 3 ->
                    io.list(
                            products.search(
                                    io.read("عبارت جستجو"),
                                    ProductFilter.all(),
                                    SortOption.NEWEST));
            case 4 -> filter();
            case 5 -> io.list(products.categories());
            case 6 -> io.list(products.productsInCategory(io.number("شناسه دسته")));
            default -> io.show("گزینه نامعتبر است.");
        }
    }

    private void details() {
        int id = io.number("شناسه محصول");
        io.show(products.details(id));
        io.show("میانگین امتیاز: " + products.averageRating(id));
        io.list(reviews.reviews(id));
    }

    private void filter() {
        String query = io.read("عبارت جستجو؛ اختیاری");
        Integer category = io.optionalNumber("شناسه دسته");
        Money minimum = io.optionalMoney("حداقل قیمت");
        Money maximum = io.optionalMoney("حداکثر قیمت");
        String brand = io.read("برند؛ اختیاری");
        Integer rating = io.optionalNumber("حداقل امتیاز");
        boolean inStock = io.yes("فقط موجود؟");
        ProductFilter filter =
                new ProductFilter(
                        category,
                        minimum,
                        maximum,
                        brand.isBlank() ? null : brand,
                        rating,
                        inStock);
        io.list(products.search(query, filter, io.option("مرتب‌سازی", SortOption.class)));
    }
}
