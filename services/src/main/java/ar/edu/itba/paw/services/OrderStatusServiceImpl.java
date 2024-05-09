package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.OrderStatusDao;
import ar.edu.itba.paw.interfaces.OrderStatusService;
import ar.edu.itba.paw.models.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderStatusServiceImpl implements OrderStatusService {
    private final OrderStatusDao orderStatusDao;

    private final static Logger LOGGER = LoggerFactory.getLogger(OrderStatusServiceImpl.class);

    @Autowired
    public OrderStatusServiceImpl(OrderStatusDao orderStatusDao) { this.orderStatusDao = orderStatusDao; }

    @Transactional(readOnly = true)
    @Override
    public List<OrderStatus> getAllOrderStatus() {
        LOGGER.atDebug().setMessage("Getting all order`s status").log();
        return orderStatusDao.getAllOrderStatus();
    }

    @Transactional (readOnly = true)
    @Override
    public OrderStatus getOrderStatus(int code) {
        LOGGER.atDebug().setMessage("Getting order status for order: {}").addArgument(code).log();
        return orderStatusDao.getOrderStatus(code);
    }
}
