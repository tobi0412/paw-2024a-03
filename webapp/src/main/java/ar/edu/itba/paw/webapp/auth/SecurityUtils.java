package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Utility class for getting authenticated user information from JWT tokens
 */
@Component
public class SecurityUtils {

    /**
     * Get the email of the currently authenticated user from the JWT token
     * @return The email of the authenticated user
     * @throws SecurityException if no user is authenticated
     */
    public static String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof PawUserDetails) {
            return authentication.getName(); // Returns the email (username)
        }
        throw new SecurityException("No authenticated user found");
    }

    /**
     * Get the currently authenticated user from the database
     * @param userService The UserService to fetch the user
     * @return The authenticated User object, or null if not found
     * @throws SecurityException if no user is authenticated
     */
    public static User getCurrentUser(UserService userService) {
        String email = getCurrentUserEmail();
        return userService.findByMail(email).orElse(null);
    }

    /**
     * Get the currently authenticated user as a Chef from the database
     * @param userService The UserService to fetch the user
     * @param chefService The ChefService to fetch the chef
     * @return The authenticated user as Chef, or null if not found
     * @throws SecurityException if no user is authenticated
     * @throws ClassCastException if the user is not a chef
     */
    public static Chef getCurrentChef(UserService userService, ChefService chefService) {
        User user = getCurrentUser(userService);
        if (user == null) {
            return null;
        }
        if (user.isIsChef()) {
            return chefService.findChefById(user.getId()).orElse(null);
        }
        throw new ClassCastException("Current user is not a chef");
    }

    /**
     * Check if there is an authenticated user
     * @return true if there is an authenticated user, false otherwise
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof PawUserDetails;
    }
} 