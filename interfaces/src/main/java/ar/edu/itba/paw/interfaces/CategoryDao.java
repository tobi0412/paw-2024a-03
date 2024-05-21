package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;

import java.util.List;

public interface CategoryDao {

    List<Category> getCategories();

    List<Category> getCategoriesAndCant();

    List<Category> getCategoriesAndCant(User user);

    List<Category> getCategoriesAndCantFromChef(Chef chef);

    List<Category> getCategoriesFromChef (Chef chef);
}
