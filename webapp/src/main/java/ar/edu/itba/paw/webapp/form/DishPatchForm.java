package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Min;

public class DishPatchForm {

    @Min(value = 0, message = "{validation.dishPatchForm.stock.min}")
    private Integer stock;

    private Boolean available;

    @AssertTrue(message = "{validation.dishPatchForm.isAtLeastOneFieldProvided}")
    private boolean isAtLeastOneFieldProvided() {
        return stock != null || available != null;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
}


