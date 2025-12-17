package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;

import java.util.Optional;

/**
 * Service for handling security and authorization logic
 */
public interface SecurityService {
    
    /**
     * Gets the currently authenticated user
     * @return Optional containing the authenticated user, or empty if not authenticated
     */
    Optional<User> getCurrentUser();
    
    /**
     * Gets the currently authenticated user as a Chef
     * @return Optional containing the authenticated chef, or empty if not authenticated or not a chef
     */
    Optional<Chef> getCurrentChef();
    
    /**
     * Checks if the current user can edit the specified user profile
     * @param userId ID of the user to edit
     * @return true if the current user can edit this profile, false otherwise
     */
    boolean canEditUser(int userId);
    
    /**
     * Checks if the current user can access chef dishes
     * @param chefId ID of the chef
     * @return true if the current user can access, false otherwise
     */
    boolean canAccessChefDishes(int chefId);
    
    /**
     * Checks if the current user (as chef) can update the specified order
     * @param orderId ID of the order
     * @return true if the current user can update, false otherwise
     */
    boolean canChefUpdateOrder(int orderId);
    
    /**
     * Gets the order and verifies if the current user can access it
     * @param orderId ID of the order
     * @return Optional containing the order if accessible, empty otherwise
     */
    Optional<Order> getOrderIfAccessible(int orderId);
}




