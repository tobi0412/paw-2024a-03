package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;

import java.util.List;
import java.util.Optional;

public interface DishDao {

    Dish create(String name, Category category, String description, int stock, boolean status, Double price, Step step,
            int image, Chef chef);

    List<Dish> queryBuilder(int[] neighborhoods, int[] categories, User user, int page, int size, int minPrice,
            int maxPrice, int order, String searchText/* , int minRating */);

    long getTotalCount(int[] neighborhoods, int[] categories, User user, int minPrice, int maxPrice,
            String searchText/* , int minRating */);

    List<Dish> getTopDishes(int cant);

    Optional<Dish> getDishById(int dishId);

    List<Dish> getDishByUser(User user);

    Menu getMenuByChef(Chef chef);

    Menu getMenuByChef(Chef chef, Category[] category);

    List<Dish> searchDishesByName(String text);

    List<Dish> searchDishesByNameAndChef(String text, Chef chef);

    List<Dish> getDishByUserAndCategories(User user, Category[] category);

    void updateDish(int dishId, String name, Category category, String description, int stock, Double price, Step step,
            int image);

    void setAvailability(int dish, boolean status);

    int increaseStock(int dish, int stock);

    int decreaseStock(int dish, int stock);

    void updateStock(int newStock, int dish);

    List<Dish> getDishByUserWithoutStatus(User user);

    /**
     * Counts dishes per chef for a list of chef IDs.
     * Returns a map where key is chef ID and value is the count of active dishes.
     * 
     * @param chefIds List of chef IDs to count dishes for
     * @return Map of chef ID to dish count
     */
    java.util.Map<Integer, Integer> countDishesByChefs(java.util.List<Integer> chefIds);

    void deleteDish(int dish);

    boolean nextPage(int[] neighborhoods, int[] categories, User user, int page, int size, int minPrice, int maxPrice,
            int order, String searchText/* , int minRating */);
}
