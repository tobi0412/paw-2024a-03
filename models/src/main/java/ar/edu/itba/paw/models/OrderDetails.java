package ar.edu.itba.paw.models;

public class OrderDetails {
    private int id_order;
    private int id_dish;
    private int quantity;

    private String dish_name;
    private double dish_price;

    public OrderDetails(int id_order, int id_dish, int quantity, String dish_name, double dish_price) {
        this.id_order = id_order;
        this.id_dish = id_dish;
        this.quantity = quantity;
        this.dish_name = dish_name;
        this.dish_price = dish_price;

    }

    public int getId_order() {
        return id_order;
    }

    public int getId_dish() {
        return id_dish;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDish_name() {
        return dish_name;
    }

    public double getDish_price() {
        return dish_price;
    }

    @Override
    public String toString() {
        return quantity + " " + dish_name ;
    }
}
