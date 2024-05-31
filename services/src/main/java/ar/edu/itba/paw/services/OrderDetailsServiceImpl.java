package ar.edu.itba.paw.services;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;
import ar.edu.itba.paw.interfaces.OrderDetailsDao;
import ar.edu.itba.paw.interfaces.OrderDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderDetailsServiceImpl implements OrderDetailsService {
    private final OrderDetailsDao orderDetailsDao;
    private final DishService dishService;

    private final static Logger LOGGER = LoggerFactory.getLogger(OrderDetailsServiceImpl.class);

    @Autowired
    public OrderDetailsServiceImpl(OrderDetailsDao orderDetailsDao, DishService dishService) {
        this.orderDetailsDao = orderDetailsDao;
        this.dishService = dishService;
    }

    @Transactional(readOnly = false)
    @Override
    public OrderDetails create(Order order, int idDish, int quantity) {
        LOGGER.atDebug().setMessage("Creating detail for order with ID: {}. Dish: {}, Quantity: {}")
                .addArgument(order.getIdOrder())
                .addArgument(idDish)
                .addArgument(quantity)
                .log();

//        int newStock=this.dishService.decreaseStock(idDish,quantity);
//        if(newStock<0){
//            dishService.increaseStock(idDish,quantity);
//            return null;
//        }
        return orderDetailsDao.create(order, dishService.getDishById(idDish).orElse(null), quantity);
    }

    @Transactional (readOnly = false)
    @Override
    public void create(Order order, int[] idDish, int[] quantity) {
        LOGGER.atDebug().setMessage("Creating details for order with ID: {}. Dishes: {}, Quantities: {}")
                .addArgument(order.getIdOrder())
                .addArgument(idDish)
                .addArgument(quantity)
                .log();

        Dish[] dishes = new Dish[quantity.length];
        for(int i=0;i<quantity.length;i++){
            dishes[i]=dishService.getDishById(idDish[i]).orElse(null);

//            int newStock=this.dishService.decreaseStock(idDish[i],quantity[i]);
//            if(newStock<0){
//                dishService.increaseStock(idDish[i],quantity[i]);
//            }

        }
        orderDetailsDao.create(order, dishes, quantity);
    }

    @Transactional(readOnly = false)
    @Override
    public void updateStockWhenOrderIsFinished(int order){
        List<OrderDetails> orderDetails = getOrderDetails(order);
        int newStock;
        for (OrderDetails od :orderDetails){
            newStock = dishService.decreaseStock(od.getDish().getId(),od.getQuantity());
            if(newStock<0){
                dishService.increaseStock(od.getDish().getId(),od.getQuantity());
                orderDetails.remove(od);
            }
        }
    }

    @Transactional (readOnly = true)
    @Override
    public List<OrderDetails> getOrderDetails(int idOrder) {
        LOGGER.atDebug().setMessage("Getting details for order with ID: {}").addArgument(idOrder).log();
        return orderDetailsDao.getOrderDetails(idOrder);
    }
}
