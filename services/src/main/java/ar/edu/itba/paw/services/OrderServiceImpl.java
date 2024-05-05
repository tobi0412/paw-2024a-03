package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.OrderDao;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.models.Order;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;

    public OrderServiceImpl(OrderDao orderDao) { this.orderDao = orderDao; }
    @Override
    public Order create( int user, int chef, String status, Timestamp date, String payment) { return orderDao.create( user, chef, status, date, payment);}

    @Override
    public List<Order> getOrders(int user_id) { return orderDao.getOrders(user_id); }

    @Override
    public String getCookName(int chef) { return orderDao.getCookName(chef); }

    @Override
    public Timestamp getDate(int id_order) { return orderDao.getDate(id_order); }

    @Override
    public String getStatus(int id_order) { return orderDao.getStatus(id_order); }

    @Override
    public List<Order> getOrdersPendingConf(int user_id){
        return orderDao.getOrdersByFkOrderPayment(user_id,1);
    }

    @Override
    public List<Order> getPaidOrders(int user_id){
        return orderDao.getOrdersByFkOrderPayment(user_id,4);
    }

    @Override
    public List<Order> getFinishedOrders(int user_id){
        return orderDao.getOrdersByFkOrderPayment(user_id,5);
    }

    @Override
    public Optional<Order> getOrderById(int id) {
        return orderDao.getOrderById(id);
    }

    @Override
    public void updatePaymentStatus(int id_order, int new_status) {
        orderDao.updatePaymentStatus(id_order,new_status);
    }

}
