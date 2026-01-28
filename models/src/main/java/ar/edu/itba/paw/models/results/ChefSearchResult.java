package ar.edu.itba.paw.models.results;

import ar.edu.itba.paw.models.Chef;

import java.util.List;
import java.util.Map;

public class ChefSearchResult {
    private final List<Chef> chefs;
    private final long totalCount;
    private final Map<Integer, Integer> dishCounts;
    
    public ChefSearchResult(List<Chef> chefs, long totalCount, Map<Integer, Integer> dishCounts) {
        this.chefs = chefs;
        this.totalCount = totalCount;
        this.dishCounts = dishCounts != null ? dishCounts : new java.util.HashMap<>();
    }
    
    public List<Chef> getChefs() {
        return chefs;
    }
    
    public long getTotalCount() {
        return totalCount;
    }
    
    public Map<Integer, Integer> getDishCounts() {
        return dishCounts;
    }
    
    public int getDishCount(int chefId) {
        return dishCounts.getOrDefault(chefId, 0);
    }
}
