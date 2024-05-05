package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CategoryDao;
import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.models.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryDao categoryDao;

    @Autowired
    public CategoryServiceImpl(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    @Override
    public List<Category> getCategories() {
        return categoryDao.getCategories();
    }

    @Override
    public List<Category> getCategoriesAndCant(int user) {
        return categoryDao.getCategoriesAndCant(user);
    }

    @Override
    public List<Category> getCategoriesAndCantFromChef(int fkChef){
        return categoryDao.getCategoriesAndCantFromChef(fkChef);
    }

    @Override
    public List<Category> getCategoriesFromChef (int fkChef){
        return categoryDao.getCategoriesFromChef(fkChef);
    }
}
