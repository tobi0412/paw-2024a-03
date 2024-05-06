package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;

import java.util.List;

public interface CategoryService {

    List<Category> getCategories();

    List<Category> getCategoriesAndCant();

    List<Category> getCategoriesAndCant(int user);

    List<Category> getCategoriesAndCantFromChef(int fkChef);

    List<Category> getCategoriesFromChef (int fkChef);
}
