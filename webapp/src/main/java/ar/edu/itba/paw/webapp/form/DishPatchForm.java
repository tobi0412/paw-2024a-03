package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;

public class DishPatchForm {

    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    private Boolean available;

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


