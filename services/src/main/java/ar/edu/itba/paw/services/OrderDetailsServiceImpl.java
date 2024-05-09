package ar.edu.itba.paw.services;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.models.OrderDetails;
import ar.edu.itba.paw.interfaces.OrderDetailsDao;
import ar.edu.itba.paw.interfaces.OrderDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
    public OrderDetails create(int id_order, int id_dish, int quantity) {
        LOGGER.atDebug().setMessage("Creating detail for order with ID: {}. Dish: {}, Quantity: {}")
                .addArgument(id_order)
                .addArgument(id_dish)
                .addArgument(quantity)
                .log();

        int newStock=this.dishService.decreaseStock(id_dish,quantity);
        if(newStock<0){
            dishService.increaseStock(id_dish,quantity);
            return null;
        }
        return orderDetailsDao.create(id_order, id_dish, quantity);
    }

    @Transactional (readOnly = false)
    @Override
    public void create(int id_order, int[] id_dish, int[] quantity) {
        LOGGER.atDebug().setMessage("Creating details for order with ID: {}. Dishes: {}, Quantities: {}")
                .addArgument(id_order)
                .addArgument(id_dish)
                .addArgument(quantity)
                .log();

        orderDetailsDao.create(id_order, id_dish, quantity);
    }

    @Transactional (readOnly = true)
    @Override
    public List<OrderDetails> getOrderDetails(int id_order) {
        LOGGER.atDebug().setMessage("Getting details for order with ID: {}").addArgument(id_order).log();
        return orderDetailsDao.getOrderDetails(id_order);
    }
}
