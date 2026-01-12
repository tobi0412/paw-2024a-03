package ar.edu.itba.paw.interfaces;

import java.util.List;

/**
 * Request object for searching dishes.
 * Encapsulates all search parameters and filters.
 */
public class DishSearchRequest {
    private int page;
    private int size;
    private List<Integer> neighborhoods;
    private List<Integer> categories;
    private Integer chefId;
    private String searchText;
    private String minPrice;
    private String maxPrice;
    private int orderBy;
    private boolean wantsAllDishes; // For chef panel: include disabled dishes
    
    public DishSearchRequest() {
    }
    
    public int getPage() {
        return page;
    }
    
    public void setPage(int page) {
        this.page = page;
    }
    
    public int getSize() {
        return size;
    }
    
    public void setSize(int size) {
        this.size = size;
    }
    
    public List<Integer> getNeighborhoods() {
        return neighborhoods;
    }
    
    public void setNeighborhoods(List<Integer> neighborhoods) {
        this.neighborhoods = neighborhoods;
    }
    
    public List<Integer> getCategories() {
        return categories;
    }
    
    public void setCategories(List<Integer> categories) {
        this.categories = categories;
    }
    
    public Integer getChefId() {
        return chefId;
    }
    
    public void setChefId(Integer chefId) {
        this.chefId = chefId;
    }
    
    public String getSearchText() {
        return searchText;
    }
    
    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }
    
    public String getMinPrice() {
        return minPrice;
    }
    
    public void setMinPrice(String minPrice) {
        this.minPrice = minPrice;
    }
    
    public String getMaxPrice() {
        return maxPrice;
    }
    
    public void setMaxPrice(String maxPrice) {
        this.maxPrice = maxPrice;
    }
    
    public int getOrderBy() {
        return orderBy;
    }
    
    public void setOrderBy(int orderBy) {
        this.orderBy = orderBy;
    }
    
    public boolean isWantsAllDishes() {
        return wantsAllDishes;
    }
    
    public void setWantsAllDishes(boolean wantsAllDishes) {
        this.wantsAllDishes = wantsAllDishes;
    }
    
    public boolean hasNeighborhoods() {
        return neighborhoods != null && !neighborhoods.isEmpty();
    }
    
    public boolean hasCategories() {
        return categories != null && !categories.isEmpty();
    }
    
    public boolean hasChefId() {
        return chefId != null;
    }
}

