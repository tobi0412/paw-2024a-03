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


    public OrderDetails(Order order, Dish dish, int quantity) {
        this.order=order;
        this.dish=dish;
        this.quantity = quantity;

    }

    public OrderDetails() {
        // Just for hibernate
    }

    public Order getOrder() {
        return order;
    }

    public String getDishName() {
        return dish.getName();
    }

    public Dish getDish() {
        return dish;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return quantity + " " + dish.getName();
    }
}
