package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.models.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public interface OrderService {
    Order create(User user, Chef chef, LocalDateTime date, int[] idDish, int[] cants);

    Order create(User user, Chef chef, LocalDateTime date, int[] idDish, int[] cants, PaymentMethod paymentMethod);

    Order create(User user, Chef chef, LocalDateTime date, int idDish, int cant);

    List<Order> getOrders(User user, int page, int size);

    List<Order> getOrdersWithDetails(User user, int page, int size);

    List<Order> getOrdersWithDetails(User user, OrderStatus status, int page, int size);

    long getTotalOrdersCount(User user, OrderStatus status);

    Order lastUnfinishedOrder(User user, Chef chef);

    int[] getCantSales(Chef chef);

    List<Order> getOrdersPendingConfByUser(User user);

    List<Order> getPaidOrdersByUser(User user);

    List<Order> getFinishedOrdersByUser(User user);

    List<Order> getOrdersFromChefByStatus(Chef chef, OrderStatus status, int page, int size);

    Order getOrderByIdWithDetail(int id);

    void finishOrder(int orderId, PaymentMethod paymentMethod, User user, String baseUrl, Locale locale);

    List<Order> getOrdersFromChefByStatusWithoutDetail(Chef chef, OrderStatus status, int page, int size);

    boolean nextPage(Chef chef, OrderStatus status, int page, int size);

    boolean nextPage(User user, int page);

    Order uploadPaymentReceipt(int orderId, MultipartFile image, String baseUrl, Locale locale) throws IOException;

    void rejectPayment(int orderId, String baseUrl, Locale locale);

    Optional<Order> getOrderById(int id);

    void updatePaymentStatus(int idOrder, OrderStatus newStatus, String baseUrl, Locale locale, boolean isChef);

    void setRated(Order order);

    List<Order> getCurrentOrders(User user, int page);

    boolean currentOrderNextPage(User user, int page);

    long getTotalSalesCount(Chef chef);

    long getTotalOrdersCount(User user);

    Optional<OrderStatus> getOrderStatusByValue(String status);

    Optional<OrderStatus> getOrderStatusByCode(int code);

    /**
     * Parsea un código de estado para filtrar órdenes.
     * Si el código es 0, retorna null (todos los estados).
     * Si el código no es 0, valida que sea un código válido y retorna el OrderStatus correspondiente.
     * @param statusCode Código del estado (0 para todos los estados, 1-6 para estados específicos)
     * @return OrderStatus correspondiente, o null si statusCode es 0 (todos los estados)
     * @throws IllegalArgumentException si el código no es 0 y no corresponde a un estado válido
     */
    OrderStatus parseOrderStatusFilter(int statusCode) throws IllegalArgumentException;

    Optional<PaymentMethod> getPaymentMethodByValue(String method);

    Optional<PaymentMethod> getPaymentMethodByCode(int code);

    List<OrderStatus> getAllOrderStatuses();

    List<PaymentMethod> getAllPaymentMethods();

}
