package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.models.Dish;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class DishServiceImpl implements DishService {

    private final DishDao dishDao;

    @Autowired
    public DishServiceImpl(DishDao dishDao) {
        this.dishDao = dishDao;
    }
    @Override
    public Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, String mail, String phone, int neighborhood, int image, int dni) {
        return dishDao.create(name, category, description, stock, status, price, step, mail, phone, neighborhood, image, dni);
    }

    @Override
    public List<Dish> getDishes(int page) {
        return dishDao.getDishes(page);
    }

    @Override
    public Optional<Dish> getDishById(int dish_id) {
        return dishDao.getDishById(dish_id);
    }

    @Override
    public List<Dish> getDishByNeighbourhood(int [] fkBarrio, int page) {
       return dishDao.getDishByNeighborhood(fkBarrio, page);
    }

    @Override
    public List<Dish> getDishByCategory(int[] category, int page) {
        return dishDao.getDishByCategory(category, page);
    }

    @Override
    public List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page) {
        return dishDao.getDishByCategoryandNeighborhood(category, neighborhood, page);
    }

    @Override
    public int getCantDishByNeighborhood(int fk) {
        return dishDao.getCantDishByNeighborhood(fk);
    }

    @Override
    public int getCantDishByCategory(int fk) {
        return dishDao.getCantDishByCategory(fk);
    }
}
