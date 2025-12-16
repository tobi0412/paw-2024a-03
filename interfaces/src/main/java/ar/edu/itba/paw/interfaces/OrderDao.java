package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public interface OrderDao {
    Order create(User user, Chef chef, LocalDateTime date);

    List<Order> getOrders(User user, int page, int size);

    List<Order> getOrdersFromUserByFkOrderPayment(User user, OrderStatus orderStatus);

    List<Order> getOrdersFromUserByStatus(User user, OrderStatus status, int page, int size);

    long getTotalOrdersCountByStatus(User user, OrderStatus status);

    Optional<Order> getOrderById(int id);

    List <Order> getOrdersFromChefByStatus(Chef chef, OrderStatus status, int page, int size);

    List <Order> getCurrentOrders(User user, int page);

    boolean currentOrderNextPage(User user, int page);

    boolean nextPage (Chef chef, OrderStatus status, int page, int size);

    boolean nextPage (User user, int page);

    void updatePaymentStatus (int idOrder, OrderStatus newStatus);

    void finishOrder(int orderId, PaymentMethod paymentMethod ,String baseUrl, Locale locale);

    Order uploadPaymentReceipt(int orderId, int image);

    void rejectPayment(int orderId);

    void setRated(Order order);

    Order lastUnfinishedOrder(User user, Chef chef);

    int[] getCantSales(Chef chef);

    long getTotalSalesCount(Chef chef);

    long getTotalOrdersCount(User user);
}
