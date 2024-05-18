package ar.edu.itba.paw.models;

import javax.persistence.*;

@Entity
@Table(name="order_detail")
@IdClass(OrderDetailsId.class)
public class OrderDetails {

    @Id
    @ManyToOne
    @JoinColumn(name = "id_order", nullable = false)
    private Order order;

    @Id
    @ManyToOne
    @JoinColumn(name = "id_dish", nullable = false)
    private Dish dish;

    @Column(nullable = false)
    private int quantity;

    @Transient
    private String dishName;

    @Transient
    private double dishPrice;

    public OrderDetails(Order order, Dish dish, int quantity, String dishName, double dishPrice) {
        this.order=order;
        this.dish=dish;
        this.quantity = quantity;
        this.dishName = dishName;
        this.dishPrice = dishPrice;

    }

    public OrderDetails() {
        // Just for hibernate
    }

    public Order getOrder() {
        return order;
    }

    public Dish getDish() {
        return dish;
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
