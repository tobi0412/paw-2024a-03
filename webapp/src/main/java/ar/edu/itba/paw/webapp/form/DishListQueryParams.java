package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;
import java.util.List;

public class DishListQueryParams {
    
    @QueryParam("page")
    @DefaultValue("1")
    private int page;

    @QueryParam("size")
    @DefaultValue("16")
    private int size;

    @QueryParam("neighborhood")
    private List<Integer> neighborhood;

    @QueryParam("category")
    private List<Integer> category;

    @QueryParam("orderBy")
    @DefaultValue("DEFAULT")
    private String orderBy;

    @QueryParam("minPrice")
    @DefaultValue("0")
    private String minPrice;

    @QueryParam("maxPrice")
    @DefaultValue("0")
    private String maxPrice;

    @QueryParam("chefId")
    @Min(value = 1, message = "{validation.dishListQueryParams.chefId.min}")
    private Integer chefId;

    @QueryParam("search")
    private String searchText;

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

    public List<Integer> getNeighborhood() {
        return neighborhood;
    }

    public void setNeighborhood(List<Integer> neighborhood) {
        this.neighborhood = neighborhood;
    }

    public List<Integer> getCategory() {
        return category;
    }

    public void setCategory(List<Integer> category) {
        this.category = category;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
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
}

