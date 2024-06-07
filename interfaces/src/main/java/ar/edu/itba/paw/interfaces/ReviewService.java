package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;

import java.util.List;

public interface ReviewService {
    Review create(int rating, String comment, Chef chef, User user);

    List<Review> getReviewsByChef(Chef chef);

    List<Review> getReviewsByUser(User user);
}
