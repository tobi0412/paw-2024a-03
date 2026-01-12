package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;

import java.util.List;

public class ChefSearchResult {
    private final List<Chef> chefs;
    private final long totalCount;
    
    public ChefSearchResult(List<Chef> chefs, long totalCount) {
        this.chefs = chefs;
        this.totalCount = totalCount;
    }
    
    public List<Chef> getChefs() {
        return chefs;
    }
    
    public long getTotalCount() {
        return totalCount;
    }
}

