package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class OrderStatisticsServiceImpl implements OrderStatisticsService {

    private final OrderService orderService;
    private final UserService userService;

    @Autowired
    public OrderStatisticsServiceImpl(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> getChefOrderCounts(Chef chef) {
        if (chef == null) {
            throw new IllegalArgumentException("Chef cannot be null");
        }
        
        int[] counts = orderService.getCantSales(chef);
        
        // Handle null or empty array
        if (counts == null) {
            counts = new int[0];
        }
        
        Map<String, Integer> countsMap = new HashMap<>();
        
        // Always initialize all statuses, using counts array if available
        // Use enum names instead of codes to avoid magic numbers
        countsMap.put(OrderStatus.PENDING_CONFIRMATION.name(), counts.length > 0 ? counts[0] : 0);
        countsMap.put(OrderStatus.REJECTED.name(), counts.length > 1 ? counts[1] : 0);
        countsMap.put(OrderStatus.PENDING_PAYMENT.name(), counts.length > 2 ? counts[2] : 0);
        countsMap.put(OrderStatus.PAYMENT_MADE.name(), counts.length > 3 ? counts[3] : 0);
        countsMap.put(OrderStatus.READY_FOR_PICKUP.name(), counts.length > 4 ? counts[4] : 0);
        countsMap.put(OrderStatus.DELIVERED.name(), counts.length > 5 ? counts[5] : 0);
        
        return countsMap;
    }

    @Override
    @Transactional(readOnly = true)
    public long getOrderCountByStatus(int userId, OrderStatus status) {
        User user = userService.findByIdOrThrow(userId);
        return orderService.getTotalOrdersCount(user, status);
    }
}

