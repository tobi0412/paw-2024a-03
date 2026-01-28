package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.results.DishSearchResult;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface DishService {
    Dish create(String name, Category category, String description, int stock, boolean status, Double price, Step step, MultipartFile image, Chef chef) throws IOException;

    Optional<Dish> getDishById(int dishId);

    List<Dish> getDishes(int[] category, int[] neighborhood, int page, User user,int min,int max,int order/*, int minRating*/);

    List<Dish> searchDishesByName(String text);

    List<Dish> getDishByUser(User user,Category []category);

    /**
     * Counts active dishes for a list of chefs efficiently.
     * 
     * @param chefIds List of chef IDs to count dishes for
     * @return Map of chef ID to dish count
     */
    java.util.Map<Integer, Integer> countDishesByChefs(java.util.List<Integer> chefIds);

    Menu getMenuByChef(Chef chef);

    Menu getMenuByChef(Chef chef, Category[] category);

    List<Dish> searchDishesByNameAndChef(String text,Chef chef);

    void updateDish (int dishId,String name, Category category, String description, int stock, Double price, Step step, MultipartFile image) throws IOException;

    void setAvailability(int dishId, boolean status);

    int increaseStock(int dishId, int stock);

    int decreaseStock(int dishId, int stock);

    void updateStock(int newStock,int dishId);

    boolean isValid(Chef chef, int idDish, int cant);

    List<Dish> getDishByUserWithoutStatus(User user);

    void deleteDish(int userId,int dishId);

    boolean nextPage(int[] category, int [] neighborhood, int currentPage, int size, User user,int min,int max,int order/*, int minRating*/);

    List<Dish> getTopDishes(int cant);

    List<Dish> queryBuilder (int [] neighborhoods, int [] categories, User user, int page, int size, int minPrice, int maxPrice, int order, String searchText/*, int minRating*/);

    long getTotalCount(int [] neighborhoods, int [] categories, User user, int minPrice, int maxPrice, String searchText/*, int minRating*/);

    Optional<Step> getStepByCode(int code);

    List<Step> getAllSteps();

    DishSearchResult searchDishes(int page, int size, java.util.List<Integer> neighborhoods, 
                                   java.util.List<Integer> categories, Integer chefId, String searchText,
                                   String minPrice, String maxPrice, int orderBy, boolean wantsAllDishes,
                                   Chef currentChef);

   
    Dish createDish(@NotBlank(message = "{validation.dish.name.required}") String name,
                    @NotNull(message = "{validation.dish.category.required}") 
                    @Positive(message = "{validation.dish.category.positive}") Integer categoryId,
                    @NotBlank(message = "{validation.dish.description.required}") String description,
                    @NotNull(message = "{validation.dish.step.required}")
                    @Min(value = 1, message = "{validation.dish.step.range}")
                    @Max(value = 3, message = "{validation.dish.step.range}") Integer stepCode,
                    @NotNull(message = "{validation.dish.stock.required}")
                    @Min(value = 0, message = "{validation.dish.stock.min}") Integer stock,
                    @NotNull(message = "{validation.dish.price.required}")
                    @Positive(message = "{validation.dish.price.positive}") Double price,
                    java.io.InputStream imageInputStream,
                    @NotNull(message = "{validation.dish.chef.required}") Chef chef) throws IOException;

    
    Dish updateDish(int dishId,
                    @NotBlank(message = "{validation.dish.name.required}") String name,
                    @NotNull(message = "{validation.dish.category.required}")
                    @Positive(message = "{validation.dish.category.positive}") Integer categoryId,
                    @NotBlank(message = "{validation.dish.description.required}") String description,
                    @NotNull(message = "{validation.dish.step.required}")
                    @Min(value = 1, message = "{validation.dish.step.range}")
                    @Max(value = 3, message = "{validation.dish.step.range}") Integer stepCode,
                    @NotNull(message = "{validation.dish.stock.required}")
                    @Min(value = 0, message = "{validation.dish.stock.min}") Integer stock,
                    @NotNull(message = "{validation.dish.price.required}")
                    @Positive(message = "{validation.dish.price.positive}") Double price,
                    @NotNull(message = "{validation.dish.available.required}") Boolean available,
                    java.io.InputStream imageInputStream) throws IOException;

  
    Dish patchDish(int dishId, Integer stock, Boolean available);

}


