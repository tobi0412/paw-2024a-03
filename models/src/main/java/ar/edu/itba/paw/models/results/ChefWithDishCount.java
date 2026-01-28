package ar.edu.itba.paw.models.results;

import ar.edu.itba.paw.models.Chef;

public class ChefWithDishCount {
    private final Chef chef;
    private final int dishCount;
    
    public ChefWithDishCount(Chef chef, int dishCount) {
        this.chef = chef;
        this.dishCount = dishCount;
    }
    
    public Chef getChef() {
        return chef;
    }
    
    public int getDishCount() {
        return dishCount;
    }
}
