package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;

public interface ChefService {

    void registerChef(int id_user, int fk_neighborhood, String address, int fk_image, String description);
    List<Chef> getChefs();
    Optional<Chef> findChefById(int id);
}
