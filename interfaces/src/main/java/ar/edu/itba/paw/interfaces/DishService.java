package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;

import java.util.List;
import java.util.Optional;

public interface DishService {
    Dish create(String name, long category, String description, int stock, boolean status, Double price, int step, String mail, String phone, long neighborhood, int image_cod, int dni);

    List<Dish> getDishes(int page);

    Optional<Dish> getDishById(long dish_id);

    List<Dish> getDishByNeighbourhood(long[] fkBarrio, int page);

    List<Dish> getDishByCategory(long category, int page);

    List<Dish> getDishByCategoryandNeighborhood(long category, long[] neighborhood, int page);

    int getCantDishByNeighborhood (int fk);
    int getCantDishByCategory (int fk);
}

