package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface ChefService {

    void registerChef(int idUser, int fkNeighborhood, String address, MultipartFile image, String description) throws IOException;
    List<Chef> getChefs();
    List<Chef>getChefsByCategory(int[] fkCat);
    List<Chef>getChefsByNeighborhood(int[] fkNeigh);
    List<Chef>getChefsByCategoryAndNeighborhood(int[] fkCat, int[] fkNeigh);
    Optional<Chef> findChefById(int id);
}
