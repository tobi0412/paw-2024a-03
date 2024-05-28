package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OrderDao {
    Order create(User user, Chef chef, Timestamp date);

    List<Order> getOrders(User user);

    List<Order> getOrdersFromUserByFkOrderPayment(User user, OrderStatus orderStatus);

    List<Order> getOrdersFromChefByFkOrderPayment(Chef chef, OrderStatus orderStatus);

    Optional<Order> getOrderById(int id);

    void updatePaymentStatus (int idOrder, OrderStatus newStatus);

}
