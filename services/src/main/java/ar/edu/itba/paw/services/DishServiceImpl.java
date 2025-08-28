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
import java.util.List;
import java.util.Optional;
@Service
public class DishServiceImpl implements DishService {

    private final DishDao dishDao;
    private final ImageService imageService;

    private final NeighborhoodService neighborhoodService;
    private final CategoryService categoryService;

    private final static Logger LOGGER = LoggerFactory.getLogger(DishServiceImpl.class);

    @Autowired
    public DishServiceImpl(DishDao dishDao, ImageService imageService,NeighborhoodService neighborhoodService,CategoryService categoryService) {
        this.dishDao = dishDao;
        this.imageService = imageService;
        this.neighborhoodService=neighborhoodService;
        this.categoryService=categoryService;
    }

    @Transactional(readOnly = false)
    @Override
    public Dish create(String name, Category category, String description, int stock, boolean status, Double price, Step step, MultipartFile image, Chef chef) throws IOException {
        LOGGER.atDebug().setMessage("Creating dish {}.").addArgument(name).log();
        int newFk = imageService.uploadImage(image);
        if(newFk > 0) {
            Dish dish = dishDao.create(name, category, description, stock, status, price, step, newFk, chef);
            return dish;
        }
        else{
            return null;
        }

    }

    @Transactional(readOnly = true)
    @Override
    public boolean isValid(Chef chef, int idDish, int cant){
        Optional<Dish> optional = getDishById(idDish);
        if(optional.isPresent()){
            Dish dish = optional.get();
            return dish.getChef().getId() == chef.getId() && dish.getStock() >= cant;
        }
        return false;
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> queryBuilder (int [] neighborhoods, int [] categories, User user, int page, int minPrice, int maxPrice, int order/*, int minRating*/){
        return dishDao.queryBuilder(neighborhoods, categories, user, page, minPrice, maxPrice, order/*, minRating*/);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> queryBuilder (int [] neighborhoods, int [] categories, User user, int page, int size, int minPrice, int maxPrice, int order/*, int minRating*/){
        return dishDao.queryBuilder(neighborhoods, categories, user, page, size, minPrice, maxPrice, order/*, minRating*/);
    }

    @Transactional (readOnly = true)
    @Override
    public long getTotalCount(int [] neighborhoods, int [] categories, User user, int minPrice, int maxPrice/*, int minRating*/) {
        return dishDao.getTotalCount(neighborhoods, categories, user, minPrice, maxPrice/*, minRating*/);
    }
    @Transactional (readOnly = false)
    @Override
    public void updateDish (int dishId,String name, Category category, String description, int stock, Double price, Step step, MultipartFile image) throws IOException {
        if(image.isEmpty()) {
            dishDao.updateDish(dishId, name, category, description, stock, price, step, -1);
        }else{
            int newFk = imageService.uploadImage(image);
            dishDao.updateDish(dishId, name, category, description, stock, price, step, newFk);
        }
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<Dish> getDishById(int dishId) {
        LOGGER.atDebug().setMessage("Getting dish with ID: {}.").addArgument(dishId).log();
        return dishDao.getDishById(dishId);
    }


    @Transactional (readOnly = true)
    @Override
    public List<Dish> getDishes(int[] categories, int[] neighborhoods, int page, User user,int min,int max,int order/*, int minRating*/) {
        LOGGER.atDebug().setMessage("Getting dishes by category {} and neighborhood {} and minPrice {} and maxPrice {} and order {}")
                .addArgument(categories)
                .addArgument(neighborhoods)
                .addArgument(min)
                .addArgument(max)
                .addArgument(order)
                .log();
        return dishDao.queryBuilder(neighborhoods,categories,user,page,min,max,order/*, minRating*/);
//        Category[] categories = null;
//        if(icategories != null) {
//            categories= new Category[icategories.length];
//            for (int i = 0; i < icategories.length; i++) {
//                categories[i] = categoryService.getCategory(icategories[i]).orElse(null);
//            }
//        }
//        Neighborhood [] neighborhoods = null;
//        if(ineighborhoods != null) {
//            neighborhoods = new Neighborhood[ineighborhoods.length];
//            for (int i = 0; i < ineighborhoods.length; i++) {
//                neighborhoods[i] = neighborhoodService.getNeighborhood(ineighborhoods[i]).orElse(null);
//            }
//        }
//        if(categories == null && neighborhoods == null){
//            if(user == null) {
//                return dishDao.getDishes(page);
//            }else {
//                return dishDao.getDishes(page,user);
//            }
//        }else if(categories == null){
//            if(user ==null) {
//                return dishDao.getDishByNeighborhood(neighborhoods, page);
//            }else{
//                return dishDao.getDishByNeighborhood(neighborhoods,page,user);
//            }
//        } else if(neighborhoods == null){
//            if(user == null) {
//                return dishDao.getDishByCategory(categories, page);
//            }else{
//                return dishDao.getDishByCategory(categories,page,user);
//            }
//        }
//        if(user == null) {
//            return dishDao.getDishByCategoryandNeighborhood(categories, neighborhoods, page);
//        }else{
//            return dishDao.getDishByCategoryandNeighborhood(categories,neighborhoods,page,user);
//        }
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> getTopDishes(int cant){
        return dishDao.getTopDishes(cant);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> searchDishesByName(String text) {
        String escapedText = text.replace("/", "\\/").replace("%", "\\%");
        LOGGER.atDebug().setMessage("Getting dishes with name: {}").addArgument(text).log();
        return dishDao.searchDishesByName(escapedText);
    }

    @Transactional (readOnly = false)
    @Override
    public void setAvailability(int dishId, boolean status) {
        LOGGER.atDebug().setMessage("Setting dish with ID: {} to status: {}")
                .addArgument(dishId)
                .addArgument(status)
                .log();
        dishDao.setAvailability(dishId, status);
    }

    @Transactional (readOnly = false)
    @Override
    public int increaseStock(int dishId, int stock) {
        LOGGER.atDebug().setMessage("Increasing stock to {} for dish with id {}")
                .addArgument(stock)
                .addArgument(dishId)
                .log();
        return dishDao.increaseStock(dishId, stock);
    }

    @Transactional (readOnly = false)
    @Override
    public int decreaseStock(int dishId, int stock) {
        LOGGER.atDebug().setMessage("Decreasing stock to {} for dish with id {}")
                .addArgument(stock)
                .addArgument(dishId)
                .log();
        return dishDao.decreaseStock(dishId, stock);
    }

    @Transactional (readOnly = false)
    @Override
    public void updateStock(int userId,int newStock,int dishId){
        LOGGER.atDebug().setMessage("Updating stock to {} for dish with id {}")
                .addArgument(newStock)
                .addArgument(dishId)
                .log();
        if(newStock<0){
            newStock = 0;
        }
        dishDao.updateStock(newStock,dishId);
    }

    @Transactional (readOnly = false)
    @Override
    public void deleteDish(int userId, int dishId) {
        LOGGER.atDebug().setMessage("Deleting dish with id {}")
                .addArgument(dishId)
                .log();
        dishDao.deleteDish(dishId);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> getDishByUser(User user,Category []category) {
        LOGGER.atDebug().setMessage("Getting dishes with category: {} from user with id: {}")
                .addArgument(category)
                .addArgument(user.getId())
                .log();
        if(category == null){
            return dishDao.getDishByUser(user);
        }
        return dishDao.getDishByUserAndCategories(user,category);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> searchDishesByNameAndChef(String text,Chef chef) {
        String escapedText = text.replace("/", "\\/").replace("%", "\\%");
        LOGGER.atDebug().setMessage("Getting dishes with name:{} from user with id: {}")
                .addArgument(text)
                .addArgument(chef.getId())
                .log();
        return dishDao.searchDishesByNameAndChef(escapedText,chef);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> getDishByUserWithoutStatus(User user){
        LOGGER.atDebug().setMessage("Getting dishes from user with id: {}")
                .addArgument(user.getId())
                .log();
        return dishDao.getDishByUserWithoutStatus(user);
    }

    @Transactional (readOnly = true)
    @Override
    public Menu getMenuByChef(Chef chef){
        return dishDao.getMenuByChef(chef);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(int[] category, int [] neighborhood, int currentPage, User user,int min,int max,int order/*, int minRating*/){
        return dishDao.nextPage(neighborhood,category,user,currentPage,min,max,order/*, minRating*/);
    }

    @Transactional (readOnly = true)
    @Override
    public Menu getMenuByChef(Chef chef, Category[] category){
        return dishDao.getMenuByChef(chef, category);
    }
}
