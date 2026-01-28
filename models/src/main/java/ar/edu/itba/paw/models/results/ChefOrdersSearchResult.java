package ar.edu.itba.paw.models.results;

import ar.edu.itba.paw.models.Order;

import java.util.List;

public class ChefOrdersSearchResult {
    private final List<Order> orders;
    private final long totalCount;
    
    public ChefOrdersSearchResult(List<Order> orders, long totalCount) {
        this.orders = orders;
        this.totalCount = totalCount;
    }
    
    public List<Order> getOrders() {
        return orders;
    }
    
    public long getTotalCount() {
        return totalCount;
    }
}
