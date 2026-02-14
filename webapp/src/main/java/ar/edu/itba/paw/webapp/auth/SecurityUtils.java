package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {


    public static String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof PawUserDetails) {
            return authentication.getName(); // Returns the email (username)
        }
        throw new SecurityException("No authenticated user found");
    }

    public static User getCurrentUser(UserService userService) {
        String email = getCurrentUserEmail();
        return userService.findByMail(email).orElse(null);
    }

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

    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof PawUserDetails;
    }
} 