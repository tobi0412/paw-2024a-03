package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;

import java.time.LocalDateTime;
import java.util.List;

public interface ReviewService {
    Review create(int rating, String comment, Chef chef, User user, LocalDateTime date);

    List<Review> getReviewsByChef(Chef chef, int orderBy);

    List<Review> getReviewsByChef(Chef chef, int orderBy, int page, int size);

    List<Review> getReviewsByUser(User user);

    boolean nextPage(Chef chef, int page, int size);

    /*
     * Returns the quantity of each rating for a chef, in the following order:
     * 1,2,3,4,5
     */
    int[] getRatingQuantity(Chef chef);

    int getTotalReviewCount(Chef chef);

    void rateOrder(int orderId, int rating, String comment, User user);
}
