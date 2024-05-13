package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Order;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order create( int user, int chef, Timestamp date, String payment, int[] idDish, int[] cants,String baseUrl);
    Order create( int user, int chef, Timestamp date, String payment, int idDish, int cant,String baseUrl);
    List<Order> getOrders(int userId);
//    String getCookName(int chef);
    Timestamp getDate(int idOrder);
    String getStatus(int idOrder);
    List<Order> getOrdersPendingConf(int userId);
    List<Order> getPaidOrders(int userId);
    List<Order> getFinishedOrders(int userId);
    Optional<Order> getOrderById(int id);
    void updatePaymentStatus (int idOrder, int newStatus, String baseUrl);
}
