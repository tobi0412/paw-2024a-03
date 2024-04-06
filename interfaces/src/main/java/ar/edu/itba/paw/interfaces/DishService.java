package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;

import java.util.List;
import java.util.Optional;

public interface DishService {
    Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, String mail, String phone, int neighborhood, int image_cod);

    List<Dish> getDishes();

    Optional<Dish> getDishById(long dish_id);

    //todo ver bien el parametro de barrio
    List<Dish> getDishByNeighbourhood(long[] fkBarrio);

    List<Dish> getDishByCategory(long category);

    List<Dish> getDishByCategoryandNeighborhood(long category, long[] neighborhood);
}

