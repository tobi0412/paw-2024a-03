package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class StockUpdateForm {
    @NotNull(message = "Stock value is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
}