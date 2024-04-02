package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;

import java.util.List;
import java.util.Optional;

public interface DishService {
    public Dish create(String name, String category, String description, int stock, boolean status, Double price, String step, String mail, String phone);

     public List<Dish> getDishes();

    public Optional<Dish> getDishById(long dish_id);

    //todo ver bien el parametro de barrio
    public List<Dish> getDishByNeighbourhood();

    public List<Dish> getDishByCategory(String category);
}

