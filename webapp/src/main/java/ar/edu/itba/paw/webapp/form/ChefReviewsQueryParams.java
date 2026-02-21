package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;

public class ChefReviewsQueryParams {
    
    @QueryParam("orderBy")
    @DefaultValue("DEFAULT")
    private String orderBy;
    
    @QueryParam("page")
    @DefaultValue("1")
    @Min(value = 1, message = "{validation.chefReviewsQueryParams.page.min}")
    private int page;
    
    @QueryParam("size")
    @DefaultValue("10")
    @Min(value = 1, message = "{validation.chefReviewsQueryParams.size.min}")
    private int size;
    
    public String getOrderBy() {
        return orderBy;
    }
    
    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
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
}

