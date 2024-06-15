package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;

import java.sql.Timestamp;
import java.util.List;

public interface ReviewDao {

    Review create(int rating, String comment, Chef chef, User user, Timestamp date);

    List<Review> getReviewsByChef(Chef chef, int orderBy);

    List<Review> getReviewsByChef(Chef chef, int orderBy, int page);

    List<Review> getReviewsByUser(User user);

    boolean nextPage(Chef chef, int page);

    int[] getRatingQuantity(Chef chef);
}
