package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.ws.rs.QueryParam;

public class OrderCountsQueryParams {
    
    @QueryParam("chef")
    @NotNull(message = "Parameter 'chef' is required")
    @Positive(message = "Chef ID must be positive")
    private Integer chefId;

    public Integer getChefId() {
        return chefId;
    }

    public void setChefId(Integer chefId) {
        this.chefId = chefId;
    }
}

