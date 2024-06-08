package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CategoryDao;
import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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
    public List<Category> getCategoriesAndCant(User user) {
        LOGGER.atDebug().setMessage("Getting categories and quantity not considering user: {}").addArgument(user).log();

        if(user == null){
            return categoryDao.getCategoriesAndCant();
        }

        return categoryDao.getCategoriesAndCant(user);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Category> getCategoriesAndCantChef(User user) {
        LOGGER.atDebug().setMessage("Getting categories and quantity not considering user: {}").addArgument(user).log();

        if(user == null){
            return categoryDao.getCategoriesAndCantChef();
        }

        return categoryDao.getCategoriesAndCantChef(user);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Category> getCategoriesAndCantFromChef(Chef chef){
        LOGGER.atDebug().setMessage("Getting categories and quantity from chef: {}").addArgument(chef).log();
        return categoryDao.getCategoriesAndCantFromChef(chef);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Category> getCategoriesFromChef (Chef chef){
        LOGGER.atDebug().setMessage("Getting categories from chef: {}").addArgument(chef).log();

        return categoryDao.getCategoriesFromChef(chef);
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<Category> getCategory(int id){
        LOGGER.atDebug().setMessage("Getting category with id: {}").addArgument(id).log();

        return categoryDao.getCategory(id);
    }
}
