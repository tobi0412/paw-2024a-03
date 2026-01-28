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

    /**
     * Registers a user as a chef with all validations.
     * Validates that user is not already a chef and that neighborhood exists.
     * 
     * @param userId ID of the user to register as chef
     * @param neighborhoodId Neighborhood ID
     * @param address Address
     * @param imageInputStream Image input stream (can be null)
     * @param description Description
     * @param cash Cash payment method available
     * @param transfer Transfer payment method available
     * @param cbu CBU for transfers
     * @return Created Chef
     * @throws IOException if there's an error processing the image
     */
    Chef registerChef(int userId, int neighborhoodId, String address, java.io.InputStream imageInputStream,
                      String description, boolean cash, boolean transfer, String cbu) throws IOException;

    List<Chef> getChefs(String searchText, int[] categories, int[] neighborhoods, User current, int page, int size,
            int orderBy, int minRating);

    Optional<Chef> findChefById(int id);

    /**
     * Gets a chef by ID with dish count.
     * 
     * @param chefId Chef ID
     * @return Optional containing the chef and dish count, or empty if not found
     */
    java.util.Optional<ChefWithDishCount> findChefByIdWithDishCount(int chefId);

    List<Chef> searchChefsByName(String text);

    List<Chef> getTopChefs(int cant);

    boolean nextPage(int[] category, int[] neighborhood, int currentPage, int size, User user, int orderBy,
            int minRating);

    long getTotalCount(String searchText, int[] categories, int[] neighborhoods, User current, int minRating);

    Chef editChef(int id, String firstName, String lastName, String phone, String address, String description,
            int neighborhood, MultipartFile image, boolean cash, boolean transfer, String cbu) throws IOException;

    /**
     * Edits an existing chef.
     * 
     * @param chefId Chef ID to edit
     * @param firstName First name
     * @param lastName Last name
     * @param phone Phone number
     * @param address Address
     * @param description Description
     * @param neighborhoodId Neighborhood ID
     * @param imageInputStream Image input stream (can be null)
     * @param cash Cash payment method available
     * @param transfer Transfer payment method available
     * @param cbu CBU for transfers
     * @return Updated Chef
     * @throws IOException if there's an error processing the image
     */
    Chef editChef(int chefId, String firstName, String lastName, String phone, String address, String description,
            int neighborhoodId, java.io.InputStream imageInputStream, boolean cash, boolean transfer, String cbu) throws IOException;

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
