package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;

public interface ChefService {

    void registerChef(int id_user, int fk_neighborhood, String address, int fk_image, String description);
    List<Chef> getChefs();
    List<Chef>getChefsByCategory(int[] fk_cat);
    List<Chef>getChefsByNeighborhood(int[] fk_neigh);
    List<Chef>getChefsByCategoryAndNeighborhood(int[] fk_cat, int[] fk_neigh);
    Optional<Chef> findChefById(int id);
}
