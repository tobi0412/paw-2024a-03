package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Menu;

import java.util.List;
import java.util.Optional;

public interface DishDao {

    Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, int image, int fkUser);
    List<Dish> getDishes(int page);
    List<Dish> getDishes(int page, int user);

    Optional<Dish> getDishById(int dishId);

    List<Dish> getDishByNeighborhood(int[] fkNeighborhood,int page);

    List<Dish> getDishByCategory(int[] category, int page);

    List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page);
    List<Dish> getDishByNeighborhood(int[] fkNeighborhood,int page, int user);

    List<Dish> getDishByCategory(int[] category, int page, int user);

    List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page, int user);

    List<Dish> getDishByUser(int fkUser);
    Menu getMenuByChef(int chefId);
    Menu getMenuByChef(int chefId, int[] category);

    List<Dish> searchDishesByName(String text);
    List<Dish> searchDishesByNameAndChef(String text,int idChef);
    List<Dish> getDishByUserAndCategories(int userId,int []category);
//    boolean nextPage(int currentPage);
    void updateDish (int dishId,String name, int category, String description, int stock, Double price, int step, int image);
    void setAvailability(int dishId, boolean status);

    int increaseStock(int dishId, int stock);

    int decreaseStock(int dishId, int stock);

    int getCantDishByNeighborhood (int fk);
    int getCantDishByCategory (int fk);
    void updateStock(int userId,int newStock,int dishId);
    List<Dish> getDishByUserWithoutStatus(int fkUser);
    void deleteDish(int userId,int dishId);

    boolean nextPage(int page, int fkUser);
    boolean nextPageByCategory(int[] category, int page, int fkUser);
    boolean nextPageByNeighborhood(int[] neighborhood, int page, int fkUser);

    boolean nextPageByCategoryAndNeighborhood(int[] category,int[] neighborhood, int page, int fkUser);

}
