package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;

import java.util.List;
import java.util.Optional;

public interface DishDao {

    Dish create( String name, int category, String description, int stock, boolean status, Double price, int step, String mail, String phone, int neighborhood, int image);

    List<Dish> getDishes();

    Optional<Dish> getDishById(long dish_id);

    List<Dish> getDishByNeighborhood(long[] fkNeighborhood);

    List<Dish> getDishByCategory(long category);

    List<Dish> getDishByCategoryandNeighborhood(long category, long[] neighborhood);

}
