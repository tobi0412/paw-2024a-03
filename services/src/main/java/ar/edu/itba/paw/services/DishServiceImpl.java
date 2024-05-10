package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Menu;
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

    private final static Logger LOGGER = LoggerFactory.getLogger(DishServiceImpl.class);

    @Autowired
    public DishServiceImpl(DishDao dishDao, ImageService imageService) {
        this.dishDao = dishDao;
        this.imageService = imageService;
    }
    @Transactional(readOnly = false)
    @Override
    public Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, MultipartFile image, int fk_user) throws IOException {
        LOGGER.atDebug().setMessage("Creating dish {}.").addArgument(name).log();
        int fkImg = imageService.uploadImage(image);
        return dishDao.create(name, category, description, stock, status, price, step,  fkImg, fk_user);
    }
    @Transactional (readOnly = false)
    @Override
    public void updateDish (int dish_id,String name, int category, String description, int stock, Double price, int step, MultipartFile image) throws IOException {
        if(image.isEmpty()) {
            dishDao.updateDish(dish_id, name, category, description, stock, price, step, -1);
        }else{
            int newFk = imageService.uploadImage(image);
            dishDao.updateDish(dish_id, name, category, description, stock, price, step, newFk);
        }
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<Dish> getDishById(int dish_id) {
        LOGGER.atDebug().setMessage("Getting dish with ID: {}.").addArgument(dish_id).log();
        return dishDao.getDishById(dish_id);
    }


    @Transactional (readOnly = true)
    @Override
    public List<Dish> getDishes(int[] category, int[] neighborhood, int page,int userId) {
        LOGGER.atDebug().setMessage("Getting dishes by category {} and neighborhood {}")
                .addArgument(category)
                .addArgument(neighborhood)
                .log();
        if(category == null && neighborhood == null){
            if(userId == -1) {
                return dishDao.getDishes(page);
            }else {
                return dishDao.getDishes(page,userId);
            }
        }else if(category == null){
            if(userId == -1) {
                return dishDao.getDishByNeighborhood(neighborhood, page);
            }else{
                return dishDao.getDishByNeighborhood(neighborhood,page,userId);
            }
        } else if(neighborhood == null){
            if(userId == -1) {
                return dishDao.getDishByCategory(category, page);
            }else{
                return dishDao.getDishByCategory(category,page,userId);
            }
        }
        if(userId == -1) {
            return dishDao.getDishByCategoryandNeighborhood(category, neighborhood, page);
        }else{
            return dishDao.getDishByCategoryandNeighborhood(category,neighborhood,page,userId);
        }
    }



    @Transactional (readOnly = true)
    @Override
    public int getCantDishByNeighborhood(int fk) {
        LOGGER.atDebug().setMessage("Getting quantity of dishes by neighborhood {}").addArgument(fk).log();
        return dishDao.getCantDishByNeighborhood(fk);
    }

    @Transactional (readOnly = true)
    @Override
    public int getCantDishByCategory(int fk) {
        LOGGER.atDebug().setMessage("Getting quantity of dishes by category {}").addArgument(fk).log();
        return dishDao.getCantDishByCategory(fk);
    }


    @Transactional (readOnly = true)
    @Override
    public List<Dish> searchDishesByName(String text) {
        LOGGER.atDebug().setMessage("Getting dishes with name: {}").addArgument(text).log();
        return dishDao.searchDishesByName(text);
    }

    @Transactional (readOnly = false)
    @Override
    public void setAvailability(int dish_id, boolean status) {
        LOGGER.atDebug().setMessage("Setting dish with ID: {} to status: {}")
                .addArgument(dish_id)
                .addArgument(status)
                .log();
        dishDao.setAvailability(dish_id, status);
    }

    @Transactional (readOnly = false)
    @Override
    public int increaseStock(int dish_id, int stock) {
        LOGGER.atDebug().setMessage("Increasing stock to {} for dish with id {}")
                .addArgument(stock)
                .addArgument(dish_id)
                .log();
        return dishDao.increaseStock(dish_id, stock);
    }

    @Transactional (readOnly = false)
    @Override
    public int decreaseStock(int dish_id, int stock) {
        LOGGER.atDebug().setMessage("Decreasing stock to {} for dish with id {}")
                .addArgument(stock)
                .addArgument(dish_id)
                .log();
        return dishDao.decreaseStock(dish_id, stock);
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
        dishDao.updateStock(userId,newStock,dishId);
    }

    @Transactional (readOnly = false)
    @Override
    public void deleteDish(int userId, int dishId) {
        LOGGER.atDebug().setMessage("Deleting dish with id {}")
                .addArgument(dishId)
                .log();
        dishDao.deleteDish(userId,dishId);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> getDishByUser(int userId,int []category) {
        LOGGER.atDebug().setMessage("Getting dishes with category: {} from user with id: {}")
                .addArgument(category)
                .addArgument(userId)
                .log();
        if(category == null){
            return dishDao.getDishByUser(userId);
        }
        return dishDao.getDishByUserAndCategories(userId,category);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> searchDishesByNameAndChef(String text, int idChef) {
        LOGGER.atDebug().setMessage("Getting dishes with name:{} from user with id: {}")
                .addArgument(text)
                .addArgument(idChef)
                .log();
        return dishDao.searchDishesByNameAndChef(text,idChef);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Dish> getDishByUserWithoutStatus(int fk_user){
        LOGGER.atDebug().setMessage("Getting dishes from user with id: {}")
                .addArgument(fk_user)
                .log();
        return dishDao.getDishByUserWithoutStatus(fk_user);
    }

    @Transactional (readOnly = true)
    @Override
    public Menu getMenuByChef(int chefId){
        return dishDao.getMenuByChef(chefId);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(int[] category, int [] neighborhood, int currentPage, int fkUser){
        if(category !=null && neighborhood != null){
            return dishDao.nextPageByCategoryAndNeighborhood(category,neighborhood,currentPage,fkUser);
        }else if(category!= null){
            return dishDao.nextPageByCategory(category,currentPage,fkUser);
        }else if(neighborhood!= null){
            return dishDao.nextPageByNeighborhood(neighborhood,currentPage,fkUser);
        }
        return dishDao.nextPage(currentPage,fkUser);
    }

    @Transactional (readOnly = true)
    @Override
    public Menu getMenuByChef(int chefId, int[] category){
        return dishDao.getMenuByChef(chefId, category);
    }
}
