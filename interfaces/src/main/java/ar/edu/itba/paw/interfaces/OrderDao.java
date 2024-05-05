package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OrderDao {
    Order create( int user, int chef, String status, Timestamp date, String payment);

    List<Order> getOrders(int user_id);

    String getCookName(int chef);

    Timestamp getDate(int id_order);

    String getStatus(int id_order);

    List<Order> getOrdersByFkOrderPayment(int user_id, int FkOrderPayment);

    Optional<Order> getOrderById(int id);

    void updatePaymentStatus (int id_order, int new_status);

}
