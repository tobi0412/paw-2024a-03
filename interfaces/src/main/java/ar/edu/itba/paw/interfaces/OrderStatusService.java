package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.OrderStatus;

import java.util.List;

public interface OrderStatusService {
    List<OrderStatus> getAllOrderStatus();
    OrderStatus getOrderStatus(int code);
}
