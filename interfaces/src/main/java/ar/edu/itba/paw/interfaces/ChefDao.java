package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface ChefDao {
        Chef registerChef(User user, Neighborhood neighborhood, String address, int fkImage, String description,
                        boolean cash, boolean transfer, String cbu);

        Optional<Chef> findChefById(int idChef);

        List<Chef> getTopChefs(int cant);

        List<Chef> searchChefsByName(String text);

        List<Chef> queryBuilder(String searchText, int[] neighborhoods, int[] categories, User user, int page, int size,
                        int orderBy,
                        int minRating);

        boolean nextPage(int[] neighborhoods, int[] categories, User user, int page, int size, int orderBy,
                        int minRating);

        long getTotalCount(String searchText, int[] neighborhoods, int[] categories, User user, int minRating);

        Chef editChef(int id, String firstName, String lastName, String phone, String address, String description,
                        Neighborhood neighborhood, int image, boolean cash, boolean transfer, String cbu);

        void rateChef(Chef chef, int rating);
}
