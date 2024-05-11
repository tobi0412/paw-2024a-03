package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;
    private final OrderDetailsService orderDetailsService;
    private final EmailService emailService;
    private final UserService userService;
    private final ChefService chefService;
    private final static Logger LOGGER = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    public OrderServiceImpl(OrderDao orderDao, OrderDetailsService orderDetailsService,EmailService emailService, UserService userService,ChefService chefService) {
        this.orderDao = orderDao;
        this.orderDetailsService = orderDetailsService;
        this.emailService=emailService;
        this.userService = userService;
        this.chefService = chefService;
    }

    @Transactional(readOnly = false)
    @Override
    public Order create( int idUser, int idChef, Timestamp date, String payment, int[] idDish, int[] cants, String baseUrl) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(idUser)
                .addArgument(idChef)
                .addArgument(date)
                .addArgument(payment)
                .log();

        Order order = orderDao.create( idUser, idChef, date, payment);
        orderDetailsService.create(order.getIdOrder(),idDish,cants);
        sendMail(idChef,idUser,order,1,baseUrl);

        return order;
    }
    @Transactional (readOnly = false)
    @Override
    public Order create( int idUser, int idChef, Timestamp date, String payment, int idDish, int cants, String baseUrl) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(idUser)
                .addArgument(idChef)
                .addArgument(date)
                .addArgument(payment)
                .log();

        Order order = orderDao.create( idUser, idChef, date, payment);
        orderDetailsService.create(order.getIdOrder(),idDish,cants);
        sendMail(idChef,idUser,order,1,baseUrl);

        return order;
    }

    private void sendMail(int idChef, int idUser, Order order,int status, String baseUrl){
        User chef = userService.findById(idChef).orElseThrow(()-> new UsernameNotFoundException("Chef not found"));
        User current = userService.findById(idUser).orElseThrow(()-> new UsernameNotFoundException("Chef not found"));

        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");

        List<OrderDetails> list = orderDetailsService.getOrderDetails(order.getIdOrder());
        List<String> stringlist= new ArrayList<>();
        for(OrderDetails od : list){
            stringlist.add(od.toString());
        }
        params.put("orderDetails", stringlist);
        params.put("chefName", chef.getName());
        params.put("userName", current.getName());
        params.put("mail", current.getEmail());
        params.put("phone", current.getPhoneNumber());
        params.put("baseUrl", baseUrl);
        params.put("orderId", order.getIdOrder());
        switch (status) {
            case 1 -> emailService.sendOrderEmail(chef.getEmail(), locale, params);
            case 2 -> {
                emailService.sendUserCancelOrderEmail(current.getEmail(), locale, params);
                emailService.sendChefCancelOrderEmail(chef.getEmail(), locale, params);
            }
            case 3 -> emailService.sendUserAcceptOrderEmail(current.getEmail(), locale, params);
            case 4 -> emailService.sendChefBilledOrderEmail(chef.getEmail(), locale, params);
            case 5 -> emailService.sendUserReadyOrderEmail(current.getEmail(), locale, params);
            default -> {
            }
        }

    }

    @Transactional (readOnly = true)
    @Override
    public List<Order> getOrders(int userId) {
        LOGGER.atDebug().setMessage("Getting orders for user: {}").addArgument(userId).log();
        return orderDao.getOrders(userId);
    }

    @Transactional (readOnly = true)
    @Override
    public String getCookName(int chef) {
        LOGGER.atDebug().setMessage("Getting chef name for ID: {}").addArgument(chef).log();

        return orderDao.getCookName(chef);
    }

    @Transactional (readOnly = true)
    @Override
    public Timestamp getDate(int idOrder) {
        LOGGER.atDebug().setMessage("Getting date for order with ID: {}").addArgument(idOrder).log();
        return orderDao.getDate(idOrder);
    }
    @Transactional (readOnly = true)
    @Override
    public String getStatus(int idOrder) {
        LOGGER.atDebug().setMessage("Getting status for order with ID: {}").addArgument(idOrder).log();
        return orderDao.getStatus(idOrder);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Order> getOrdersPendingConf(int userId){
        LOGGER.atDebug().setMessage("Getting orders pending for confirmation for user with ID: {}").addArgument(userId).log();
        return orderDao.getOrdersByFkOrderPayment(userId,1);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Order> getPaidOrders(int userId){
        LOGGER.atDebug().setMessage("Getting paid orders for user with ID: {}").addArgument(userId).log();
        return orderDao.getOrdersByFkOrderPayment(userId,4);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Order> getFinishedOrders(int userId){
        LOGGER.atDebug().setMessage("Getting finished orders for user with ID: {}").addArgument(userId).log();
        return orderDao.getOrdersByFkOrderPayment(userId,5);
    }
    @Transactional (readOnly = true)
    @Override
    public Optional<Order> getOrderById(int id) {
        LOGGER.atDebug().setMessage("Getting order with ID: {}").addArgument(id).log();
        return orderDao.getOrderById(id);
    }
    @Transactional (readOnly = false)
    @Override
    public void updatePaymentStatus(int idOrder, int newStatus, String baseUrl) {
        LOGGER.atDebug().setMessage("Updating payment status for order with ID: {}. New status: {}")
                .addArgument(idOrder)
                .addArgument(newStatus)
                .log();
        Order order = this.getOrderById(idOrder).orElse(null);
        if(order != null) {
            sendMail(order.getChef(),order.getUser(),order,newStatus,baseUrl);
        }
        orderDao.updatePaymentStatus(idOrder,newStatus);
    }


}
