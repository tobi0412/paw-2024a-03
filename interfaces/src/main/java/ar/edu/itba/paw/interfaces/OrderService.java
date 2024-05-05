package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Order;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order create( int user, int chef, String status, Timestamp date, String payment);

    List<Order> getOrders(int user_id);

    String getCookName(int chef);

    Timestamp getDate(int id_order);

    String getStatus(int id_order);

    List<Order> getOrdersPendingConf(int user_id);
    List<Order> getPaidOrders(int user_id);
    List<Order> getFinishedOrders(int user_id);

    Optional<Order> getOrderById(int id);
    void updatePaymentStatus (int id_order, int new_status);
}
