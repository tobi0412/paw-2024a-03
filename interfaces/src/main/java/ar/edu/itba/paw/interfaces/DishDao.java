package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DishDao {

    Dish create(String name, Category category, String description, int stock, boolean status, Double price, Step step,
            int image, Chef chef);

    List<Dish> queryBuilder(int[] neighborhoods, int[] categories, User user, int page, int size, int minPrice,
            int maxPrice, int order, String searchText/* , int minRating */);

    long getTotalCount(int[] neighborhoods, int[] categories, User user, int minPrice, int maxPrice,
            String searchText);

    Optional<Dish> getDishById(int dishId);

    List<Dish> searchDishesByName(String text);

    void updateDish(int dishId, String name, Category category, String description, int stock, Double price, Step step,
            int image);

    void setAvailability(int dish, boolean status);

    int increaseStock(int dish, int stock);

    int decreaseStock(int dish, int stock);

    void updateStock(int newStock, int dish);

    List<Dish> getDishByUserWithoutStatus(User user);

    Map<Integer, Integer> countDishesByChefs(List<Integer> chefIds);

    /** Counts all dishes per chef (active, inactive, deleted). */
    Map<Integer, Integer> countAllDishesByChefs(List<Integer> chefIds);

    void deleteDish(int dish);

    boolean nextPage(int[] neighborhoods, int[] categories, User user, int page, int size, int minPrice, int maxPrice,
            int order, String searchText);
}
