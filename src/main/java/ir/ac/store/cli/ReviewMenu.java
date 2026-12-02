package ir.ac.store.cli;

import ir.ac.store.service.ReviewService;

public final class ReviewMenu {
    private final ReviewService reviews;
    private final ConsoleIo io;

    public ReviewMenu(ReviewService reviews, ConsoleIo io) {
        this.reviews = reviews;
        this.io = io;
    }

    public void open() {
        io.show("1 ثبت یا ویرایش نظر | 2 ثبت یا ویرایش امتیاز | 3 نمایش نظرات");
        switch (io.number("انتخاب")) {
            case 1 -> io.show(reviews.addComment(io.number("شناسه محصول"), io.read("متن نظر")));
            case 2 ->
                    io.show(
                            reviews.rateProduct(
                                    io.number("شناسه محصول"), io.number("امتیاز 1 تا 5")));
            case 3 -> io.list(reviews.reviews(io.number("شناسه محصول")));
            default -> io.show("گزینه نامعتبر است.");
        }
    }
}
