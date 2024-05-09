package ar.edu.itba.paw.models;

public class OrderDetails {
    private int idOrder;
    private int idDish;
    private int quantity;

    private String dishName;
    private double dishPrice;

    public OrderDetails(int idOrder, int idDish, int quantity, String dishName, double dishPrice) {
        this.idOrder = idOrder;
        this.idDish = idDish;
        this.quantity = quantity;
        this.dishName = dishName;
        this.dishPrice = dishPrice;

    }

    public int getIdOrder() {
        return idOrder;
    }

    public int getIdDish() {
        return idDish;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDishName() {
        return dishName;
    }

    public double getDishPrice() {
        return dishPrice;
    }

    @Override
    public String toString() {
        return quantity + " " + dishName;
    }
}
