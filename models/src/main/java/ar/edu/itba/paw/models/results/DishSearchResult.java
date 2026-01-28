package ar.edu.itba.paw.models.results;

import ar.edu.itba.paw.models.Dish;

import java.util.List;

/**
 * Result object for dish search operations.
 * Contains the list of dishes and total count for pagination.
 */
public class DishSearchResult {
    private final List<Dish> dishes;
    private final long totalCount;
    
    public DishSearchResult(List<Dish> dishes, long totalCount) {
        this.dishes = dishes;
        this.totalCount = totalCount;
    }
    
    public List<Dish> getDishes() {
        return dishes;
    }
    
    public long getTotalCount() {
        return totalCount;
    }
}
