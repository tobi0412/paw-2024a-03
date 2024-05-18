package ar.edu.itba.paw.models;

import javax.persistence.Embeddable;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import java.io.Serializable;

@Embeddable
public class OrderDetailsId implements Serializable {

    @ManyToOne
    private Order order;

    @ManyToOne
    private Dish dish;
}
