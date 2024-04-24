package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.OrderStatusDao;
import ar.edu.itba.paw.interfaces.OrderStatusService;
import ar.edu.itba.paw.models.OrderStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderStatusServiceImpl implements OrderStatusService {
    private final OrderStatusDao orderStatusDao;

    public OrderStatusServiceImpl(OrderStatusDao orderStatusDao) { this.orderStatusDao = orderStatusDao; }

    @Override
    public List<OrderStatus> getAllOrderStatus() { return orderStatusDao.getAllOrderStatus(); }

    @Override
    public OrderStatus getOrderStatus(int code) { return orderStatusDao.getOrderStatus(code); }
}
