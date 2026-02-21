package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.interfaces.exceptions.UserAlreadyChefException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.results.ChefSearchResult;
import ar.edu.itba.paw.models.results.ChefWithDishCount;
import ar.edu.itba.paw.services.util.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChefServiceImpl implements ChefService {

    private final ChefDao chefDao;
    private final ImageService imageService;
    private final NeighborhoodService neighborhoodService;
    private final ReviewService reviewService;
    private final UserService userService;
    private final ValidationService validationService;
    private final DishService dishService;
    private final PaginationService paginationService;

    private final static Logger LOGGER = LoggerFactory.getLogger(ChefServiceImpl.class);

    @Autowired
    public ChefServiceImpl(ChefDao chefDao, ImageService imageService, NeighborhoodService neighborhoodService,
            ReviewService reviewService, UserService userService, ValidationService validationService,
            @Lazy DishService dishService, PaginationService paginationService) {
        this.chefDao = chefDao;
        this.imageService = imageService;
        this.neighborhoodService = neighborhoodService;
        this.reviewService = reviewService;
        this.userService = userService;
        this.validationService = validationService;
        this.dishService = dishService;
        this.paginationService = paginationService;
    }

    @Transactional(readOnly = false)
    @Override
    public Chef registerChef(User user, Neighborhood neighborhood, String address, MultipartFile image,
            String description, boolean cash, boolean transfer, String cbu) throws IOException {
        LOGGER.atDebug().setMessage("Register as chef user with ID: {}").addArgument(user.getId()).log();
        int fkImg;
        if (image != null)
            fkImg = imageService.uploadImage(image);
        else
            fkImg = -1;
        return chefDao.registerChef(user, neighborhood, address, fkImg, description, cash, transfer, cbu);
    }

    @Transactional(readOnly = false)
    @Override
    public Chef registerChefComplete(User user, Neighborhood neighborhood, String address, MultipartFile image,
            String description, boolean cash, boolean transfer, String cbu) throws IOException {
        LOGGER.atDebug().setMessage("Register complete (chef + user flag) for user with ID: {}")
                .addArgument(user.getId()).log();
        Chef chef = registerChef(user, neighborhood, address, image, description, cash, transfer, cbu);
        if (chef != null) {
            userService.setIsChef(user.getId());
        }
        return chef;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Chef> findChefById(int id) {
        LOGGER.atDebug().setMessage("Getting chef with ID: {}").addArgument(id).log();
        return chefDao.findChefById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<ChefWithDishCount> findChefByIdWithDishCount(int chefId) {
        LOGGER.atDebug().setMessage("Getting chef with ID {} and dish count").addArgument(chefId).log();
        Optional<Chef> chefOpt = chefDao.findChefById(chefId);
        if (chefOpt.isEmpty()) {
            return Optional.empty();
        }
        
        Chef chef = chefOpt.get();
        Map<Integer, Integer> dishCounts = dishService.countDishesByChefs(Collections.singletonList(chef.getId()));
        int dishCount = dishCounts.getOrDefault(chef.getId(), 0);
        
        return Optional.of(new ChefWithDishCount(chef, dishCount));
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(int[] category, int[] neighborhood, int currentPage, int size, User user, int orderBy,
            int minRating) {
        return chefDao.nextPage(neighborhood, category, user, currentPage, size, orderBy, minRating);
    }

    @Transactional(readOnly = false)
    @Override
    public Chef editChef(int id, String firstName, String lastName, String phone, String address, String description,
            int neighborhood, MultipartFile image, boolean cash, boolean transfer, String cbu) throws IOException {
        if (image == null || image.isEmpty()) {
            return chefDao.editChef(id, firstName, lastName, phone, address, description,
                    neighborhoodService.getNeighborhood(neighborhood).orElse(null), -1, cash, transfer, cbu);
        } else {
            int fkImage = imageService.uploadImage(image);
            return chefDao.editChef(id, firstName, lastName, phone, address, description,
                    neighborhoodService.getNeighborhood(neighborhood).orElse(null), fkImage, cash, transfer, cbu);
        }
    }

    @Transactional(readOnly = false)
    @Override
    public Chef editChef(int chefId, String firstName, String lastName, String phone, String address, String description,
            int neighborhoodId, InputStream imageInputStream, boolean cash, boolean transfer, String cbu) throws IOException {
        LOGGER.atDebug().setMessage("Editing chef with ID: {}").addArgument(chefId).log();

        findChefById(chefId)
                .orElseThrow(() -> new IllegalArgumentException("Chef not found: " + chefId));

        neighborhoodService.getNeighborhood(neighborhoodId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid neighborhood ID: " + neighborhoodId));

        // Convert InputStream to MultipartFile if present
        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] bytes = FileUtils.readInputStream(imageInputStream);
            if (bytes.length > 0) {
                imageFile = FileUtils.createMultipartFile("image", "chef-image.jpg", "image/jpeg", bytes);
            }
        }

        return editChef(chefId, firstName, lastName, phone, address, description, neighborhoodId, imageFile, cash, transfer, cbu);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Chef> getChefs(String searchText, int[] icategories, int[] ineighborhoods, User current, int page,
            int size, int orderBy,
            int minRating) {
        return chefDao.queryBuilder(searchText, ineighborhoods, icategories, current, page, size, orderBy, minRating);
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalCount(String searchText, int[] categories, int[] neighborhoods, User current, int minRating) {
        return chefDao.getTotalCount(searchText, neighborhoods, categories, current, minRating);
    }

    @Transactional(readOnly = false)
    @Override
    public void rateChef(Chef chef, int rating, String comment, User user) {
        chefDao.rateChef(chef, rating);
        LocalDateTime time = LocalDateTime.now();
        reviewService.create(rating, comment, chef, user, time);
    }

    /** Order by rating descending (default). */
    private static final int CHEF_ORDER_RATING_DESC = -2;
    /** Order by rating ascending. */
    private static final int CHEF_ORDER_RATING_ASC = 2;
    /** Order by sales descending. */
    private static final int CHEF_ORDER_SALES_DESC = 3;

    /**
     * Converts the named order parameter to the internal int code.
     * Invalid or null values default to {@link #CHEF_ORDER_RATING_DESC}.
     */
    private int parseChefOrder(String order) {
        if (order == null || order.isBlank()) {
            return CHEF_ORDER_RATING_DESC;
        }
        switch (order.trim().toUpperCase()) {
            case "RATING_DESC":
                return CHEF_ORDER_RATING_DESC;
            case "RATING_ASC":
                return CHEF_ORDER_RATING_ASC;
            case "SALES_DESC":
                return CHEF_ORDER_SALES_DESC;
            default:
                return CHEF_ORDER_RATING_DESC;
        }
    }

    @Transactional(readOnly = true)
    @Override
    public ChefSearchResult searchChefs(List<Integer> neighborhoods, String searchText, int page, int size, String order, int minRating) {
        int orderBy = parseChefOrder(order);
        LOGGER.atDebug().setMessage("Searching chefs with request: page={}, size={}, orderBy={}, minRating={}")
                .addArgument(page)
                .addArgument(size)
                .addArgument(orderBy)
                .addArgument(minRating)
                .log();

        paginationService.validatePaginationParamsOrThrow(page, size);

        String normalizedSearchText = validationService.normalizeSearchText(searchText);

        int[] neighborhoodArray = null;
        if (neighborhoods != null && !neighborhoods.isEmpty()) {
            neighborhoodArray = neighborhoods.stream().mapToInt(Integer::intValue).toArray();
        }

        List<Chef> chefs = getChefs(normalizedSearchText, null, neighborhoodArray, null, 
                page, size, orderBy, minRating);
        
        long totalCount = getTotalCount(normalizedSearchText, null, neighborhoodArray, null, minRating);

        List<Integer> chefIds = chefs.stream().map(Chef::getId).collect(Collectors.toList());
        Map<Integer, Integer> dishCounts = dishService.countDishesByChefs(chefIds);

        return new ChefSearchResult(chefs, totalCount, dishCounts);
    }

    @Transactional(readOnly = false)
    @Override
    public Chef registerChef(int userId, int neighborhoodId, String address, InputStream imageInputStream,
                            String description, boolean cash, boolean transfer, String cbu) throws IOException {
        LOGGER.atDebug().setMessage("Registering user {} as chef").addArgument(userId).log();

        User user = userService.findByIdOrThrow(userId);
        
        if (user.isIsChef()) {
            throw new UserAlreadyChefException(userId);
        }
        Neighborhood neighborhood = neighborhoodService.getNeighborhood(neighborhoodId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid neighborhood ID: " + neighborhoodId));

        // Convert InputStream to MultipartFile if present
        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] bytes = FileUtils.readInputStream(imageInputStream);
            if (bytes.length > 0) {
                imageFile = FileUtils.createMultipartFile("image", "chef-image.jpg", "image/jpeg", bytes);
            }
        }

        return registerChefComplete(user, neighborhood, address, imageFile, description, cash, transfer, cbu);
    }

}
