package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;

public interface CategoryDao {

    List<Category> getCategories();

    List<Category> getCategoriesAndCant();

    List<Category> getCategoriesAndCantChef();

    List<Category> getCategoriesAndCant(User user);

    List<Category> getCategoriesAndCantChef(User user);

    List<Category> getCategoriesAndCantFromChef(Chef chef);

    List<Category> getCategoriesFromChef (Chef chef);

    Optional<Category> getCategory(int id);
}
