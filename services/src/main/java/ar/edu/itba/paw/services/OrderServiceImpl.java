package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;
    private final OrderDetailsService orderDetailsService;
    private final EmailService emailService;
    private final DishService dishService;
    private final ImageService imageService;
    private final static Logger LOGGER = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    public OrderServiceImpl(OrderDao orderDao, OrderDetailsService orderDetailsService,EmailService emailService,DishService dishService,ImageService imageService) {
        this.orderDao = orderDao;
        this.orderDetailsService = orderDetailsService;
        this.emailService=emailService;
        this.dishService =dishService;
        this.imageService = imageService;
    }


    @Transactional(readOnly = false)
    @Override
    public Order create(User user, Chef chef, LocalDateTime date, int[] idDish, int[] cants) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(user.getId())
                .addArgument(chef.getId())
                .addArgument(date)
                .log();

        Order order = orderDao.create(user, chef, date);
        orderDetailsService.create(order,idDish,cants);
        return order;
    }

    @Transactional(readOnly = false)
    @Override
    public Order create(User user, Chef chef, LocalDateTime date, int[] idDish, int[] cants, PaymentMethod paymentMethod) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(user.getId())
                .addArgument(chef.getId())
                .addArgument(date)
                .addArgument(paymentMethod)
                .log();

        Order order = orderDao.create(user, chef, date);
        order.setPaymentMethod(paymentMethod);
        orderDetailsService.create(order, idDish, cants);
        return order;
    }

    @Transactional (readOnly = false)
    @Override
    public Order create( User user, Chef chef, LocalDateTime date, int idDish, int cants) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(user)
                .addArgument(chef)
                .addArgument(date)
                .log();

        Order order = orderDao.create( user,chef, date);
        orderDetailsService.create(order,idDish,cants);
        return order;
    }

    @Transactional(readOnly = true)
    @Override
    public Order lastUnfinishedOrder(User user, Chef chef){
        return orderDao.lastUnfinishedOrder(user, chef);
    }

    @Transactional(readOnly = true)
    @Override
    public int[] getCantSales(Chef chef){
        return orderDao.getCantSales(chef);
    }

    private void sendOrderCreatedMail(Order order, String baseUrl, Locale locale){
        List<OrderDetails> list = orderDetailsService.getOrderDetails(order.getIdOrder());
        List<String> detailsList= new ArrayList<>();
        for(OrderDetails od : list){
            detailsList.add(od.toString());
        }
        Chef chef = order.getChef();
        User current = order.getUser();
        emailService.sendOrderEmail(chef.getEmail(), locale, chef, current, baseUrl,detailsList,order.getIdOrder(),order.getPaymentMethod());
    }

    @Transactional (readOnly = true)
    @Override
    public List<Order> getOrders(User user, int page, int size) {
        LOGGER.atDebug().setMessage("Getting orders for user: {}").addArgument(user).log();
        return orderDao.getOrders(user,page, size);
    }

    @Transactional(readOnly = false)
    @Override
    public Order uploadPaymentReceipt(int orderId, MultipartFile image, String baseUrl,Locale locale) throws IOException {
        int fk = imageService.uploadImage(image);
        orderDao.uploadPaymentReceipt(orderId,fk);
        List<OrderDetails> list = orderDetailsService.getOrderDetails(orderId);
        List<String> detailsList= new ArrayList<>();
        for(OrderDetails od : list){
            detailsList.add(od.toString());
        }
        Order order = this.getOrderById(orderId).orElse(null);
        emailService.sendChefBilledOrderEmail(order.getChef().getEmail(),locale,order.getChef(),order.getUser(),baseUrl,detailsList,orderId,order.getPaymentMethod());

        return order;
    }

    @Transactional(readOnly = false)
    @Override
    public void rejectPayment(int idOrder, String baseUrl,Locale locale){
        // Obtener el pedido antes de actualizar para verificar si ya tenía stock restado
        Order order = this.getOrderById(idOrder).orElse(null);
        if (order == null) {
            return;
        }
        
        OrderStatus oldStatus = order.getStatus();
        
        // Actualizar el estado
        orderDao.rejectPayment(idOrder);
        
        // Si el pedido ya estaba confirmado (estado posterior a PENDING_CONFIRMATION),
        // devolver el stock ya que se estaba esperando el comprobante
        if (oldStatus != OrderStatus.PENDING_CONFIRMATION) {
            List<OrderDetails> list = orderDetailsService.getOrderDetails(idOrder);
            for (OrderDetails od : list) {
                dishService.increaseStock(od.getDish().getId(), od.getQuantity());
            }
        }
        
        // Obtener los detalles para el email
        List<OrderDetails> list = orderDetailsService.getOrderDetails(idOrder);
        List<String> detailsList= new ArrayList<>();
        for(OrderDetails od : list){
            detailsList.add(od.toString());
        }
        
        // Obtener el pedido actualizado
        order = this.getOrderById(idOrder).orElse(null);
        if (order != null) {
            emailService.sendUserRejectedPaymentEmail(order.getUser().getEmail(),locale,order.getChef(),order.getUser(),baseUrl,detailsList,idOrder,order.getPaymentMethod());
        }
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage (User user, int page) {
        return orderDao.nextPage(user, page);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean currentOrderNextPage(User user, int page){
        return orderDao.currentOrderNextPage(user, page);
    }


    @Transactional (readOnly = true)
    @Override
    public List<Order> getOrdersPendingConfByUser(User user){
        LOGGER.atDebug().setMessage("Getting orders pending for confirmation for user with ID: {}").addArgument(user).log();
        return getDetails(orderDao.getOrdersFromUserByFkOrderPayment(user,OrderStatus.PENDING_CONFIRMATION));
    }
    @Transactional (readOnly = true)
    @Override
    public List<Order> getPaidOrdersByUser(User user){
        LOGGER.atDebug().setMessage("Getting paid orders for user with ID: {}").addArgument(user).log();
        return getDetails(orderDao.getOrdersFromUserByFkOrderPayment(user,OrderStatus.PAYMENT_MADE));
    }
    @Transactional (readOnly = true)
    @Override
    public List<Order> getFinishedOrdersByUser(User user){
        LOGGER.atDebug().setMessage("Getting finished orders for user with ID: {}").addArgument(user).log();
        return getDetails(orderDao.getOrdersFromUserByFkOrderPayment(user,OrderStatus.READY_FOR_PICKUP));
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersFromChefByStatus(Chef chef, OrderStatus status, int page, int size){
        return getDetails(orderDao.getOrdersFromChefByStatus(chef,status,page, size));
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersFromChefByStatusWithoutDetail(Chef chef, OrderStatus status, int page, int size){
        return orderDao.getOrdersFromChefByStatus(chef,status,page, size);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(Chef chef, OrderStatus status, int page, int size){
        return orderDao.nextPage(chef,status,page,size);
    }



    @Transactional (readOnly = true)
    @Override
    public Optional<Order> getOrderById(int id) {
        LOGGER.atDebug().setMessage("Getting order with ID: {}").addArgument(id).log();
        return orderDao.getOrderById(id);
    }

    @Transactional (readOnly = true)
    @Override
    public Order getOrderByIdWithDetail(int id) {
        LOGGER.atDebug().setMessage("Getting order with ID: {}").addArgument(id).log();
        Order or = orderDao.getOrderById(id).orElse(null);
        if(or == null){
            return or;
        }
        or.setDetails(orderDetailsService.getOrderDetails(or.getIdOrder()));
        return or;
    }

    @Transactional(readOnly = false)
    @Override
    public void finishOrder(int orderId, PaymentMethod paymentMethod, User user, String baseUrl, Locale locale) {
        Order order = getOrderById(orderId).orElse(null);
        if(order != null) {
            orderDao.finishOrder(orderId, paymentMethod, baseUrl, locale);
            orderDetailsService.updateStockWhenOrderIsFinished(orderId);
            sendOrderCreatedMail(order, baseUrl, locale);
        }
    }

    @Transactional (readOnly = false)
    @Override
    public void updatePaymentStatus(int idOrder, OrderStatus newStatus, String baseUrl,Locale locale, boolean isChef) {
        LOGGER.atDebug().setMessage("Updating payment status for order with ID: {}. New status: {}")
                .addArgument(idOrder)
                .addArgument(newStatus)
                .log();
        
        // Obtener el pedido antes de actualizar para conocer el estado anterior
        Order order = this.getOrderById(idOrder).orElse(null);
        if (order == null) {
            return;
        }
        
        OrderStatus oldStatus = order.getStatus();
        
        // Si se está aceptando el pedido (pasando de PENDING_CONFIRMATION a PENDING_PAYMENT o PAYMENT_MADE),
        // restar el stock de cada plato
        if (oldStatus == OrderStatus.PENDING_CONFIRMATION && 
            (newStatus == OrderStatus.PENDING_PAYMENT || newStatus == OrderStatus.PAYMENT_MADE)) {
            List<OrderDetails> list = orderDetailsService.getOrderDetails(idOrder);
            // Validar stock antes de disminuir
            for (OrderDetails od : list) {
                Dish dish = dishService.getDishById(od.getDish().getId()).orElse(null);
                if (dish == null || dish.getStock() < od.getQuantity()) {
                    LOGGER.atWarn().setMessage("Insufficient stock for dish ID: {}. Available: {}, Requested: {}. Order will not be accepted.")
                            .addArgument(od.getDish().getId())
                            .addArgument(dish != null ? dish.getStock() : 0)
                            .addArgument(od.getQuantity())
                            .log();
                    // No actualizar el estado del pedido si no hay stock suficiente
                    return;
                }
            }
            // Si todas las validaciones pasaron, disminuir el stock
            for (OrderDetails od : list) {
                int newStock = dishService.decreaseStock(od.getDish().getId(), od.getQuantity());
                // Si decreaseStock retorna -1, significa que falló (no había stock suficiente)
                if (newStock < 0) {
                    LOGGER.atError().setMessage("Failed to decrease stock for dish ID: {}. Reverting order status update.")
                            .addArgument(od.getDish().getId())
                            .log();
                    // Revertir los cambios de stock que ya se hicieron
                    for (OrderDetails odRevert : list) {
                        if (odRevert.getDish().getId() != od.getDish().getId()) {
                            dishService.increaseStock(odRevert.getDish().getId(), odRevert.getQuantity());
                        }
                    }
                    // No actualizar el estado del pedido
                    return;
                }
            }
        }
        
        // Actualizar el estado
        orderDao.updatePaymentStatus(idOrder, newStatus);
        
        // Si se rechaza o cancela, devolver el stock solo si el pedido ya estaba confirmado
        // (es decir, si el estado anterior era posterior a PENDING_CONFIRMATION)
        if (newStatus == OrderStatus.REJECTED && oldStatus != OrderStatus.PENDING_CONFIRMATION) {
            List<OrderDetails> list = orderDetailsService.getOrderDetails(idOrder);
            for (OrderDetails od : list) {
                dishService.increaseStock(od.getDish().getId(), od.getQuantity());
            }
        }

        // Actualizar la referencia del order después de cambiar el estado
        order = this.getOrderById(idOrder).orElse(null);
        
        if(order != null) {
            List<OrderDetails> list = orderDetailsService.getOrderDetails(order.getIdOrder());
            List<String> detailsList= new ArrayList<>();
            for(OrderDetails od : list){
                detailsList.add(od.toString());
            }
            Chef chef = order.getChef();
            User current = order.getUser();
            
            if(isChef){
                // Es chef y tengo q mandarle mail al usuario
                if(newStatus == OrderStatus.REJECTED){
                    emailService.sendUserCancelOrderEmail(current.getEmail(),locale,chef,current,baseUrl,detailsList,order.getIdOrder(),order.getPaymentMethod());

                }else if(newStatus == OrderStatus.PENDING_PAYMENT || newStatus == OrderStatus.PAYMENT_MADE){
                    // mail al usuario que la orden fue aceptada
                    emailService.sendUserAcceptOrderEmail(current.getEmail(),locale,chef,current,baseUrl,detailsList,order.getIdOrder(),order.getPaymentMethod());
                }else if(newStatus == OrderStatus.READY_FOR_PICKUP){
                    // mail al usuario que el pedido esta listo para retirar
                    emailService.sendUserDeliveredOrderEmail(current.getEmail(),locale,chef,current,baseUrl,detailsList,order.getIdOrder(),order.getPaymentMethod());
                }else if(newStatus == OrderStatus.DELIVERED){
                    // mail al usuario que el pago fue entregado
                    emailService.sendUserReadyOrderEmail(current.getEmail(),locale,chef,current,baseUrl,detailsList,order.getIdOrder(),order.getPaymentMethod());
                }
            }else{
                // Es usuario y tengo q mandarle mail al chef
                if(newStatus == OrderStatus.REJECTED){
                    // mail al chef que la orden fue cancelada
                    emailService.sendChefCancelOrderEmail(chef.getEmail(),locale,chef,current,baseUrl,detailsList,order.getIdOrder(),order.getPaymentMethod());
                } else if(newStatus == OrderStatus.PAYMENT_MADE){
                    // mail al chef que el pago fue subido
                    emailService.sendChefBilledOrderEmail(chef.getEmail(),locale,chef,current,baseUrl,detailsList,order.getIdOrder(),order.getPaymentMethod());
                }
            }

        }
    }

    @Transactional(readOnly = true)
    @Override
    public List <Order> getCurrentOrders(User user, int page){
        return orderDao.getCurrentOrders(user, page);
    }

    private List<Order> getDetails(List<Order> l){
        for (Order o : l){
            o.setDetails(orderDetailsService.getOrderDetails(o.getIdOrder()));
        }
        return l;
    }

    @Transactional (readOnly = false)
    @Override
    public void setRated(Order order){
        orderDao.setRated(order);
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalOrdersCount(User user){
        return orderDao.getTotalOrdersCount(user);
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalSalesCount(Chef chef){
        return orderDao.getTotalSalesCount(chef);
    }

    //    @Transactional (readOnly = true)
//    @Override
//    public List<Order> getOrdersPendingConfByChef(Chef chef){
//        LOGGER.atDebug().setMessage("Getting orders pending for confirmation for user with ID: {}").addArgument(chef).log();
//        return getDetails(orderDao.getOrdersFromChefByFkOrderPayment(chef,OrderStatus.PENDING_CONFIRMATION));
//    }
//    @Transactional (readOnly = true)
//    @Override
//    public List<Order> getPaidOrdersByChef(Chef chef){
//        LOGGER.atDebug().setMessage("Getting paid orders for user with ID: {}").addArgument(chef).log();
//        return getDetails(orderDao.getOrdersFromChefByFkOrderPayment(chef,OrderStatus.PAYMENT_MADE));
//    }
//
//    @Transactional (readOnly = true)
//    @Override
//    public List<Order> getOrdersPendingPaymentByChef(Chef chef){
//        LOGGER.atDebug().setMessage("Getting paid orders for user with ID: {}").addArgument(chef).log();
//        return getDetails(orderDao.getOrdersFromChefByFkOrderPayment(chef,OrderStatus.PENDING_PAYMENT));
//    }
//
//    @Transactional (readOnly = true)
//    @Override
//    public List<Order> getFinishedOrdersByChef(Chef chef){
//        LOGGER.atDebug().setMessage("Getting finished orders for user with ID: {}").addArgument(chef).log();
//        return getDetails(orderDao.getOrdersFromChefByFkOrderPayment(chef,OrderStatus.READY_FOR_PICKUP));
//    }
}
