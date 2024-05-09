package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface DishService {
    Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, MultipartFile image, int fk_user) throws IOException;
    List<Dish> getDishes(int page);
    List<Dish> getDishes(int page, int user);

    Optional<Dish> getDishById(int dish_id);

    List<Dish> getDishByNeighbourhood(int[] fkBarrio, int page);

    List<Dish> getDishByCategory(int category[], int page);
    List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page);

    List<Dish> getDishByNeighbourhood(int[] fkBarrio, int page, int user);

    List<Dish> getDishByCategory(int category[], int page, int user);

    List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page, int user);

    List<Dish> getDishByUser(int fk_user);
    List<Dish> searchDishesByName(String text);
    List<Dish> getDishByUserAndCategories(int userId,int []category);
    List<Dish> searchDishesByNameAndChef(String text,int idChef);
    void updateDish (int dish_id,String name, int category, String description, int stock, Double price, int step, int image);
    void setAvailability(int dish_id, boolean status);
    int increaseStock(int dish_id, int stock);
    int decreaseStock(int dish_id, int stock);
    int getCantDishByNeighborhood (int fk);
    int getCantDishByCategory (int fk);
    void updateStock(int userId,int newStock,int dishId);
    List<Dish> getDishByUserWithoutStatus(int fk_user);
    void deleteDish(int userId,int dishId);
}

