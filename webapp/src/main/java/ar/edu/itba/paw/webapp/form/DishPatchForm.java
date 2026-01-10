package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Min;

public class DishPatchForm {

    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    private Boolean available;

    @AssertTrue(message = "At least one of 'stock' or 'available' must be provided")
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


