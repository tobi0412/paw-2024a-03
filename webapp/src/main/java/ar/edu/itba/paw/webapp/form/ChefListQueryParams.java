package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;

import java.util.List;

public class ChefListQueryParams {
    
    @QueryParam("neighborhoods")
    private List<Integer> neighborhoods;
    
    @QueryParam("search")
    private String searchText;
    
    @QueryParam("page")
    @DefaultValue("1")
    @Min(value = 1, message = "{validation.chefListQueryParams.page.min}")
    private int page;
    
    @QueryParam("size")
    @DefaultValue("16")
    @Min(value = 1, message = "{validation.chefListQueryParams.size.min}")
    private int size;
    
    @QueryParam("order")
    @DefaultValue("RATING_DESC")
    private String order;
    
    @QueryParam("minRating")
    @DefaultValue("0")
    @Min(value = 0, message = "{validation.chefListQueryParams.minRating.min}")
    private int minRating;
    
    public List<Integer> getNeighborhoods() {
        return neighborhoods;
    }
    
    public void setNeighborhoods(List<Integer> neighborhoods) {
        this.neighborhoods = neighborhoods;
    }
    
    public String getSearchText() {
        return searchText;
    }
    
    public void setSearchText(String searchText) {
        this.searchText = searchText;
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
    
    public String getOrder() {
        return order;
    }
    
    public void setOrder(String order) {
        this.order = order;
    }
    
    public int getMinRating() {
        return minRating;
    }
    
    public void setMinRating(int minRating) {
        this.minRating = minRating;
    }
}

