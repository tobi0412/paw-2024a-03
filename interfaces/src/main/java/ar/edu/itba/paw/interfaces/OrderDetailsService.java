package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.OrderDetails;

import java.util.List;

public interface OrderDetailsService {
    OrderDetails create(int idOrder, int idDish, int quantity);
    void create(int idOrder, int[] idDish, int[] quantity);

    List<OrderDetails> getOrderDetails(int idOrder);
}
