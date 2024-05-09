package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.models.Dish;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
@Service
public class DishServiceImpl implements DishService {

    private final DishDao dishDao;
    private final ImageService imageService;

    private final static Logger LOGGER = LoggerFactory.getLogger(DishServiceImpl.class);

    @Autowired
    public DishServiceImpl(DishDao dishDao, ImageService imageService) {
        this.dishDao = dishDao;
        this.imageService = imageService;
    }

    @Override
    public Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, MultipartFile image, int fk_user) throws IOException {
        LOGGER.atDebug().setMessage("Creating dish {}.").addArgument(name).log();
        int fkImg = imageService.uploadImage(image);
        return dishDao.create(name, category, description, stock, status, price, step,  fkImg, fk_user);
    }

    @Override
    public List<Dish> getDishes(int page) {
        LOGGER.atDebug().setMessage("Getting dishes page: {}.").addArgument(page).log();
        return dishDao.getDishes(page);
    }

    @Override
    public void updateDish (int dish_id,String name, int category, String description, int stock, Double price, int step, int image){
        dishDao.updateDish(dish_id, name, category, description, stock, price, step, image);
    }
    @Override
    public List<Dish> getDishes(int page, int user){
        LOGGER.atDebug().setMessage("Getting dishes except for user: {}. Page: {}.")
                .addArgument(user)
                .addArgument(page).log();
        return dishDao.getDishes(page, user);
    }

    @Override
    public Optional<Dish> getDishById(int dish_id) {
        LOGGER.atDebug().setMessage("Getting dish with ID: {}.").addArgument(dish_id).log();
        return dishDao.getDishById(dish_id);
    }
    @Override
    public List<Dish> getDishByNeighbourhood(int [] fkBarrio, int page) {
        LOGGER.atDebug().setMessage("Getting dishes by neighborhood: {} ").addArgument(fkBarrio).log();
        return dishDao.getDishByNeighborhood(fkBarrio, page);
    }

    @Override
    public List<Dish> getDishByCategory(int[] category, int page) {
        LOGGER.atDebug().setMessage("Getting dishes by category: {} ").addArgument(category).log();
        return dishDao.getDishByCategory(category, page);
    }

    @Override
    public List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page) {
        LOGGER.atDebug().setMessage("Getting dishes by category {} and neighborhood {}")
                .addArgument(category)
                .addArgument(neighborhood)
                .log();
        return dishDao.getDishByCategoryandNeighborhood(category, neighborhood, page);
    }

    @Override
    public List<Dish> getDishByNeighbourhood(int [] fkBarrio, int page, int user) {
        LOGGER.atDebug().setMessage("Getting dishes by neighborhood: {} except the ones belonging to user: {}").addArgument(fkBarrio).addArgument(user).log();
       return dishDao.getDishByNeighborhood(fkBarrio, page, user);
    }

    @Override
    public List<Dish> getDishByCategory(int[] category, int page, int user) {
        LOGGER.atDebug().setMessage("Getting dishes by category: {} except the ones belonging to user: {}").addArgument(category).addArgument(user).log();
        return dishDao.getDishByCategory(category, page, user);
    }

    @Override
    public List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page, int user) {
        LOGGER.atDebug().setMessage("Getting dishes by category {} and neighborhood {} except the ones belonging to user: {}")
                .addArgument(category)
                .addArgument(neighborhood)
                .addArgument(user)
                .log();
        return dishDao.getDishByCategoryandNeighborhood(category, neighborhood, page, user);
    }

    @Override
    public int getCantDishByNeighborhood(int fk) {
        LOGGER.atDebug().setMessage("Getting quantity of dishes by neighborhood {}").addArgument(fk).log();
        return dishDao.getCantDishByNeighborhood(fk);
    }

    @Override
    public int getCantDishByCategory(int fk) {
        LOGGER.atDebug().setMessage("Getting quantity of dishes by category {}").addArgument(fk).log();
        return dishDao.getCantDishByCategory(fk);
    }

    @Override
    public List<Dish> getDishByUser(int fk_user) {
        LOGGER.atDebug().setMessage("Getting dishes by User: {}").addArgument(fk_user).log();
        return dishDao.getDishByUser(fk_user);
    }

    @Override
    public List<Dish> searchDishesByName(String text) {
        LOGGER.atDebug().setMessage("Getting dishes with name: {}").addArgument(text).log();
        return dishDao.searchDishesByName(text);
    }

    @Override
    public void setAvailability(int dish_id, boolean status) {
        LOGGER.atDebug().setMessage("Setting dish with ID: {} to status: {}")
                .addArgument(dish_id)
                .addArgument(status)
                .log();
        dishDao.setAvailability(dish_id, status);
    }

    @Override
    public int increaseStock(int dish_id, int stock) {
        LOGGER.atDebug().setMessage("Increasing stock to {} for dish with id {}")
                .addArgument(stock)
                .addArgument(dish_id)
                .log();
        return dishDao.increaseStock(dish_id, stock);
    }

    @Override
    public int decreaseStock(int dish_id, int stock) {
        LOGGER.atDebug().setMessage("Decreasing stock to {} for dish with id {}")
                .addArgument(stock)
                .addArgument(dish_id)
                .log();
        return dishDao.decreaseStock(dish_id, stock);
    }

    @Override
    public void updateStock(int userId,int newStock,int dishId){
        LOGGER.atDebug().setMessage("Updating stock to {} for dish with id {}")
                .addArgument(newStock)
                .addArgument(dishId)
                .log();
        dishDao.updateStock(userId,newStock,dishId);
    }

    @Override
    public void deleteDish(int userId, int dishId) {
        LOGGER.atDebug().setMessage("Deleting dish with id {}")
                .addArgument(dishId)
                .log();
        dishDao.deleteDish(userId,dishId);
    }

    @Override
    public List<Dish> getDishByUserAndCategories(int userId,int []category) {
        LOGGER.atDebug().setMessage("Getting dishes with category: {} from user with id: {}")
                .addArgument(category)
                .addArgument(userId)
                .log();
        return dishDao.getDishByUserAndCategories(userId,category);
    }

    @Override
    public List<Dish> searchDishesByNameAndChef(String text, int idChef) {
        LOGGER.atDebug().setMessage("Getting dishes with name:{} from user with id: {}")
                .addArgument(text)
                .addArgument(idChef)
                .log();
        return dishDao.searchDishesByNameAndChef(text,idChef);
    }

    @Override
    public List<Dish> getDishByUserWithoutStatus(int fk_user){
        LOGGER.atDebug().setMessage("Getting dishes from user with id: {}")
                .addArgument(fk_user)
                .log();
        return dishDao.getDishByUserWithoutStatus(fk_user);
    }
}
