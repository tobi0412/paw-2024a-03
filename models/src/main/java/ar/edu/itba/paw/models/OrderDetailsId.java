package ar.edu.itba.paw.models;

import javax.persistence.Embeddable;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import java.io.Serializable;
import java.util.Objects;


public class OrderDetailsId implements Serializable {

//    @ManyToOne
    private Order order;

//    @ManyToOne
    private Dish dish;

    public OrderDetailsId(Order order, Dish dish) {
        this.order = order;
        this.dish = dish;
    }

    public OrderDetailsId() {
        // Just for hibernate
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderDetailsId that)) return false;
        return Objects.equals(order, that.order) && Objects.equals(dish, that.dish);
    }

    @Override
    public int hashCode() {
        return Objects.hash(order, dish);
    }
}
