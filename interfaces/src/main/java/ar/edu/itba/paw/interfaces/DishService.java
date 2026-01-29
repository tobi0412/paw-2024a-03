package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.results.DishSearchResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DishService {
    Dish create(String name, Category category, String description, int stock, boolean status, Double price, Step step, MultipartFile image, Chef chef) throws IOException;

    Optional<Dish> getDishById(int dishId);

    List<Dish> getDishes(int[] category, int[] neighborhood, int page, User user,int min,int max,int order/*, int minRating*/);

    List<Dish> searchDishesByName(String text);

    Map<Integer, Integer> countDishesByChefs(List<Integer> chefIds);

   void updateDish (int dishId,String name, Category category, String description, int stock, Double price, Step step, MultipartFile image) throws IOException;

    void setAvailability(int dishId, boolean status);

    int increaseStock(int dishId, int stock);

    int decreaseStock(int dishId, int stock);

    void updateStock(int newStock,int dishId);

    List<Dish> getDishByUserWithoutStatus(User user);

    boolean nextPage(int[] category, int [] neighborhood, int currentPage, int size, User user,int min,int max,int order/*, int minRating*/);

    List<Dish> queryBuilder (int [] neighborhoods, int [] categories, User user, int page, int size, int minPrice, int maxPrice, int order, String searchText/*, int minRating*/);

    long getTotalCount(int [] neighborhoods, int [] categories, User user, int minPrice, int maxPrice, String searchText/*, int minRating*/);

    Optional<Step> getStepByCode(int code);

    List<Step> getAllSteps();

    DishSearchResult searchDishes(int page, int size, java.util.List<Integer> neighborhoods, 
                                   java.util.List<Integer> categories, Integer chefId, String searchText,
                                   String minPrice, String maxPrice, int orderBy, boolean wantsAllDishes,
                                   Chef currentChef);

   
    Dish createDish(String name,
                    Integer categoryId,
                    String description,
                    Integer stepCode,
                    Integer stock,
                    Double price,
                    java.io.InputStream imageInputStream,
                    Chef chef) throws IOException;

    
    Dish updateDish(int dishId,
                    String name,
                    Integer categoryId,
                    String description,
                    Integer stepCode,
                    Integer stock,
                    Double price,
                    Boolean available,
                    java.io.InputStream imageInputStream) throws IOException;

  
    Dish patchDish(int dishId, Integer stock, Boolean available);

}


