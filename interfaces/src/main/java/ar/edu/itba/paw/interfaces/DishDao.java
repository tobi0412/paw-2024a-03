package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;

import java.util.List;
import java.util.Optional;

public interface DishDao {

    Dish create( String name, int category, String description, int stock, boolean status, Double price, int step,  int neighborhood, int image, int fk_user);

    void delete(int dish_id);
    List<Dish> getDishes(int page);

    Optional<Dish> getDishById(int dish_id);

    List<Dish> getDishByNeighborhood(int[] fkNeighborhood,int page);

    List<Dish> getDishByCategory(int[] category, int page);

    List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page);

    List<Dish> getDishByUser(int fk_user);

    void setAvailability(int dish_id, boolean status);

    int increaseStock(int dish_id, int stock);

    int decreaseStock(int dish_id, int stock);

    int getCantDishByNeighborhood (int fk);
    int getCantDishByCategory (int fk);
}
