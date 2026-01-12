package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface ChefService {

    Chef registerChef(User user, Neighborhood neighborhood, String address, MultipartFile image, String description,
            boolean cash, boolean transfer, String cbu) throws IOException;

    Chef registerChefComplete(User user, Neighborhood neighborhood, String address, MultipartFile image,
            String description, boolean cash, boolean transfer, String cbu) throws IOException;

    List<Chef> getChefs(String searchText, int[] categories, int[] neighborhoods, User current, int page, int size,
            int orderBy, int minRating);

    Optional<Chef> findChefById(int id);

    List<Chef> searchChefsByName(String text);

    List<Chef> getTopChefs(int cant);

    boolean nextPage(int[] category, int[] neighborhood, int currentPage, int size, User user, int orderBy,
            int minRating);

    long getTotalCount(String searchText, int[] categories, int[] neighborhoods, User current, int minRating);

    Chef editChef(int id, String firstName, String lastName, String phone, String address, String description,
            int neighborhood, MultipartFile image, boolean cash, boolean transfer, String cbu) throws IOException;

    void rateChef(Chef chef, int rating, String comment, User user);

    /**
     * Searches chefs with pagination and filters.
     * 
     * @param neighborhoods List of neighborhood IDs to filter by (can be null or empty)
     * @param searchText Text to search in chef names/descriptions (can be null)
     * @param page Page number (1-based)
     * @param size Page size
     * @param orderBy Ordering option (-2: default, etc.)
     * @param minRating Minimum rating filter
     * @return ChefSearchResult with chefs and total count
     */
    ChefSearchResult searchChefs(List<Integer> neighborhoods, String searchText, int page, int size, int orderBy, int minRating);
}
