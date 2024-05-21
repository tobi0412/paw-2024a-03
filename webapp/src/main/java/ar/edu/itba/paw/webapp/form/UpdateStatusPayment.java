package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.OrderStatus;

import javax.validation.constraints.PositiveOrZero;

public class UpdateStatusPayment {

    private OrderStatus newStatus;
    //NO ES DISH, ES ORDER
    private int idDish;

    public int getIdDish() {
        return idDish;
    }

    public void setIdDish(int idDish) {
        this.idDish = idDish;
    }

    public OrderStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(OrderStatus newStatus) {
        this.newStatus = newStatus;
    }
}
