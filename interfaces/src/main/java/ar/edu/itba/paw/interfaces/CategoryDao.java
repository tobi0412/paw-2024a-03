package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao {

    List<Category> getCategories();

    Optional<Category> getCategory(int id);
}
