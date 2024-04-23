package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.OrderDetails;

import java.util.List;

public interface OrderDetailsService {
    OrderDetails create(int id_order, int id_dish, int quantity);
    void create(int id_order, int[] id_dish, int[] quantity);

    List<OrderDetails> getOrderDetails(int id_order);
}
