package ar.edu.itba.paw.webapp.form;

import javax.ws.rs.QueryParam;

public class OrderCountsQueryParams {
    
    @QueryParam("chef")
    private Integer chefId;

    public Integer getChefId() {
        return chefId;
    }

    public void setChefId(Integer chefId) {
        this.chefId = chefId;
    }
}

