package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.ReviewDao;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.models.results.ReviewSearchResult;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewDao reviewDao;
    private final ChefService chefService;
    private final OrderService orderService;
    private final PaginationService paginationService;

    @Autowired
    public ReviewServiceImpl(ReviewDao reviewDao, @Lazy ChefService chefService, @Lazy OrderService orderService,
            PaginationService paginationService) {
        this.reviewDao = reviewDao;
        this.chefService = chefService;
        this.orderService = orderService;
        this.paginationService = paginationService;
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

    @Transactional(readOnly = false)
    @Override
    public void rateOrder(int orderId, int rating, String comment, User user) {
        Order order = orderService.getOrderById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        
        chefService.rateChef(order.getChef(), rating, comment, user);
        orderService.setRated(order);
    }

    @Transactional(readOnly = true)
    @Override
    public ReviewSearchResult searchReviewsByChef(int chefId, int orderBy, int page, int size) {
        // Validate pagination parameters (throws InvalidPaginationException if invalid)
        paginationService.validatePaginationParamsOrThrow(page, size);

        // Validate chef exists
        Chef chef = chefService.findChefById(chefId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.ChefNotFoundException(chefId));

        // Get reviews with pagination
        List<Review> reviews = getReviewsByChef(chef, orderBy, page, size);

        // Get total count
        int totalCount = getTotalReviewCount(chef);

        return new ReviewSearchResult(reviews, totalCount);
    }
}
