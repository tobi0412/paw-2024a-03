package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;

import java.util.List;
import java.util.Optional;

public interface DishService {
    Dish create(String name, String category, String description, int stock, boolean status, Double price, String step, String mail, String phone);

    List<Dish> getDishes();

    Optional<Dish> getDishById(long dish_id);

    //todo ver bien el parametro de barrio
    List<Dish> getDishByNeighbourhood(long[] fkBarrio);

    List<Dish> getDishByCategory(String category);
}

