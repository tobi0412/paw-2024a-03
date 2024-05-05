package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.models.Dish;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class DishServiceImpl implements DishService {

    private final DishDao dishDao;

    @Autowired
    public DishServiceImpl(DishDao dishDao) {
        this.dishDao = dishDao;
    }
    @Override
    public Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, int image, int fk_user) {
        return dishDao.create(name, category, description, stock, status, price, step,  image, fk_user);
    }

    @Override
    public List<Dish> getDishes(int page) {
        return dishDao.getDishes(page);
    }

    @Override
    public List<Dish> getDishes(int page, int user){
        return dishDao.getDishes(page, user);
    }

    @Override
    public Optional<Dish> getDishById(int dish_id) {
        return dishDao.getDishById(dish_id);
    }

    @Override
    public List<Dish> getDishByNeighbourhood(int [] fkBarrio, int page, int user) {
       return dishDao.getDishByNeighborhood(fkBarrio, page, user);
    }

    @Override
    public List<Dish> getDishByCategory(int[] category, int page, int user) {
        return dishDao.getDishByCategory(category, page, user);
    }

    @Override
    public List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page, int user) {
        return dishDao.getDishByCategoryandNeighborhood(category, neighborhood, page, user);
    }

    @Override
    public int getCantDishByNeighborhood(int fk) {
        return dishDao.getCantDishByNeighborhood(fk);
    }

    @Override
    public int getCantDishByCategory(int fk) {
        return dishDao.getCantDishByCategory(fk);
    }

    @Override
    public List<Dish> getDishByUser(int fk_user) { return dishDao.getDishByUser(fk_user);}

    @Override
    public List<Dish> searchDishesByName(String text) {
        return dishDao.searchDishesByName(text);
    }

    @Override
    public void setAvailability(int dish_id, boolean status) { dishDao.setAvailability(dish_id, status);}

    @Override
    public int increaseStock(int dish_id, int stock) { return dishDao.increaseStock(dish_id, stock);}

    @Override
    public int decreaseStock(int dish_id, int stock) { return dishDao.decreaseStock(dish_id, stock);}

    @Override
    public void updateStock(int userId,int newStock,int dishId){
        dishDao.updateStock(userId,newStock,dishId);
    }

    @Override
    public void deleteDish(int userId, int dishId) {
        dishDao.deleteDish(userId,dishId);
    }

    @Override
    public List<Dish> getDishByUserAndCategories(int userId,int []category) {
        return dishDao.getDishByUserAndCategories(userId,category);
    }

    @Override
    public List<Dish> searchDishesByNameAndChef(String text, int idChef) {
        return dishDao.searchDishesByNameAndChef(text,idChef);
    }

    @Override
    public List<Dish> getDishByUserWithoutStatus(int fk_user){
        return dishDao.getDishByUserWithoutStatus(fk_user);
    }
}
