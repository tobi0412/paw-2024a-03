package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.OrderDao;
import ar.edu.itba.paw.interfaces.OrderDetailsService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.models.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;
    private final OrderDetailsService orderDetailsService;

    private final static Logger LOGGER = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    public OrderServiceImpl(OrderDao orderDao, OrderDetailsService orderDetailsService) {
        this.orderDao = orderDao;
        this.orderDetailsService = orderDetailsService;
    }

    @Transactional(readOnly = false)
    @Override
    public Order create( int user, int chef, Timestamp date, String payment, int[] idDish, int[] cants) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(user)
                .addArgument(chef)
                .addArgument(date)
                .addArgument(payment)
                .log();
        Order order = orderDao.create( user, chef, date, payment);
        orderDetailsService.create(order.getIdOrder(),idDish,cants);
        return order;
    }
    @Transactional (readOnly = false)
    @Override
    public Order create( int user, int chef, Timestamp date, String payment, int idDish, int cants) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(user)
                .addArgument(chef)
                .addArgument(date)
                .addArgument(payment)
                .log();
        Order order = orderDao.create( user, chef, date, payment);
        orderDetailsService.create(order.getIdOrder(),idDish,cants);
        return order;
    }

    @Transactional (readOnly = true)
    @Override
    public List<Order> getOrders(int user_id) {
        LOGGER.atDebug().setMessage("Getting orders for user: {}").addArgument(user_id).log();
        return orderDao.getOrders(user_id);
    }

    @Transactional (readOnly = true)
    @Override
    public String getCookName(int chef) {
        LOGGER.atDebug().setMessage("Getting chef name for ID: {}").addArgument(chef).log();

        return orderDao.getCookName(chef);
    }

    @Transactional (readOnly = true)
    @Override
    public Timestamp getDate(int id_order) {
        LOGGER.atDebug().setMessage("Getting date for order with ID: {}").addArgument(id_order).log();
        return orderDao.getDate(id_order);
    }
    @Transactional (readOnly = true)
    @Override
    public String getStatus(int id_order) {
        LOGGER.atDebug().setMessage("Getting status for order with ID: {}").addArgument(id_order).log();
        return orderDao.getStatus(id_order);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Order> getOrdersPendingConf(int user_id){
        LOGGER.atDebug().setMessage("Getting orders pending for confirmation for user with ID: {}").addArgument(user_id).log();
        return orderDao.getOrdersByFkOrderPayment(user_id,1);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Order> getPaidOrders(int user_id){
        LOGGER.atDebug().setMessage("Getting paid orders for user with ID: {}").addArgument(user_id).log();
        return orderDao.getOrdersByFkOrderPayment(user_id,4);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Order> getFinishedOrders(int user_id){
        LOGGER.atDebug().setMessage("Getting finished orders for user with ID: {}").addArgument(user_id).log();
        return orderDao.getOrdersByFkOrderPayment(user_id,5);
    }
    @Transactional (readOnly = true)
    @Override
    public Optional<Order> getOrderById(int id) {
        LOGGER.atDebug().setMessage("Getting order with ID: {}").addArgument(id).log();
        return orderDao.getOrderById(id);
    }
    @Transactional (readOnly = false)
    @Override
    public void updatePaymentStatus(int id_order, int new_status) {
        LOGGER.atDebug().setMessage("Updating payment status for order with ID: {}. New status: {}")
                .addArgument(id_order)
                .addArgument(new_status)
                .log();
        orderDao.updatePaymentStatus(id_order,new_status);
    }

}
