package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Positive;

public class OrderOneDishForm {

    @Positive
    private int cant;

    public int getCant() {
        return cant;
    }

    public void setCant(int cant) {
        this.cant = cant;
    }






}
