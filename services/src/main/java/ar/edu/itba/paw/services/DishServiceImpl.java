package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.UserDao;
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
    public Dish create(String name, String category, String description, int stock, boolean status, Double price, String step, String mail, String phone) {
        return dishDao.create(name, category, description, stock, status, price, step, mail, phone);
    }

    @Override
    public List<Dish> getDishes() {
        return dishDao.getDishes();
    }

    @Override
    public Optional<Dish> getDishById(long dish_id) {
        return dishDao.getDishById(dish_id);
    }

    @Override
    public List<Dish> getDishByNeighbourhood(long [] fkBarrio) {
       return dishDao.getDishByNeighbourhood(fkBarrio);
    }

    @Override
    public List<Dish> getDishByCategory(String category) {
        return dishDao.getDishByCategory(category);
    }
}
