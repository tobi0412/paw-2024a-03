package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;

import java.util.List;
import java.util.Optional;

public interface DishService {
    Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, String mail, String phone, int neighborhood, int image_cod, int dni);

    List<Dish> getDishes(int page);

    Optional<Dish> getDishById(int dish_id);

    List<Dish> getDishByNeighbourhood(int[] fkBarrio, int page);

    List<Dish> getDishByCategory(int category[], int page);

    List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page);

    int getCantDishByNeighborhood (int fk);
    int getCantDishByCategory (int fk);
}

