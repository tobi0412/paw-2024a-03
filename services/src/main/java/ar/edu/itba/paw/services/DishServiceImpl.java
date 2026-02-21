package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.interfaces.exceptions.CategoryNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.ChefMaxDishesExceededException;
import ar.edu.itba.paw.interfaces.exceptions.ChefNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.StepNotFoundException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.results.DishSearchResult;
import ar.edu.itba.paw.services.util.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DishServiceImpl implements DishService {

    private final DishDao dishDao;
    private final ImageService imageService;
    private final CategoryService categoryService;
    private final ChefService chefService;
    private final ValidationService validationService;
    private final PaginationService paginationService;
    private final SecurityService securityService;

    private final static Logger LOGGER = LoggerFactory.getLogger(DishServiceImpl.class);

    @Autowired
    public DishServiceImpl(DishDao dishDao, ImageService imageService,
            CategoryService categoryService, ChefService chefService, ValidationService validationService,
            PaginationService paginationService, SecurityService securityService) {
        this.dishDao = dishDao;
        this.imageService = imageService;
        this.categoryService = categoryService;
        this.chefService = chefService;
        this.validationService = validationService;
        this.paginationService = paginationService;
        this.securityService = securityService;
    }

    @Transactional(readOnly = false)
    @Override
    public Dish create(String name, Category category, String description, int stock, boolean status, Double price,
            Step step, MultipartFile image, Chef chef) throws IOException {
        LOGGER.atDebug().setMessage("Creating dish {}.").addArgument(name).log();
        int newFk = imageService.uploadImage(image);
        if (newFk <= 0) {
            LOGGER.atWarn().setMessage("Failed to upload image for dish creation").log();
            return null;
        }
        return dishDao.create(name, category, description, stock, status, price, step, newFk, chef);
    }


    @Transactional(readOnly = true)
    @Override
    public List<Dish> queryBuilder(int[] neighborhoods, int[] categories, User user, int page, int size, int minPrice,
            int maxPrice, int order, String searchText) {
        return dishDao.queryBuilder(neighborhoods, categories, user, page, size, minPrice, maxPrice, order,
                searchText);
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalCount(int[] neighborhoods, int[] categories, User user, int minPrice, int maxPrice,
            String searchText) {
        return dishDao.getTotalCount(neighborhoods, categories, user, minPrice, maxPrice, searchText);
    }

    @Transactional(readOnly = false)
    @Override
    public void updateDish(int dishId, String name, Category category, String description, int stock, Double price,
            Step step, MultipartFile image) throws IOException {
        if (image == null || image.isEmpty()) {
            dishDao.updateDish(dishId, name, category, description, stock, price, step, -1);
        } else {
            int newFk = imageService.uploadImage(image);
            dishDao.updateDish(dishId, name, category, description, stock, price, step, newFk);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Dish> getDishById(int dishId) {
        LOGGER.atDebug().setMessage("Getting dish with ID: {}.").addArgument(dishId).log();
        return dishDao.getDishById(dishId);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Dish> getDishes(int[] categories, int[] neighborhoods, int page, User user, int min, int max,
            int order) {
        LOGGER.atDebug().setMessage(
                "Getting dishes by category {} and neighborhood {} and minPrice {} and maxPrice {} and order {}")
                .addArgument(categories)
                .addArgument(neighborhoods)
                .addArgument(min)
                .addArgument(max)
                .addArgument(order)
                .log();
        return dishDao.queryBuilder(neighborhoods, categories, user, page, 16, min, max, order, null);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Dish> searchDishesByName(String text) {
        String escapedText = text.replace("/", "\\/").replace("%", "\\%");
        LOGGER.atDebug().setMessage("Getting dishes with name: {}").addArgument(text).log();
        return dishDao.searchDishesByName(escapedText);
    }

    @Transactional(readOnly = false)
    @Override
    public void setAvailability(int dishId, boolean status) {
        LOGGER.atDebug().setMessage("Setting dish with ID: {} to status: {}")
                .addArgument(dishId)
                .addArgument(status)
                .log();
        dishDao.setAvailability(dishId, status);
    }

    @Transactional(readOnly = false)
    @Override
    public int increaseStock(int dishId, int stock) {
        LOGGER.atDebug().setMessage("Increasing stock to {} for dish with id {}")
                .addArgument(stock)
                .addArgument(dishId)
                .log();
        return dishDao.increaseStock(dishId, stock);
    }

    @Transactional(readOnly = false)
    @Override
    public int decreaseStock(int dishId, int stock) {
        LOGGER.atDebug().setMessage("Decreasing stock to {} for dish with id {}")
                .addArgument(stock)
                .addArgument(dishId)
                .log();
        return dishDao.decreaseStock(dishId, stock);
    }

    @Transactional(readOnly = false)
    @Override
    public void updateStock(int newStock, int dishId) {
        LOGGER.atDebug().setMessage("Updating stock to {} for dish with id {}")
                .addArgument(newStock)
                .addArgument(dishId)
                .log();
        if (newStock < 0) {
            newStock = 0;
        }
        dishDao.updateStock(newStock, dishId);
    }


    @Transactional(readOnly = true)
    @Override
    public Map<Integer, Integer> countDishesByChefs(List<Integer> chefIds) {
        return dishDao.countDishesByChefs(chefIds);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Dish> getDishByUserWithoutStatus(User user) {
        LOGGER.atDebug().setMessage("Getting dishes from user with id: {}")
                .addArgument(user.getId())
                .log();
        return dishDao.getDishByUserWithoutStatus(user);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(int[] category, int[] neighborhood, int currentPage, int size, User user, int min, int max,
            int order) {
        return dishDao.nextPage(neighborhood, category, user, currentPage, size, min, max, order,
                null);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Step> getStepByCode(int code) {
        Step step = Step.fromCode(code);
        return step != null && step != Step.NULL ? Optional.of(step) : Optional.empty();
    }

    @Transactional(readOnly = true)
    @Override
    public List<Step> getAllSteps() {
        return Arrays.stream(Step.values())
                .filter(s -> s != Step.NULL)
                .collect(Collectors.toList());
    }

    /** No specific order (default). */
    private static final int DISH_ORDER_DEFAULT = 0;
    /** Order by price ascending. */
    private static final int DISH_ORDER_PRICE_ASC = 1;
    /** Order by price descending. */
    private static final int DISH_ORDER_PRICE_DESC = -1;

    /**
     * Converts the named orderBy parameter to the internal int code.
     * Invalid or null values default to {@link #DISH_ORDER_DEFAULT}.
     */
    private int parseDishOrderBy(String orderBy) {
        if (orderBy == null || orderBy.isBlank()) {
            return DISH_ORDER_DEFAULT;
        }
        switch (orderBy.trim().toUpperCase()) {
            case "PRICE_ASC":
                return DISH_ORDER_PRICE_ASC;
            case "PRICE_DESC":
                return DISH_ORDER_PRICE_DESC;
            case "DEFAULT":
            default:
                return DISH_ORDER_DEFAULT;
        }
    }

    @Transactional(readOnly = true)
    @Override
    public DishSearchResult searchDishes(int page, int size, List<Integer> neighborhoods, 
                                         List<Integer> categories, Integer chefId, String searchText,
                                         String minPrice, String maxPrice, String orderBy, boolean wantsAllDishes) {
        int orderCode = parseDishOrderBy(orderBy);
        LOGGER.atDebug().setMessage("Searching dishes with request: page={}, size={}, chefId={}, wantsAllDishes={}")
                .addArgument(page)
                .addArgument(size)
                .addArgument(chefId)
                .addArgument(wantsAllDishes)
                .log();

        Chef currentChef = securityService.getCurrentChef().orElse(null);

        paginationService.validatePaginationParamsOrThrow(page, size);

        ValidationService.PriceRange priceRange = validationService.parsePriceRange(minPrice, maxPrice);
        int minPriceValue = priceRange.getMinPrice();
        int maxPriceValue = priceRange.getMaxPrice();

        int[] neighborhoodArray = null;
        int[] categoryArray = null;
        if (neighborhoods != null && !neighborhoods.isEmpty()) {
            neighborhoodArray = neighborhoods.stream().mapToInt(Integer::intValue).toArray();
        }
        if (categories != null && !categories.isEmpty()) {
            categoryArray = categories.stream().mapToInt(Integer::intValue).toArray();
        }

        User filterUser = null;
        Chef filterChef = null;
        if (chefId != null) {
            filterChef = chefService.findChefById(chefId)
                    .orElseThrow(() -> new ChefNotFoundException(chefId));
            filterUser = filterChef;
        }

        String normalizedSearchText = validationService.normalizeSearchText(searchText);

        List<Dish> listDishes;
        long totalElements;

        if (wantsAllDishes && filterChef != null && currentChef != null && currentChef.getId() == filterChef.getId()) {
            listDishes = getDishByUserWithoutStatus(filterChef);
            totalElements = listDishes.size();
        } else {
            listDishes = queryBuilder(
                    neighborhoodArray,
                    categoryArray,
                    filterUser,
                    page,
                    size,
                    minPriceValue,
                    maxPriceValue,
                    orderCode,
                    normalizedSearchText
            );
            totalElements = getTotalCount(neighborhoodArray, categoryArray, filterUser, minPriceValue, maxPriceValue, normalizedSearchText);
        }

        return new DishSearchResult(listDishes, totalElements);
    }

    /** Maximum number of dishes allowed per chef. */
    private static final int MAX_DISHES_PER_CHEF = 500;

    @Transactional(readOnly = false)
    @Override
    public Dish createDish(String name, Integer categoryId, String description, Integer stepCode,
                           Integer stock, Double price, InputStream imageInputStream) throws IOException {
        Chef chef = securityService.getCurrentChef().orElseThrow(() ->
                new IllegalStateException("Chef should be authenticated at this point"));

        int currentDishCount = dishDao.countAllDishesByChefs(Collections.singletonList(chef.getId()))
                .getOrDefault(chef.getId(), 0);
        if (currentDishCount >= MAX_DISHES_PER_CHEF) {
            throw new ChefMaxDishesExceededException(currentDishCount, MAX_DISHES_PER_CHEF);
        }

        LOGGER.atDebug().setMessage("Creating dish with name: {} for chef: {}")
                .addArgument(name)
                .addArgument(chef.getId())
                .log();

        Category category = categoryService.getCategory(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        Step step = getStepByCode(stepCode)
                .orElseThrow(() -> new StepNotFoundException(stepCode));

        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] bytes = FileUtils.readInputStream(imageInputStream);
            if (bytes.length > 0) {
                imageFile = FileUtils.createMultipartFile("file", "dish-image.jpg", "image/jpeg", bytes);
            }
        }

        Dish dish = create(
                name,
                category,
                description,
                stock,
                true,
                price,
                step,
                imageFile,
                chef
        );

        if (dish == null) {
            throw new RuntimeException("Failed to create dish");
        }

        return dish;
    }

    @Transactional(readOnly = false)
    @Override
    public Dish updateDish(int dishId, String name, Integer categoryId, String description, Integer stepCode,
                          Integer stock, Double price, Boolean available, InputStream imageInputStream) throws IOException {
        LOGGER.atDebug().setMessage("Updating dish with ID: {}")
                .addArgument(dishId)
                .log();

        getDishById(dishId)
                .orElseThrow(() -> new DishNotFoundException(dishId));

        Category category = categoryService.getCategory(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        Step step = getStepByCode(stepCode)
                .orElseThrow(() -> new StepNotFoundException(stepCode));

        // Convert InputStream to MultipartFile if present
        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] bytes = FileUtils.readInputStream(imageInputStream);
            if (bytes.length > 0) {
                imageFile = FileUtils.createMultipartFile("file", "dish-image.jpg", "image/jpeg", bytes);
            }
        }

        updateDish(
                dishId,
                name,
                category,
                description,
                stock,
                price,
                step,
                imageFile
        );

        setAvailability(dishId, available);

        return getDishById(dishId)
                .orElseThrow(() -> new DishNotFoundException(dishId));
    }

    @Transactional(readOnly = false)
    @Override
    public Dish patchDish(int dishId, Integer stock, Boolean available) {
        LOGGER.atDebug().setMessage("Patching dish with ID: {}")
                .addArgument(dishId)
                .log();

        getDishById(dishId)
                .orElseThrow(() -> new DishNotFoundException(dishId));

        if (stock != null) {
            updateStock(stock, dishId);
        }

        if (available != null) {
            setAvailability(dishId, available);
        }

        return getDishById(dishId)
                .orElseThrow(() -> new DishNotFoundException(dishId));
    }
}
