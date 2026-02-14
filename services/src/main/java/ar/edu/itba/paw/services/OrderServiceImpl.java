package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.interfaces.exceptions.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.results.ChefOrdersSearchResult;
import ar.edu.itba.paw.services.util.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;
    private final OrderDetailsService orderDetailsService;
    private final EmailService emailService;
    private final DishService dishService;
    private final ImageService imageService;
    private final ReviewService reviewService;
    private final ChefService chefService;
    private final PaginationService paginationService;
    private final SecurityService securityService;
    private final OrderService orderService;
    private final static Logger LOGGER = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    public OrderServiceImpl(OrderDao orderDao, OrderDetailsService orderDetailsService, EmailService emailService,
            DishService dishService, ImageService imageService, ReviewService reviewService, ChefService chefService,
            PaginationService paginationService, SecurityService securityService, @Lazy OrderService orderService) {
        this.orderDao = orderDao;
        this.orderDetailsService = orderDetailsService;
        this.emailService = emailService;
        this.dishService = dishService;
        this.imageService = imageService;
        this.reviewService = reviewService;
        this.chefService = chefService;
        this.paginationService = paginationService;
        this.securityService = securityService;
        this.orderService = orderService;
    }

    @Transactional(readOnly = false)
    @Override
    public Order create(User user, Chef chef, LocalDateTime date, int[] idDish, int[] cants) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(user.getId())
                .addArgument(chef.getId())
                .addArgument(date)
                .log();

        Order order = orderDao.create(user, chef, date);
        orderDetailsService.create(order, idDish, cants);
        return order;
    }

    @Transactional(readOnly = false)
    @Override
    public Order create(User user, Chef chef, LocalDateTime date, int[] idDish, int[] cants,
            PaymentMethod paymentMethod) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(user.getId())
                .addArgument(chef.getId())
                .addArgument(date)
                .addArgument(paymentMethod)
                .log();

        Order order = orderDao.create(user, chef, date);
        order.setPaymentMethod(paymentMethod);
        orderDetailsService.create(order, idDish, cants);
        return order;
    }

    @Transactional(readOnly = false)
    @Override
    public Order create(User user, Chef chef, LocalDateTime date, int idDish, int cants) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DATE: {}. PAYMENT: {}")
                .addArgument(user)
                .addArgument(chef)
                .addArgument(date)
                .log();

        Order order = orderDao.create(user, chef, date);
        orderDetailsService.create(order, idDish, cants);
        return order;
    }

    @Transactional(readOnly = true)
    @Override
    public int[] getCantSales() {
        Chef chef = securityService.getCurrentChef().orElseThrow(
                () -> new IllegalStateException("Chef should be authenticated at this point"));
        return orderDao.getCantSales(chef);
    }

    private void sendOrderCreatedMail(Order order, String baseUrl, Locale locale) {
        List<OrderDetails> list = orderDetailsService.getOrderDetails(order.getIdOrder());
        List<String> detailsList = new ArrayList<>();
        for (OrderDetails od : list) {
            detailsList.add(od.toString());
        }
        Chef chef = order.getChef();
        User current = order.getUser();
        emailService.sendOrderEmail(chef.getEmail(), locale, chef, current, baseUrl, detailsList, order.getIdOrder(),
                order.getPaymentMethod());
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrders(User user, int page, int size) {
        LOGGER.atDebug().setMessage("Getting orders for user: {}").addArgument(user).log();
        return orderDao.getOrders(user, page, size);
    }

    @Transactional(readOnly = false)
    @Override
    public Order uploadPaymentReceipt(int orderId, MultipartFile image, String baseUrl, Locale locale)
            throws IOException {
        int fk = imageService.uploadImage(image);
        orderDao.uploadPaymentReceipt(orderId, fk);
        List<OrderDetails> list = orderDetailsService.getOrderDetails(orderId);
        List<String> detailsList = new ArrayList<>();
        for (OrderDetails od : list) {
            detailsList.add(od.toString());
        }
        Order order = this.getOrderById(orderId).orElse(null);
        emailService.sendChefBilledOrderEmail(order.getChef().getEmail(), locale, order.getChef(), order.getUser(),
                baseUrl, detailsList, orderId, order.getPaymentMethod());
        return this.getOrderByIdWithDetail(orderId);
    }

    @Transactional(readOnly = false)
    @Override
    public void rejectPayment(int idOrder, String baseUrl, Locale locale) {
        Order order = this.getOrderById(idOrder).orElse(null);
        if (order == null) {
            return;
        }

        OrderStatus oldStatus = order.getStatus();

        orderDao.rejectPayment(idOrder);

        if (oldStatus != OrderStatus.PENDING_CONFIRMATION) {
            List<OrderDetails> list = orderDetailsService.getOrderDetails(idOrder);
            for (OrderDetails od : list) {
                dishService.increaseStock(od.getDish().getId(), od.getQuantity());
            }
        }

        List<OrderDetails> list = orderDetailsService.getOrderDetails(idOrder);
        List<String> detailsList = new ArrayList<>();
        for (OrderDetails od : list) {
            detailsList.add(od.toString());
        }

        order = this.getOrderById(idOrder).orElse(null);
        if (order != null) {
            emailService.sendUserRejectedPaymentEmail(order.getUser().getEmail(), locale, order.getChef(),
                    order.getUser(), baseUrl, detailsList, idOrder, order.getPaymentMethod());
        }
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(User user, int page) {
        return orderDao.nextPage(user, page);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersFromChefByStatus(Chef chef, OrderStatus status, int page, int size) {
        return getDetails(orderDao.getOrdersFromChefByStatus(chef, status, page, size));
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(Chef chef, OrderStatus status, int page, int size) {
        return orderDao.nextPage(chef, status, page, size);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Order> getOrderById(int id) {
        LOGGER.atDebug().setMessage("Getting order with ID: {}").addArgument(id).log();
        return orderDao.getOrderById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Order getOrderByIdWithDetail(int id) {
        LOGGER.atDebug().setMessage("Getting order with ID: {}").addArgument(id).log();
        Order or = orderDao.getOrderById(id).orElse(null);
        if (or == null) {
            return or;
        }
        or.setDetails(orderDetailsService.getOrderDetails(or.getIdOrder()));
        return or;
    }

    @Transactional(readOnly = true)
    @Override
    public Order getOrderByIdWithDetailOrThrow(int id) {
        Order order = getOrderByIdWithDetail(id);
        if (order == null) {
            throw new OrderNotFoundException(id);
        }
        return order;
    }

    @Transactional(readOnly = false)
    @Override
    public void finishOrder(int orderId, PaymentMethod paymentMethod, User user, String baseUrl, Locale locale) {
        Order order = getOrderById(orderId).orElse(null);
        if (order != null) {
            orderDao.finishOrder(orderId, paymentMethod, baseUrl, locale);
            orderDetailsService.updateStockWhenOrderIsFinished(orderId);
            sendOrderCreatedMail(order, baseUrl, locale);
        }
    }

    @Transactional(readOnly = false)
    @Override
    public void updatePaymentStatus(int idOrder, OrderStatus newStatus, String baseUrl, Locale locale, boolean isChef) {
        LOGGER.atDebug().setMessage("Updating payment status for order with ID: {}. New status: {}")
                .addArgument(idOrder)
                .addArgument(newStatus)
                .log();

        Order order = this.getOrderById(idOrder).orElse(null);
        if (order == null) {
            return;
        }

        OrderStatus oldStatus = order.getStatus();

        if (oldStatus == OrderStatus.PENDING_CONFIRMATION && newStatus == OrderStatus.PENDING_PAYMENT) {
            if (order.getPaymentMethod() != null && order.getPaymentMethod() == PaymentMethod.CASH) {
                newStatus = OrderStatus.PAYMENT_MADE;
            }
        }

        orderDao.updatePaymentStatus(idOrder, newStatus);

        if (newStatus == OrderStatus.REJECTED) {
            List<OrderDetails> list = orderDetailsService.getOrderDetails(idOrder);
            for (OrderDetails od : list) {
                dishService.increaseStock(od.getDish().getId(), od.getQuantity());
            }
        }

        order = this.getOrderById(idOrder).orElse(null);

        if (order != null) {
            List<OrderDetails> list = orderDetailsService.getOrderDetails(order.getIdOrder());
            List<String> detailsList = new ArrayList<>();
            for (OrderDetails od : list) {
                detailsList.add(od.toString());
            }
            Chef chef = order.getChef();
            User current = order.getUser();

            if (isChef) {
                if (newStatus == OrderStatus.REJECTED) {
                    emailService.sendUserCancelOrderEmail(current.getEmail(), locale, chef, current, baseUrl,
                            detailsList, order.getIdOrder(), order.getPaymentMethod());

                } else if (newStatus == OrderStatus.PENDING_PAYMENT || newStatus == OrderStatus.PAYMENT_MADE) {
                    emailService.sendUserAcceptOrderEmail(current.getEmail(), locale, chef, current, baseUrl,
                            detailsList, order.getIdOrder(), order.getPaymentMethod());
                } else if (newStatus == OrderStatus.READY_FOR_PICKUP) {
                    emailService.sendUserReadyOrderEmail(current.getEmail(), locale, chef, current, baseUrl,
                            detailsList, order.getIdOrder(), order.getPaymentMethod());
                } else if (newStatus == OrderStatus.DELIVERED) {
                    emailService.sendUserDeliveredOrderEmail(current.getEmail(), locale, chef, current, baseUrl,
                            detailsList, order.getIdOrder(), order.getPaymentMethod());
                }
            } else {
                if (newStatus == OrderStatus.REJECTED) {
                    emailService.sendChefCancelOrderEmail(chef.getEmail(), locale, chef, current, baseUrl, detailsList,
                            order.getIdOrder(), order.getPaymentMethod());
                } else if (newStatus == OrderStatus.PAYMENT_MADE) {
                    emailService.sendChefBilledOrderEmail(chef.getEmail(), locale, chef, current, baseUrl, detailsList,
                            order.getIdOrder(), order.getPaymentMethod());
                }
            }

        }
    }

    private List<Order> getDetails(List<Order> l) {
        for (Order o : l) {
            o.setDetails(orderDetailsService.getOrderDetails(o.getIdOrder()));
        }
        return l;
    }

    @Transactional(readOnly = false)
    @Override
    public void setRated(Order order) {
        orderDao.setRated(order);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersWithDetails(String status, int page, int size) {
        User user = securityService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("User should be authenticated at this point"));

        LOGGER.atDebug().setMessage("Getting orders with details for user: {} with status: {}")
                .addArgument(user)
                .addArgument(status)
                .log();

        paginationService.validatePaginationParamsOrThrow(page, size);

        List<Order> orders;
        if (status != null && !status.isEmpty()) {
            orders = orderDao.getOrdersFromUserByStatus(user, orderService.parseOrderStatusFilter(status), page, size);
        } else {
            orders = orderDao.getOrders(user, page, size);
        }

        return getDetails(orders);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersWithDetailsForUser(Integer requestedUserId, String status,
            int page, int size) {
        User authenticatedUser = securityService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("User should be authenticated at this point"));

        LOGGER.atDebug().setMessage("Getting orders with details for user: {} (authenticated: {}) with status: {}")
                .addArgument(requestedUserId)
                .addArgument(authenticatedUser.getId())
                .addArgument(status)
                .log();

        if (requestedUserId == null) {
            throw new IllegalArgumentException("Parameter 'user' is required");
        }

        if (authenticatedUser.getId() != requestedUserId) {
            throw new UnauthorizedOperationException(
                    "Cannot access other user's orders");
        }

        return getOrdersWithDetails(status, page, size);
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalOrdersCount(String status) {
        User user = securityService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("User should be authenticated at this point"));

        OrderStatus orderStatus = orderService.parseOrderStatusFilter(status);

        if (status != null && !status.isEmpty()) {
            return orderDao.getTotalOrdersCountByStatus(user, orderStatus);
        } else {
            return orderDao.getTotalOrdersCount(user);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<OrderStatus> getOrderStatusByValue(String status) {
        try {
            OrderStatus orderStatus = OrderStatus.valueOf(status);
            return Optional.of(orderStatus);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<PaymentMethod> getPaymentMethodByValue(String method) {
        try {
            PaymentMethod paymentMethod = PaymentMethod.valueOf(method.toUpperCase());
            return Optional.of(paymentMethod);
        } catch (IllegalArgumentException e) {
            return Optional.of(PaymentMethod.UNDEFINED);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public OrderStatus parseOrderStatusFilter(String status) throws IllegalArgumentException {
        if (status == null || status.isEmpty() || status.equalsIgnoreCase("ALL") || status.equals("0")) {
            return null;
        }
        try {
            return OrderStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<OrderStatus> getAllOrderStatuses() {
        return Arrays.asList(OrderStatus.values());
    }

    @Transactional(readOnly = true)
    @Override
    public List<PaymentMethod> getAllPaymentMethods() {
        return Arrays.stream(PaymentMethod.values())
                .filter(m -> m != PaymentMethod.UNDEFINED)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = false)
    @Override
    public Order patchOrder(int orderId, String status, String paymentAction,
            InputStream paymentReceiptImageInputStream,
            Integer rating, String oldComment, String baseUrl, Locale locale) throws IOException {
        User currentUser = securityService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("User should be authenticated at this point"));

        Order order = getOrderByIdWithDetailOrThrow(orderId);
        String comment = oldComment != null ? oldComment.trim() : null;

        MultipartFile paymentReceiptImage = null;
        if (paymentReceiptImageInputStream != null) {
            byte[] bytes = FileUtils.readInputStream(paymentReceiptImageInputStream);
            if (bytes.length > 0) {
                paymentReceiptImage = FileUtils.createMultipartFile("file", "payment.jpg", "image/jpeg", bytes);
            }
        }

        boolean hasStatusChange = status != null && !status.trim().isEmpty();
        PaymentAction action = PaymentAction.fromString(paymentAction);
        boolean isRejectPaymentAction = action == PaymentAction.REJECT_PAYMENT;
        boolean isUploadReceiptAction = action == PaymentAction.UPLOAD_RECEIPT ||
                (paymentAction == null && paymentReceiptImage != null);
        boolean hasRating = rating != null;

        if (hasStatusChange || isRejectPaymentAction) {
            if (order.getChef() == null || order.getChef().getId() != currentUser.getId()) {
                throw new UnauthorizedOperationException(
                        "Only the chef can update order status or reject payment");
            }

            if (hasStatusChange) {
                Optional<OrderStatus> statusOpt = getOrderStatusByValue(status);
                if (statusOpt.isEmpty()) {
                    throw new IllegalArgumentException("Invalid status: " + status);
                }
                OrderStatus newStatus = statusOpt.get();
                updatePaymentStatus(orderId, newStatus, baseUrl, locale, true);
            }

            if (isRejectPaymentAction) {
                rejectPayment(orderId, baseUrl, locale);
            }
        }

        if (isUploadReceiptAction) {
            if (order.getUser() == null || order.getUser().getId() != currentUser.getId()) {
                throw new UnauthorizedOperationException(
                        "Only the buyer can upload payment receipt");
            }

            if (paymentReceiptImage != null && !paymentReceiptImage.isEmpty()) {
                uploadPaymentReceipt(orderId, paymentReceiptImage, baseUrl, locale);
            }
        }

        if (hasRating && rating != null) {
            if (order.getUser() == null || order.getUser().getId() != currentUser.getId()) {
                throw new UnauthorizedOperationException(
                        "Only the buyer can rate this order");
            }

            String normalizedComment = comment != null ? comment.trim() : null;
            reviewService.rateOrder(orderId, rating, normalizedComment, currentUser);
        }
        return getOrderByIdWithDetailOrThrow(orderId);
    }

    @Transactional(readOnly = false)
    @Override
    public Order createOrder(int chefId, int[] dishIds, int[] quantities, String paymentMethod,
            String baseUrl, Locale locale) {
        User currentUser = securityService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("User should be authenticated at this point"));

        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DISHES: {}. QUANTITIES: {})")
                .addArgument(currentUser.getId())
                .addArgument(chefId)
                .addArgument(dishIds)
                .addArgument(quantities)
                .log();

        Chef chef = chefService.findChefById(chefId)
                .orElseThrow(() -> new ChefNotFoundException(chefId));

        for (int i = 0; i < dishIds.length; i++) {
            int dishId = dishIds[i];
            int quantity = quantities[i];

            Dish dish = dishService.getDishById(dishId)
                    .orElseThrow(() -> new DishNotFoundException(dishId));

            if (dish.getChef() == null || dish.getChef().getId() != chef.getId()) {
                throw new DishNotBelongsToChefException(dishId, chef.getId());
            }

            if (dish.getStock() < quantity) {
                String dishName = dish.getName() != null ? dish.getName() : "el plato";
                throw new InsufficientStockException(dishName, dish.getStock(),
                        quantity);
            }
        }

        PaymentMethod parsedPaymentMethod = PaymentMethod.UNDEFINED;
        boolean hasPaymentMethod = paymentMethod != null && !paymentMethod.trim().isEmpty();
        if (hasPaymentMethod) {
            Optional<PaymentMethod> methodOpt = getPaymentMethodByValue(paymentMethod);
            parsedPaymentMethod = methodOpt.orElse(PaymentMethod.UNDEFINED);
        }

        Order order;
        if (parsedPaymentMethod != null && parsedPaymentMethod != PaymentMethod.UNDEFINED) {
            order = create(currentUser, chef, LocalDateTime.now(), dishIds, quantities, parsedPaymentMethod);
        } else {
            order = create(currentUser, chef, LocalDateTime.now(), dishIds, quantities);
        }

        finishOrder(order.getIdOrder(), parsedPaymentMethod, currentUser, baseUrl, locale);

        return order;
    }

    @Transactional(readOnly = true)
    @Override
    public ChefOrdersSearchResult searchChefOrders(String status, int page, int size) {
        Chef chef = securityService.getCurrentChef().orElseThrow(
                () -> new IllegalStateException("Chef should be authenticated at this point"));

        LOGGER.atDebug().setMessage("Searching orders for chef: {} with status: {}, page: {}, size: {}")
                .addArgument(chef.getId())
                .addArgument(status)
                .addArgument(page)
                .addArgument(size)
                .log();

        paginationService.validatePaginationParamsOrThrow(page, size);

        OrderStatus orderStatus = parseOrderStatusFilter(status);
        if (orderStatus == null) {
            throw new IllegalArgumentException("Status code 0 (all statuses) is not supported for chef orders");
        }

        List<Order> orders = getOrdersFromChefByStatus(chef, orderStatus, page, size);

        boolean hasNextPage = nextPage(chef, orderStatus, page, size);
        long totalElements;
        if (hasNextPage) {
            totalElements = (long) page * size + size;
        } else {
            totalElements = (long) (page - 1) * size + orders.size();
        }

        return new ChefOrdersSearchResult(orders, totalElements);
    }
}
