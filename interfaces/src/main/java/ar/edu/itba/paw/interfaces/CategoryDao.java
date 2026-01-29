package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;

public interface CategoryDao {

    List<Category> getCategories();

    List<Category> getCategoriesAndCant();

    List<Category> getCategoriesAndCant(User user);

    Optional<Category> getCategory(int id);
}
