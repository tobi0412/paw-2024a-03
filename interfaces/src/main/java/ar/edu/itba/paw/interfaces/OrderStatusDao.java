package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.OrderStatus;

import java.util.List;

public interface OrderStatusDao {
    List<OrderStatus> getAllOrderStatus();
    OrderStatus getOrderStatus(int code);
}
