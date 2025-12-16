package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.OrderStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class OrderStatisticsServiceImpl implements OrderStatisticsService {

    private final OrderService orderService;

    @Autowired
    public OrderStatisticsServiceImpl(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Integer, Integer> getChefOrderCounts(Chef chef) {
        int[] counts = orderService.getCantSales(chef);
        
        Map<Integer, Integer> countsMap = new HashMap<>();
        if (counts.length > 0) {
            // Map using real OrderStatus codes
            countsMap.put(OrderStatus.PENDING_CONFIRMATION.getCode(), counts.length > 0 ? counts[0] : 0);
            countsMap.put(OrderStatus.REJECTED.getCode(), counts.length > 1 ? counts[1] : 0);
            countsMap.put(OrderStatus.PENDING_PAYMENT.getCode(), counts.length > 2 ? counts[2] : 0);
            countsMap.put(OrderStatus.PAYMENT_MADE.getCode(), counts.length > 3 ? counts[3] : 0);
            countsMap.put(OrderStatus.READY_FOR_PICKUP.getCode(), counts.length > 4 ? counts[4] : 0);
            countsMap.put(OrderStatus.DELIVERED.getCode(), counts.length > 5 ? counts[5] : 0);
        } else {
            // Initialize all statuses with 0
            countsMap.put(OrderStatus.PENDING_CONFIRMATION.getCode(), 0);
            countsMap.put(OrderStatus.REJECTED.getCode(), 0);
            countsMap.put(OrderStatus.PENDING_PAYMENT.getCode(), 0);
            countsMap.put(OrderStatus.PAYMENT_MADE.getCode(), 0);
            countsMap.put(OrderStatus.READY_FOR_PICKUP.getCode(), 0);
            countsMap.put(OrderStatus.DELIVERED.getCode(), 0);
        }
        
        return countsMap;
    }

    @Override
    @Transactional(readOnly = true)
    public long getOrderCountByStatus(int userId, OrderStatus status) {
        // This will need to be implemented in OrderService
        // For now, we'll use the existing method
        // TODO: Add method to OrderService to get count by status
        return 0; // Placeholder - needs proper implementation
    }
}

