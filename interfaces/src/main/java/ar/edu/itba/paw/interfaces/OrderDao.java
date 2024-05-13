package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OrderDao {
    Order create( int user, int chef, Timestamp date, String payment);

    List<Order> getOrders(int userId);

//    String getCookName(int chef);

    Timestamp getDate(int idOrder);

    String getStatus(int idOrder);

    List<Order> getOrdersByFkOrderPayment(int userId, int FkOrderPayment);

    Optional<Order> getOrderById(int id);

    void updatePaymentStatus (int idOrder, int newStatus);

}
