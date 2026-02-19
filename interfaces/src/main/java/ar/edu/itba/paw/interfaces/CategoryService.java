package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {

    Optional<Category> getCategory(int id);

    List<Category> getCategories();

}
