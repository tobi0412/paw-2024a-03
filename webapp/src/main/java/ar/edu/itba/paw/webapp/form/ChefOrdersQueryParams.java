package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;

public class ChefOrdersQueryParams {
    
    @QueryParam("status")
    @DefaultValue("1")
    @Min(value = 1, message = "{validation.chefOrdersQueryParams.statusCode.min}")
    @Max(value = 6, message = "{validation.chefOrdersQueryParams.statusCode.max}")
    private Integer statusCode;

    @QueryParam("page")
    @DefaultValue("1")
    private int page;

    @QueryParam("size")
    @DefaultValue("16")
    private int size;

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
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

