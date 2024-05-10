package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Menu;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface DishService {
    Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, MultipartFile image, int fkUser) throws IOException;

    Optional<Dish> getDishById(int dishId);

    List<Dish> getDishes(int[] category, int[] neighborhood, int page,int userId);
    List<Dish> searchDishesByName(String text);
    List<Dish> getDishByUser(int userId, int []category);
    Menu getMenuByChef(int chefId);
    Menu getMenuByChef(int chefId, int[] category);
    List<Dish> searchDishesByNameAndChef(String text,int idChef);
//    boolean nextPage(int currentPage);
    void updateDish (int dishId,String name, int category, String description, int stock, Double price, int step, MultipartFile image) throws IOException;
    void setAvailability(int dishId, boolean status);
    int increaseStock(int dishId, int stock);
    int decreaseStock(int dishId, int stock);
    int getCantDishByNeighborhood (int fk);
    int getCantDishByCategory (int fk);
    void updateStock(int userId,int newStock,int dishId);
    List<Dish> getDishByUserWithoutStatus(int fkUser);
    void deleteDish(int userId,int dishId);

    boolean nextPage(int[] category, int [] neighborhood, int currentPage,int fkUser);
}


