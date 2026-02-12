package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import ar.edu.itba.paw.models.OrderStatus;
import javax.validation.constraints.Pattern;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;

public class ChefOrdersQueryParams {

    @QueryParam("status")
    @DefaultValue("PENDING_CONFIRMATION")
    @Pattern(regexp = OrderStatus.VALIDATION_PATTERN, message = "{validation.chefOrdersQueryParams.status.pattern}")
    private String status;

    @QueryParam("page")
    @DefaultValue("1")
    private int page;

    @QueryParam("size")
    @DefaultValue("16")
    private int size;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
