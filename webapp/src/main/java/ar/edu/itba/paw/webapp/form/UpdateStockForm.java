package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.PositiveOrZero;

public class UpdateStockForm {

    @PositiveOrZero
    private int stock;

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
