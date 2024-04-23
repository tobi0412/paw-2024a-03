package ar.edu.itba.paw.services;
import ar.edu.itba.paw.models.OrderDetails;
import ar.edu.itba.paw.interfaces.OrderDetailsDao;
import ar.edu.itba.paw.interfaces.OrderDetailsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderDetailsServiceImpl implements OrderDetailsService {
    private final OrderDetailsDao orderDetailsDao;

    public OrderDetailsServiceImpl(OrderDetailsDao orderDetailsDao) { this.orderDetailsDao = orderDetailsDao; }

    public OrderDetails create(int id_order, int id_dish, int quantity) { return orderDetailsDao.create(id_order, id_dish, quantity); }

    public void create(int id_order, int[] id_dish, int[] quantity) { orderDetailsDao.create(id_order, id_dish, quantity); }

    public List<OrderDetails> getOrderDetails(int id_order) { return orderDetailsDao.getOrderDetails(id_order); }
}
