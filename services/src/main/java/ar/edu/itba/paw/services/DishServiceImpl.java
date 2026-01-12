package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DishServiceImpl implements DishService {

    private final DishDao dishDao;
    private final ImageService imageService;
    private final CategoryService categoryService;
    private final ChefService chefService;
    private final ValidationService validationService;
    private final PaginationService paginationService;

    private final static Logger LOGGER = LoggerFactory.getLogger(DishServiceImpl.class);

    @Autowired
    public DishServiceImpl(DishDao dishDao, ImageService imageService,
            CategoryService categoryService, ChefService chefService, ValidationService validationService,
            PaginationService paginationService) {
        this.dishDao = dishDao;
        this.imageService = imageService;
        this.categoryService = categoryService;
        this.chefService = chefService;
        this.validationService = validationService;
        this.paginationService = paginationService;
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
    public Map<Integer, Integer> countDishesByChefs(List<Integer> chefIds) {
        return dishDao.countDishesByChefs(chefIds);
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
    public DishSearchResult searchDishes(int page, int size, List<Integer> neighborhoods, 
                                         List<Integer> categories, Integer chefId, String searchText,
                                         String minPrice, String maxPrice, int orderBy, boolean wantsAllDishes,
                                         Chef currentChef) {
        LOGGER.atDebug().setMessage("Searching dishes with request: page={}, size={}, chefId={}, wantsAllDishes={}")
                .addArgument(page)
                .addArgument(size)
                .addArgument(chefId)
                .addArgument(wantsAllDishes)
                .log();

        // Validate pagination parameters (throws InvalidPaginationException if invalid)
        paginationService.validatePaginationParamsOrThrow(page, size);

        // Parse price range
        ValidationService.PriceRange priceRange = validationService.parsePriceRange(minPrice, maxPrice);
        int minPriceValue = priceRange.getMinPrice();
        int maxPriceValue = priceRange.getMaxPrice();

        // Convert lists to arrays
        int[] neighborhoodArray = null;
        int[] categoryArray = null;
        if (neighborhoods != null && !neighborhoods.isEmpty()) {
            neighborhoodArray = neighborhoods.stream().mapToInt(Integer::intValue).toArray();
        }
        if (categories != null && !categories.isEmpty()) {
            categoryArray = categories.stream().mapToInt(Integer::intValue).toArray();
        }

        // Validate and get chef if specified
        User filterUser = null;
        Chef filterChef = null;
        if (chefId != null) {
            filterChef = chefService.findChefById(chefId)
                    .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.ChefNotFoundException(chefId));
            filterUser = filterChef;
        }

        // Normalize search text
        String normalizedSearchText = validationService.normalizeSearchText(searchText);

        // Determine which dishes to return
        List<Dish> listDishes;
        long totalElements;

        if (wantsAllDishes && filterChef != null && currentChef != null && currentChef.getId() == filterChef.getId()) {
            // ChefPanel: ver todos los platos del propio chef (habilitados y deshabilitados, con o sin stock)
            listDishes = getDishByUserWithoutStatus(filterChef);
            totalElements = listDishes.size(); // For "all dishes" mode, total is the list size
        } else {
            // Vista pública / usuarios: sólo platos disponibles (queryBuilder ya filtra por status/stock)
            listDishes = queryBuilder(
                    neighborhoodArray,
                    categoryArray,
                    filterUser,
                    page,
                    size,
                    minPriceValue,
                    maxPriceValue,
                    orderBy,
                    normalizedSearchText
            );
            totalElements = getTotalCount(neighborhoodArray, categoryArray, filterUser, minPriceValue, maxPriceValue, normalizedSearchText);
        }

        return new DishSearchResult(listDishes, totalElements);
    }

    @Transactional(readOnly = false)
    @Override
    public Dish createDish(String name, Integer categoryId, String description, Integer stepCode,
                           Integer stock, Double price, InputStream imageInputStream, Chef chef) throws IOException {
        LOGGER.atDebug().setMessage("Creating dish with name: {} for chef: {}")
                .addArgument(name)
                .addArgument(chef.getId())
                .log();

        // Validate category exists
        Category category = categoryService.getCategory(categoryId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.CategoryNotFoundException(categoryId));

        // Validate step exists
        Step step = getStepByCode(stepCode)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.StepNotFoundException(stepCode));

        // Convert InputStream to MultipartFile if present
        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] bytes = readInputStream(imageInputStream);
            if (bytes.length > 0) {
                imageFile = createMultipartFile("file", "dish-image.jpg", "image/jpeg", bytes);
            }
        }

        // Create dish using existing create method
        Dish dish = create(
                name,
                category,
                description,
                stock,
                true, // Always start as enabled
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

        // Validate dish exists
        getDishById(dishId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException(dishId));

        // Validate category exists
        Category category = categoryService.getCategory(categoryId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.CategoryNotFoundException(categoryId));

        // Validate step exists
        Step step = getStepByCode(stepCode)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.StepNotFoundException(stepCode));

        // Convert InputStream to MultipartFile if present
        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] bytes = readInputStream(imageInputStream);
            if (bytes.length > 0) {
                imageFile = createMultipartFile("file", "dish-image.jpg", "image/jpeg", bytes);
            }
        }

        // Update dish using existing updateDish method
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

        // Update availability
        setAvailability(dishId, available);

        // Return the updated dish
        return getDishById(dishId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException(dishId));
    }

    @Transactional(readOnly = false)
    @Override
    public Dish patchDish(int dishId, Integer stock, Boolean available) {
        LOGGER.atDebug().setMessage("Patching dish with ID: {}")
                .addArgument(dishId)
                .log();

        // Validate dish exists
        getDishById(dishId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException(dishId));

        // Update stock if provided
        if (stock != null) {
            updateStock(stock, dishId);
        }

        // Update availability if provided
        if (available != null) {
            setAvailability(dishId, available);
        }

        // Return the updated dish
        return getDishById(dishId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException(dishId));
    }

    private byte[] readInputStream(InputStream inputStream) throws IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int nRead;
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

    private MultipartFile createMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
        return new MultipartFile() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public String getOriginalFilename() {
                return originalFilename;
            }

            @Override
            public String getContentType() {
                return contentType;
            }

            @Override
            public boolean isEmpty() {
                return content == null || content.length == 0;
            }

            @Override
            public long getSize() {
                return content != null ? content.length : 0;
            }

            @Override
            public byte[] getBytes() throws IOException {
                return content != null ? content : new byte[0];
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return new ByteArrayInputStream(content != null ? content : new byte[0]);
            }

            @Override
            public void transferTo(java.io.File dest) throws IOException, IllegalStateException {
                if (content == null) {
                    return;
                }
                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(dest)) {
                    fos.write(content);
                }
            }
        };
    }
}
