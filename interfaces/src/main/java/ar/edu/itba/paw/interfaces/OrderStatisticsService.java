package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.OrderStatus;

import java.util.Map;

/**
 * Service for handling order statistics
 */
public interface OrderStatisticsService {
    
    /**
     * Gets order counts by status for a chef
     * @param chef chef to get statistics for
     * @return Map with OrderStatus enum name (e.g., "PENDING_CONFIRMATION") as key and count as value
     */
    Map<String, Integer> getChefOrderCounts(Chef chef);
    
    /**
     * Gets order count for a user filtered by status
     * @param userId user ID
     * @param status order status (null for all orders)
     * @return total count of orders
     */
    long getOrderCountByStatus(int userId, OrderStatus status);
}




