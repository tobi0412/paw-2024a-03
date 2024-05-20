package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OrderDao {
    Order create(User user, Chef chef, Timestamp date);

    List<Order> getOrders(int userId);

//    String getCookName(int chef);

    List<Order> getOrdersByFkOrderPayment(int userId, OrderStatus orderStatus);

    Optional<Order> getOrderById(int id);

    void updatePaymentStatus (int idOrder, OrderStatus newStatus);

}
