package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;

public interface ChefDao {
    void registerChef(int idUser, int fkNeighborhood, String address, int fkImage, String description);
    List<Chef>getChefs();
    List<Chef>getChefsByCategory(int[] fkCat);
    List<Chef>getChefsByNeighborhood(int[] fkNeigh);
    List<Chef>getChefsByCategoryAndNeighborhood(int[] fkCat, int[] fkNeigh);
    Optional<Chef> findChefById(int id);
}

