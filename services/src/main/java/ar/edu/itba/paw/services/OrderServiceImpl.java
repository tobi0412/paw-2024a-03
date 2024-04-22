package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.OrderDao;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.models.Order;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;

    public OrderServiceImpl(OrderDao orderDao) { this.orderDao = orderDao; }
    @Override
    public Order create(int id_order, int user, int chef, String status, Timestamp date, String payment) { return orderDao.create(id_order, user, chef, status, date, payment);}

    @Override
    public List<Order> getOrders(int user_id) { return orderDao.getOrders(user_id); }

    @Override
    public String getCookName(int chef) { return orderDao.getCookName(chef); }

    @Override
    public Timestamp getDate(int id_order) { return orderDao.getDate(id_order); }

    @Override
    public String getStatus(int id_order) { return orderDao.getStatus(id_order); }
}
