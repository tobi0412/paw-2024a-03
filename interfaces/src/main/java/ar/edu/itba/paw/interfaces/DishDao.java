package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;

import java.util.List;
import java.util.Optional;

public interface DishDao {

    Dish create(String name, Category category, String description, int stock, boolean status, Double price, Step step, int image, Chef chef);

    List<Dish> queryBuilder (int [] neighborhoods, int [] categories, User user, int page, int minPrice, int maxPrice, int order/*, int minRating*/);

    List<Dish> queryBuilder (int [] neighborhoods, int [] categories, User user, int page, int size, int minPrice, int maxPrice, int order/*, int minRating*/);

    long getTotalCount(int [] neighborhoods, int [] categories, User user, int minPrice, int maxPrice/*, int minRating*/);

    List<Dish> getTopDishes(int cant);

    Optional<Dish> getDishById(int dishId);

    List<Dish> getDishByUser(User user);

    Menu getMenuByChef(Chef chef);

    Menu getMenuByChef(Chef chef, Category[] category);

    List<Dish> searchDishesByName(String text);

    List<Dish> searchDishesByNameAndChef(String text,Chef chef);

    List<Dish> getDishByUserAndCategories(User user,Category[] category);

    void updateDish (int dishId,String name, Category category, String description, int stock, Double price, Step step, int image);

    void setAvailability(int dish, boolean status);

    int increaseStock(int dish, int stock);

    int decreaseStock(int dish, int stock);

    void updateStock(int newStock,int dish);

    List<Dish> getDishByUserWithoutStatus(User user);

    void deleteDish(int dish);

    boolean nextPage(int [] neighborhoods, int [] categories, User user, int page, int minPrice, int maxPrice, int order/*, int minRating*/);

//    List<Dish> getDishByNeighborhood(Neighborhood[] neighborhood,int page);
//
//    List<Dish> getDishByCategory(Category[] category, int page);
//
//    List<Dish> getDishByCategoryandNeighborhood(Category[] category, Neighborhood[] neighborhood, int page);
//
//    List<Dish> getDishByNeighborhood(Neighborhood[] neighborhood,int page, User user);
//
//    List<Dish> getDishByCategory(Category[] category, int page, User user);
//
//    List<Dish> getDishByCategoryandNeighborhood(Category[] category, Neighborhood[] neighborhood, int page, User user);



//    List<Dish> getDishByCategoryAndNeighborhoodAndPrice(Category[] category, Neighborhood[] neighborhood, Double minPrice, Double maxPrice,boolean asc, int page);
//
//    List<Dish> getDishByCategoryAndNeighborhoodAndPrice(Category[] category, Neighborhood[] neighborhood, Double minPrice, Double maxPrice,boolean asc, int page, User user);
//
//    List<Dish> getDishByPrice(Double minPrice, Double maxPrice,boolean asc, int page);
//
//    List<Dish> getDishByPrice(Double minPrice, Double maxPrice,boolean asc, int page, User user);
//
//    List<Dish> getDishByCategoryandPrice(Category[] category, Double minPrice, Double maxPrice,boolean asc, int page);
//
//    List<Dish> getDishByCategoryAndPrice(Category[] category, Double minPrice, Double maxPrice,boolean asc, int page, User user);
//
//    List<Dish> getDishByNeighborhoodandPrice(Neighborhood[] neighborhood, Double minPrice, Double maxPrice,boolean asc, int page);
//
//    List<Dish> getDishByNeighborhoodAndPrice(Neighborhood[] neighborhood, Double minPrice, Double maxPrice,boolean asc, int page, User user);



//    boolean nextPage(int page, int fkUser);
//    boolean nextPageByCategory(int[] category, int page, int fkUser);
//    boolean nextPageByNeighborhood(int[] neighborhood, int page, int fkUser);
//
//    boolean nextPageByCategoryAndNeighborhood(int[] category,int[] neighborhood, int page, int fkUser);

}
