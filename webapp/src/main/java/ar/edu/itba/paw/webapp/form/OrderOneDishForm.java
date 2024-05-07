package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.PositiveOrZero;

public class OrderOneDishForm {

    @PositiveOrZero
    private int cant;
    private int idDish;

    public int getCant() {
        return cant;
    }

    public void setCant(int cant) {
        this.cant = cant;
    }

    public int getIdDish() {
        return idDish;
    }

    public void setIdDish(int idDish) {
        this.idDish = idDish;
    }




}
