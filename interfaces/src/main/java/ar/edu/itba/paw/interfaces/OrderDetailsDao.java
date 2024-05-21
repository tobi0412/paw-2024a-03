package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;

import java.util.List;

public interface OrderDetailsDao {
    OrderDetails create(Order order, Dish dish, int quantity);

    void create(Order order, Dish[] dish, int[] quantity);

    List<OrderDetails> getOrderDetails(int idOrder);


}
