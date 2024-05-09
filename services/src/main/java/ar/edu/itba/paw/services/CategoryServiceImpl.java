package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CategoryDao;
import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.models.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryDao categoryDao;

    private final static Logger LOGGER = LoggerFactory.getLogger(CategoryServiceImpl.class);


    @Autowired
    public CategoryServiceImpl(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    @Transactional (readOnly = true)
    @Override
    public List<Category> getCategories() {
        LOGGER.atDebug().setMessage("Getting all categories").log();

        return categoryDao.getCategories();
    }

    @Transactional (readOnly = true)
    @Override
    public List<Category> getCategoriesAndCant(int user) {
        LOGGER.atDebug().setMessage("Getting categories and quantity not considering user: {}").addArgument(user).log();

        if(user == -1){
            return categoryDao.getCategoriesAndCant();
        }

        return categoryDao.getCategoriesAndCant(user);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Category> getCategoriesAndCantFromChef(int fkChef){
        LOGGER.atDebug().setMessage("Getting categories and quantity from chef: {}").addArgument(fkChef).log();
        return categoryDao.getCategoriesAndCantFromChef(fkChef);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Category> getCategoriesFromChef (int fkChef){
        LOGGER.atDebug().setMessage("Getting categories from chef: {}").addArgument(fkChef).log();

        return categoryDao.getCategoriesFromChef(fkChef);
    }
}
