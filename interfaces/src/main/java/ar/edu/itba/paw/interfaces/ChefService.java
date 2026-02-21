package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.results.ChefSearchResult;
import ar.edu.itba.paw.models.results.ChefWithDishCount;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface ChefService {

    Chef registerChef(User user, Neighborhood neighborhood, String address, MultipartFile image, String description,
            boolean cash, boolean transfer, String cbu) throws IOException;

    Chef registerChefComplete(User user, Neighborhood neighborhood, String address, MultipartFile image,
            String description, boolean cash, boolean transfer, String cbu) throws IOException;

    Chef registerChef(int userId, int neighborhoodId, String address, java.io.InputStream imageInputStream,
                      String description, boolean cash, boolean transfer, String cbu) throws IOException;

    List<Chef> getChefs(String searchText, int[] categories, int[] neighborhoods, User current, int page, int size,
            int orderBy, int minRating);

    Optional<Chef> findChefById(int id);

    Optional<ChefWithDishCount> findChefByIdWithDishCount(int chefId);

    boolean nextPage(int[] category, int[] neighborhood, int currentPage, int size, User user, int orderBy,
            int minRating);

    long getTotalCount(String searchText, int[] categories, int[] neighborhoods, User current, int minRating);

    Chef editChef(int id, String firstName, String lastName, String phone, String address, String description,
            int neighborhood, MultipartFile image, boolean cash, boolean transfer, String cbu) throws IOException;

    Chef editChef(int chefId, String firstName, String lastName, String phone, String address, String description,
            int neighborhoodId, java.io.InputStream imageInputStream, boolean cash, boolean transfer, String cbu) throws IOException;

    void rateChef(Chef chef, int rating, String comment, User user);

    ChefSearchResult searchChefs(List<Integer> neighborhoods, String searchText, int page, int size, String order, int minRating);
}
