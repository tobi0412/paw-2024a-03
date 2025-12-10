package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ReviewDao;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewDao reviewDao;

    @Autowired
    public ReviewServiceImpl(ReviewDao reviewDao) {
        this.reviewDao = reviewDao;
    }

    @Transactional(readOnly = false)
    @Override
    public Review create(int rating, String comment, Chef chef, User user, LocalDateTime date) {
        Review review = reviewDao.create(rating, comment, chef, user, date);
        return review;
    }

    @Transactional(readOnly = true)
    @Override
    public List<Review> getReviewsByChef(Chef chef, int orderBy) {
        return reviewDao.getReviewsByChef(chef, orderBy);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(Chef chef, int page, int size) {
        return reviewDao.nextPage(chef, page, size);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Review> getReviewsByChef(Chef chef, int orderBy, int page, int size) {
        return reviewDao.getReviewsByChef(chef, orderBy, page, size);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Review> getReviewsByUser(User user) {
        return reviewDao.getReviewsByUser(user);
    }

    @Transactional(readOnly = true)
    @Override
    public int[] getRatingQuantity(Chef chef) {
        return reviewDao.getRatingQuantity(chef);
    }

    @Transactional(readOnly = true)
    @Override
    public int getTotalReviewCount(Chef chef) {
        return reviewDao.getTotalReviewCount(chef);
    }
}
