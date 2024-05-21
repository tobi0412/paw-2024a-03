package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;

public interface ChefDao {
    Chef registerChef(User user, Neighborhood neighborhood, String address, int fkImage, String description);

    List<Chef>getChefs();

    List<Chef>getChefsByCategory(Category[] categories);

    List<Chef>getChefsByNeighborhood(Neighborhood[] neighborhoods);

    List<Chef>getChefsByCategoryAndNeighborhood(Category[] categories, Neighborhood[] neighborhoods);

    Optional<Chef> findChefById(int idChef);
}

