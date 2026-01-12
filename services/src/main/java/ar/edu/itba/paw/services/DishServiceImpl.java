package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DishServiceImpl implements DishService {

    private final DishDao dishDao;
    private final ImageService imageService;
    private final NeighborhoodService neighborhoodService;
    private final CategoryService categoryService;
    private final ChefService chefService;
    private final ValidationService validationService;

    private final static Logger LOGGER = LoggerFactory.getLogger(DishServiceImpl.class);

    @Autowired
    public DishServiceImpl(DishDao dishDao, ImageService imageService, NeighborhoodService neighborhoodService,
            CategoryService categoryService, ChefService chefService, ValidationService validationService) {
        this.dishDao = dishDao;
        this.imageService = imageService;
        this.neighborhoodService = neighborhoodService;
        this.categoryService = categoryService;
        this.chefService = chefService;
        this.validationService = validationService;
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
    public boolean isValid(Chef chef, int idDish, int cant) {
        Optional<Dish> optional = getDishById(idDish);
        if (optional.isPresent()) {
            Dish dish = optional.get();
            return dish.getChef().getId() == chef.getId() && dish.getStock() >= cant;
        }
        return false;
    }

    @Transactional(readOnly = true)
    @Override
    public List<Dish> queryBuilder(int[] neighborhoods, int[] categories, User user, int page, int size, int minPrice,
            int maxPrice, int order, String searchText/* , int minRating */) {
        return dishDao.queryBuilder(neighborhoods, categories, user, page, size, minPrice, maxPrice, order,
                searchText/* , minRating */);
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalCount(int[] neighborhoods, int[] categories, User user, int minPrice, int maxPrice,
            String searchText/* , int minRating */) {
        return dishDao.getTotalCount(neighborhoods, categories, user, minPrice, maxPrice, searchText/* , minRating */);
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
            int order/* , int minRating */) {
        LOGGER.atDebug().setMessage(
                "Getting dishes by category {} and neighborhood {} and minPrice {} and maxPrice {} and order {}")
                .addArgument(categories)
                .addArgument(neighborhoods)
                .addArgument(min)
                .addArgument(max)
                .addArgument(order)
                .log();
        return dishDao.queryBuilder(neighborhoods, categories, user, page, 16, min, max, order, null/* , minRating */);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Dish> getTopDishes(int cant) {
        return dishDao.getTopDishes(cant);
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

    @Transactional(readOnly = false)
    @Override
    public void deleteDish(int userId, int dishId) {
        LOGGER.atDebug().setMessage("Deleting dish with id {}")
                .addArgument(dishId)
                .log();
        dishDao.deleteDish(dishId);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Dish> getDishByUser(User user, Category[] category) {
        LOGGER.atDebug().setMessage("Getting dishes with category: {} from user with id: {}")
                .addArgument(category)
                .addArgument(user.getId())
                .log();
        if (category == null) {
            return dishDao.getDishByUser(user);
        }
        return dishDao.getDishByUserAndCategories(user, category);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Dish> searchDishesByNameAndChef(String text, Chef chef) {
        String escapedText = text.replace("/", "\\/").replace("%", "\\%");
        LOGGER.atDebug().setMessage("Getting dishes with name:{} from user with id: {}")
                .addArgument(text)
                .addArgument(chef.getId())
                .log();
        return dishDao.searchDishesByNameAndChef(escapedText, chef);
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
    public Menu getMenuByChef(Chef chef) {
        return dishDao.getMenuByChef(chef);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(int[] category, int[] neighborhood, int currentPage, int size, User user, int min, int max,
            int order/* , int minRating */) {
        return dishDao.nextPage(neighborhood, category, user, currentPage, size, min, max, order,
                null/* , minRating */);
    }

    @Transactional(readOnly = true)
    @Override
    public Menu getMenuByChef(Chef chef, Category[] category) {
        return dishDao.getMenuByChef(chef, category);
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
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Override
    public DishSearchResult searchDishes(DishSearchRequest request, Chef currentChef) {
        LOGGER.atDebug().setMessage("Searching dishes with request: page={}, size={}, chefId={}, wantsAllDishes={}")
                .addArgument(request.getPage())
                .addArgument(request.getSize())
                .addArgument(request.getChefId())
                .addArgument(request.isWantsAllDishes())
                .log();

        // Parse price range
        ValidationService.PriceRange priceRange = validationService.parsePriceRange(request.getMinPrice(), request.getMaxPrice());
        int minPriceValue = priceRange.getMinPrice();
        int maxPriceValue = priceRange.getMaxPrice();

        // Convert lists to arrays
        int[] neighborhoodArray = null;
        int[] categoryArray = null;
        if (request.hasNeighborhoods()) {
            neighborhoodArray = request.getNeighborhoods().stream().mapToInt(Integer::intValue).toArray();
        }
        if (request.hasCategories()) {
            categoryArray = request.getCategories().stream().mapToInt(Integer::intValue).toArray();
        }

        // Validate and get chef if specified
        User filterUser = null;
        Chef filterChef = null;
        if (request.hasChefId()) {
            filterChef = chefService.findChefById(request.getChefId())
                    .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.ChefNotFoundException(request.getChefId()));
            filterUser = filterChef;
        }

        // Normalize search text
        String normalizedSearchText = validationService.normalizeSearchText(request.getSearchText());

        // Determine which dishes to return
        List<Dish> listDishes;
        long totalElements;

        if (request.isWantsAllDishes() && filterChef != null && currentChef != null && currentChef.getId() == filterChef.getId()) {
            // ChefPanel: ver todos los platos del propio chef (habilitados y deshabilitados, con o sin stock)
            listDishes = getDishByUserWithoutStatus(filterChef);
            totalElements = listDishes.size(); // For "all dishes" mode, total is the list size
        } else {
            // Vista pública / usuarios: sólo platos disponibles (queryBuilder ya filtra por status/stock)
            listDishes = queryBuilder(
                    neighborhoodArray,
                    categoryArray,
                    filterUser,
                    request.getPage(),
                    request.getSize(),
                    minPriceValue,
                    maxPriceValue,
                    request.getOrderBy(),
                    normalizedSearchText
            );
            totalElements = getTotalCount(neighborhoodArray, categoryArray, filterUser, minPriceValue, maxPriceValue, normalizedSearchText);
        }

        return new DishSearchResult(listDishes, totalElements);
    }

    @Transactional(readOnly = false)
    @Override
    public Dish createDish(CreateDishRequest request, Chef chef) throws IOException {
        LOGGER.atDebug().setMessage("Creating dish with name: {} for chef: {}")
                .addArgument(request.getName())
                .addArgument(chef.getId())
                .log();

        // Validate category exists
        Category category = categoryService.getCategory(request.getCategoryId())
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.CategoryNotFoundException(request.getCategoryId()));

        // Validate step exists
        Step step = getStepByCode(request.getStepCode())
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.StepNotFoundException(request.getStepCode()));

        // Use imageFile if already set, otherwise it should be null (will be handled by create method)
        MultipartFile imageFile = request.getImageFile();

        // Create dish using existing create method
        Dish dish = create(
                request.getName(),
                category,
                request.getDescription(),
                request.getStock(),
                true, // Always start as enabled
                request.getPrice(),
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
    public Dish updateDish(int dishId, UpdateDishRequest request) throws IOException {
        LOGGER.atDebug().setMessage("Updating dish with ID: {}")
                .addArgument(dishId)
                .log();

        // Validate dish exists
        getDishById(dishId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException(dishId));

        // Validate category exists
        Category category = categoryService.getCategory(request.getCategoryId())
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.CategoryNotFoundException(request.getCategoryId()));

        // Validate step exists
        Step step = getStepByCode(request.getStepCode())
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.StepNotFoundException(request.getStepCode()));

        // Use imageFile if already set
        MultipartFile imageFile = request.getImageFile();

        // Update dish using existing updateDish method
        updateDish(
                dishId,
                request.getName(),
                category,
                request.getDescription(),
                request.getStock(),
                request.getPrice(),
                step,
                imageFile
        );

        // Update availability
        setAvailability(dishId, request.getAvailable());

        // Return the updated dish
        return getDishById(dishId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException(dishId));
    }

    @Transactional(readOnly = false)
    @Override
    public Dish patchDish(int dishId, PatchDishRequest request) {
        LOGGER.atDebug().setMessage("Patching dish with ID: {}")
                .addArgument(dishId)
                .log();

        // Validate dish exists
        getDishById(dishId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException(dishId));

        // Update stock if provided
        if (request.hasStock()) {
            updateStock(request.getStock(), dishId);
        }

        // Update availability if provided
        if (request.hasAvailable()) {
            setAvailability(dishId, request.getAvailable());
        }

        // Return the updated dish
        return getDishById(dishId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException(dishId));
    }
}
