package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;

import java.util.List;

public interface OrderDetailsService {
    OrderDetails create(Order order, int idDish, int quantity);

    void create(Order order, int[] idDish, int[] quantity);

    List<OrderDetails> getOrderDetails(int idOrder);

    void updateStockWhenOrderIsFinished(int order);
}
