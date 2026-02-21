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

    /** Default order. */
    private static final int REVIEW_ORDER_DEFAULT = 0;
    /** Order by rating high to low. */
    private static final int REVIEW_ORDER_RATING_DESC = 1;
    /** Order by rating low to high. */
    private static final int REVIEW_ORDER_RATING_ASC = -1;
    /** Order by most recent first. */
    private static final int REVIEW_ORDER_MOST_RECENT = 2;

    /**
     * Converts the named orderBy parameter to the internal int code.
     * Invalid or null values default to {@link #REVIEW_ORDER_DEFAULT}.
     */
    private int parseReviewOrderBy(String orderBy) {
        if (orderBy == null || orderBy.isBlank()) {
            return REVIEW_ORDER_DEFAULT;
        }
        switch (orderBy.trim().toUpperCase()) {
            case "RATING_DESC":
            case "RATING_HIGH_TO_LOW":
                return REVIEW_ORDER_RATING_DESC;
            case "RATING_ASC":
            case "RATING_LOW_TO_HIGH":
                return REVIEW_ORDER_RATING_ASC;
            case "MOST_RECENT":
                return REVIEW_ORDER_MOST_RECENT;
            case "DEFAULT":
            default:
                return REVIEW_ORDER_DEFAULT;
        }
    }

    @Transactional(readOnly = true)
    @Override
    public ReviewSearchResult searchReviewsByChef(int chefId, String orderBy, int page, int size) {
        int orderByCode = parseReviewOrderBy(orderBy);
        paginationService.validatePaginationParamsOrThrow(page, size);

        Chef chef = chefService.findChefById(chefId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.ChefNotFoundException(chefId));

        List<Review> reviews = getReviewsByChef(chef, orderByCode, page, size);

        int totalCount = getTotalReviewCount(chef);

        return new ReviewSearchResult(reviews, totalCount);
    }
}
