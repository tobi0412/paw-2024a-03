package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;

import java.sql.Timestamp;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public interface OrderService {
    Order create(User user, Chef chef, Timestamp date, int[] idDish, int[] cants, String baseUrl, Locale locale);

    Order create(User user, Chef chef, Timestamp date, int idDish, int cant, String baseUrl, Locale locale);

    List<Order> getOrders(User user);

    List<Order> getOrdersPendingConf(User user);

    List<Order> getPaidOrders(User user);

    List<Order> getFinishedOrders(User user);

    Optional<Order> getOrderById(int id);

    void updatePaymentStatus (int idOrder, int newStatus, String baseUrl,Locale locale);
}
