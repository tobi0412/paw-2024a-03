package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.results.ChefOrdersSearchResult;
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

    List<Order> getOrdersWithDetailsForUser(User authenticatedUser, Integer requestedUserId, OrderStatus status, int page, int size);

    long getTotalOrdersCount(User user, OrderStatus status);

    Order lastUnfinishedOrder(User user, Chef chef);

    int[] getCantSales(Chef chef);

    List<Order> getOrdersPendingConfByUser(User user);

    List<Order> getPaidOrdersByUser(User user);

    List<Order> getFinishedOrdersByUser(User user);

    List<Order> getOrdersFromChefByStatus(Chef chef, OrderStatus status, int page, int size);

    Order getOrderByIdWithDetail(int id);

    Order getOrderByIdWithDetailOrThrow(int id);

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

    OrderStatus parseOrderStatusFilter(int statusCode) throws IllegalArgumentException;

    /**
     * Patches an order with various operations: status update, payment actions, and rating.
     * 
     * @param orderId ID of the order to patch
     * @param status New status (can be null if not changing status)
     * @param paymentAction Payment action: must be a valid value from PaymentAction enum 
     *                      (UPLOAD_RECEIPT or REJECT_PAYMENT). Can be null.
     * @param paymentReceiptImageInputStream InputStream containing image data for receipt upload (can be null)
     * @param rating Rating value 1-5 (can be null)
     * @param comment Comment for rating (can be null)
     * @param baseUrl Base URL for email notifications
     * @param locale Locale for email notifications
     * @param currentUser The authenticated user performing the operation
     * @return The updated Order
     * @throws IOException if there's an error processing the image
     * @see ar.edu.itba.paw.models.PaymentAction
     */
    Order patchOrder(int orderId, String status, String paymentAction, 
                     java.io.InputStream paymentReceiptImageInputStream,
                     Integer rating, String comment, String baseUrl, java.util.Locale locale, 
                     User currentUser) throws IOException;

    Optional<PaymentMethod> getPaymentMethodByValue(String method);

    Optional<PaymentMethod> getPaymentMethodByCode(int code);

    List<OrderStatus> getAllOrderStatuses();

    List<PaymentMethod> getAllPaymentMethods();

    /**
     * Creates an order with all validations.
     * Validates chef exists, dishes exist, dishes belong to chef, and sufficient stock.
     * 
     * @param chefId ID of the chef
     * @param dishIds Array of dish IDs
     * @param quantities Array of quantities (must match dishIds length)
     * @param paymentMethod Payment method string (can be null or empty)
     * @param baseUrl Base URL for email notifications
     * @param locale Locale for email notifications
     * @param currentUser The authenticated user creating the order
     * @return The created Order
     */
    Order createOrder(int chefId, int[] dishIds, int[] quantities, String paymentMethod,
                      String baseUrl, java.util.Locale locale, User currentUser);

    /**
     * Searches orders for a chef filtered by status with pagination.
     * Uses nextPage to approximate total count (for performance reasons).
     * 
     * @param chef The authenticated chef (already validated by Spring Security)
     * @param statusCode Status code to filter orders (validated via parseOrderStatusFilter)
     * @param page Page number (1-based)
     * @param size Page size
     * @return ChefOrdersSearchResult with orders and approximated total count
     */
    ChefOrdersSearchResult searchChefOrders(Chef chef, int statusCode, int page, int size);

}
