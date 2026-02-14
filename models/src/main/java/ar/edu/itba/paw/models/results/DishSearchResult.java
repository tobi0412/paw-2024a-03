package ar.edu.itba.paw.models.results;

import ar.edu.itba.paw.models.Dish;

import java.util.List;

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
