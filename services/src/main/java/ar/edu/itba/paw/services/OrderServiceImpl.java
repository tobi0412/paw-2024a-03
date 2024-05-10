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
    public Order create( int idUser, int idChef, Timestamp date, String payment, int[] idDish, int[] cants) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(idUser)
                .addArgument(idChef)
                .addArgument(date)
                .addArgument(payment)
                .log();

        Order order = orderDao.create( idUser, idChef, date, payment);
        orderDetailsService.create(order.getIdOrder(),idDish,cants);
        sendMail(idChef,idUser,order,1);

        return order;
    }
    @Transactional (readOnly = false)
    @Override
    public Order create( int idUser, int idChef, Timestamp date, String payment, int idDish, int cants) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(idUser)
                .addArgument(idChef)
                .addArgument(date)
                .addArgument(payment)
                .log();

        Order order = orderDao.create( idUser, idChef, date, payment);
        orderDetailsService.create(order.getIdOrder(),idDish,cants);
        sendMail(idChef,idUser,order,1);

        return order;
    }

    private void sendMail(int idChef, int idUser, Order order,int status){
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
    public void updatePaymentStatus(int idOrder, int newStatus) {
        LOGGER.atDebug().setMessage("Updating payment status for order with ID: {}. New status: {}")
                .addArgument(idOrder)
                .addArgument(newStatus)
                .log();
        Order order = this.getOrderById(idOrder).orElse(null);
        if(order != null) {
           /* User user = userService.findById(order.getUser()).orElse(null);
            Chef chef = chefService.findChefById(order.getChef()).orElse(null);
            // El mail esta en user.getEmail();
            if (newStatus == 2 && user !=null && chef != null) {
                // avisar x mail al chef y al user q el pedido fue cancelado
                // hay q avisarle a los dos xq ambos pueden cancelar el pedido
            } else if (newStatus == 3 && user !=null) {
                // avisar x mail al user q fue aceptado
            } else if(newStatus == 4 && chef != null) {
                // avisar x mail al chef q fue pago
            }else if (newStatus == 5 && user !=null) {
                // avisar x mail al user q el pedido esta listo para retirar

            }*/
            sendMail(order.getChef(),order.getUser(),order,newStatus);
        }
        orderDao.updatePaymentStatus(idOrder,newStatus);
    }

}
