package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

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
    private final static Logger LOGGER = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    public OrderServiceImpl(OrderDao orderDao, OrderDetailsService orderDetailsService, EmailService emailService,
            DishService dishService, ImageService imageService, ReviewService reviewService, ChefService chefService,
            PaginationService paginationService) {
        this.orderDao = orderDao;
        this.orderDetailsService = orderDetailsService;
        this.emailService = emailService;
        this.dishService = dishService;
        this.imageService = imageService;
        this.reviewService = reviewService;
        this.chefService = chefService;
        this.paginationService = paginationService;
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
    public Order lastUnfinishedOrder(User user, Chef chef) {
        return orderDao.lastUnfinishedOrder(user, chef);
    }

    @Transactional(readOnly = true)
    @Override
    public int[] getCantSales(Chef chef) {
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

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersWithDetails(User user, int page, int size) {
        LOGGER.atDebug().setMessage("Getting orders with details for user: {}").addArgument(user).log();
        List<Order> orders = orderDao.getOrders(user, page, size);
        // Cargar detalles para cada orden
        for (Order order : orders) {
            order.setDetails(orderDetailsService.getOrderDetails(order.getIdOrder()));
        }
        return orders;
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

        // Retornar la orden con detalles cargados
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
    public boolean currentOrderNextPage(User user, int page) {
        return orderDao.currentOrderNextPage(user, page);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersPendingConfByUser(User user) {
        LOGGER.atDebug().setMessage("Getting orders pending for confirmation for user with ID: {}").addArgument(user)
                .log();
        return getDetails(orderDao.getOrdersFromUserByFkOrderPayment(user, OrderStatus.PENDING_CONFIRMATION));
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getPaidOrdersByUser(User user) {
        LOGGER.atDebug().setMessage("Getting paid orders for user with ID: {}").addArgument(user).log();
        return getDetails(orderDao.getOrdersFromUserByFkOrderPayment(user, OrderStatus.PAYMENT_MADE));
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getFinishedOrdersByUser(User user) {
        LOGGER.atDebug().setMessage("Getting finished orders for user with ID: {}").addArgument(user).log();
        return getDetails(orderDao.getOrdersFromUserByFkOrderPayment(user, OrderStatus.READY_FOR_PICKUP));
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersFromChefByStatus(Chef chef, OrderStatus status, int page, int size) {
        return getDetails(orderDao.getOrdersFromChefByStatus(chef, status, page, size));
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersFromChefByStatusWithoutDetail(Chef chef, OrderStatus status, int page, int size) {
        return orderDao.getOrdersFromChefByStatus(chef, status, page, size);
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
            throw new ar.edu.itba.paw.interfaces.exceptions.OrderNotFoundException(id);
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

        // Si se está aceptando un pedido (pasando de PENDING_CONFIRMATION a PENDING_PAYMENT),
        // verificar el método de pago para determinar el estado correcto.
        // El stock ya se descuenta al crear la orden (finishOrder), por lo que acá
        // solo se ajusta el estado, no el stock.
        if (oldStatus == OrderStatus.PENDING_CONFIRMATION && newStatus == OrderStatus.PENDING_PAYMENT) {
            // Si el método de pago es CASH, pasar directamente a PAYMENT_MADE
            if (order.getPaymentMethod() != null && order.getPaymentMethod() == PaymentMethod.CASH) {
                newStatus = OrderStatus.PAYMENT_MADE;
            }
            // Si es TRANSFER, mantener PENDING_PAYMENT (el usuario debe subir comprobante)
        }

        orderDao.updatePaymentStatus(idOrder, newStatus);

        // Si la orden se rechaza en cualquier estado, devolver el stock reservado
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
                    // mail al usuario que la orden fue aceptada
                    emailService.sendUserAcceptOrderEmail(current.getEmail(), locale, chef, current, baseUrl,
                            detailsList, order.getIdOrder(), order.getPaymentMethod());
                } else if (newStatus == OrderStatus.READY_FOR_PICKUP) {
                    // mail al usuario que el pedido esta listo para retirar
                    emailService.sendUserReadyOrderEmail(current.getEmail(), locale, chef, current, baseUrl,
                            detailsList, order.getIdOrder(), order.getPaymentMethod());
                } else if (newStatus == OrderStatus.DELIVERED) {
                    // mail al usuario que el pedido fue entregado
                    emailService.sendUserDeliveredOrderEmail(current.getEmail(), locale, chef, current, baseUrl,
                            detailsList, order.getIdOrder(), order.getPaymentMethod());
                }
            } else {
                // Es usuario y tengo q mandarle mail al chef
                if (newStatus == OrderStatus.REJECTED) {
                    // mail al chef que la orden fue cancelada
                    emailService.sendChefCancelOrderEmail(chef.getEmail(), locale, chef, current, baseUrl, detailsList,
                            order.getIdOrder(), order.getPaymentMethod());
                } else if (newStatus == OrderStatus.PAYMENT_MADE) {
                    // mail al chef que el pago fue subido
                    emailService.sendChefBilledOrderEmail(chef.getEmail(), locale, chef, current, baseUrl, detailsList,
                            order.getIdOrder(), order.getPaymentMethod());
                }
            }

        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getCurrentOrders(User user, int page) {
        return orderDao.getCurrentOrders(user, page);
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
    public long getTotalOrdersCount(User user) {
        return orderDao.getTotalOrdersCount(user);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersWithDetails(User user, OrderStatus status, int page, int size) {
        LOGGER.atDebug().setMessage("Getting orders with details for user: {} with status: {}")
                .addArgument(user)
                .addArgument(status)
                .log();

        // Validate pagination parameters (throws InvalidPaginationException if invalid)
        paginationService.validatePaginationParamsOrThrow(page, size);
        
        List<Order> orders;
        if (status != null) {
            // Use new method that filters by status with pagination
            orders = orderDao.getOrdersFromUserByStatus(user, status, page, size);
        } else {
            orders = orderDao.getOrders(user, page, size);
        }
        
        // Load details for each order
        return getDetails(orders);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> getOrdersWithDetailsForUser(User authenticatedUser, Integer requestedUserId, OrderStatus status, int page, int size) {
        LOGGER.atDebug().setMessage("Getting orders with details for user: {} (authenticated: {}) with status: {}")
                .addArgument(requestedUserId)
                .addArgument(authenticatedUser.getId())
                .addArgument(status)
                .log();

        // Validate requestedUserId is not null
        if (requestedUserId == null) {
            throw new IllegalArgumentException("Parameter 'user' is required");
        }

        // Validate that the authenticated user can access the requested user's orders
        if (authenticatedUser.getId() != requestedUserId) {
            throw new ar.edu.itba.paw.interfaces.exceptions.UnauthorizedOperationException("Cannot access other user's orders");
        }

        // Get the user object for the requested user
        User requestedUser = authenticatedUser; // Since we validated they're the same

        // Delegate to the existing method
        return getOrdersWithDetails(requestedUser, status, page, size);
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalOrdersCount(User user, OrderStatus status) {
        if (status != null) {
            // Count orders with specific status using efficient count query
            return orderDao.getTotalOrdersCountByStatus(user, status);
        } else {
            return orderDao.getTotalOrdersCount(user);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalSalesCount(Chef chef) {
        return orderDao.getTotalSalesCount(chef);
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
    public Optional<OrderStatus> getOrderStatusByCode(int code) {
        OrderStatus orderStatus = OrderStatus.getStatusByCode(code);
        return orderStatus != null ? Optional.of(orderStatus) : Optional.empty();
    }

    @Transactional(readOnly = true)
    @Override
    public OrderStatus parseOrderStatusFilter(int statusCode) throws IllegalArgumentException {
        if (statusCode == 0) {
            return null; // Todos los estados
        }
        OrderStatus orderStatus = OrderStatus.getStatusByCode(statusCode);
        if (orderStatus == null) {
            throw new IllegalArgumentException("Invalid status code: " + statusCode);
        }
        return orderStatus;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<PaymentMethod> getPaymentMethodByCode(int code) {
        PaymentMethod paymentMethod = Arrays.stream(PaymentMethod.values())
                .filter(m -> m.getCode() == code)
                .findFirst()
                .orElse(null);
        return paymentMethod != null && paymentMethod != PaymentMethod.UNDEFINED 
                ? Optional.of(paymentMethod) 
                : Optional.empty();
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
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional(readOnly = false)
    @Override
    public Order patchOrder(int orderId, String status, String paymentAction, 
                             InputStream paymentReceiptImageInputStream,
                             Integer rating, String comment, String baseUrl, Locale locale, 
                             User currentUser) throws IOException {
        // Validar que la orden existe
        Order order = getOrderByIdWithDetailOrThrow(orderId);

        // Convert InputStream to MultipartFile if present
        MultipartFile paymentReceiptImage = null;
        if (paymentReceiptImageInputStream != null) {
            byte[] bytes = readInputStream(paymentReceiptImageInputStream);
            if (bytes.length > 0) {
                paymentReceiptImage = createMultipartFile("file", "payment.jpg", "image/jpeg", bytes);
            }
        }

        // Helper methods to determine operations
        boolean hasStatusChange = status != null && !status.trim().isEmpty();
        PaymentAction action = PaymentAction.fromString(paymentAction);
        boolean isRejectPaymentAction = action == PaymentAction.REJECT_PAYMENT;
        boolean isUploadReceiptAction = action == PaymentAction.UPLOAD_RECEIPT || 
                                        (paymentAction == null && paymentReceiptImage != null);
        boolean hasRating = rating != null;

        // Operaciones que corresponden al chef (estado y rechazo de pago)
        if (hasStatusChange || isRejectPaymentAction) {
            // Validar que el usuario actual es el chef de la orden
            if (order.getChef() == null || order.getChef().getId() != currentUser.getId()) {
                throw new ar.edu.itba.paw.interfaces.exceptions.UnauthorizedOperationException(
                    "Only the chef can update order status or reject payment");
            }

            if (hasStatusChange) {
                // Validar y convertir status string a OrderStatus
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

        // Subida de comprobante: SOLO la puede hacer el comprador
        if (isUploadReceiptAction) {
            // Validar que el usuario actual es el comprador
            if (order.getUser() == null || order.getUser().getId() != currentUser.getId()) {
                throw new ar.edu.itba.paw.interfaces.exceptions.UnauthorizedOperationException(
                    "Only the buyer can upload payment receipt");
            }

            if (paymentReceiptImage != null && !paymentReceiptImage.isEmpty()) {
                uploadPaymentReceipt(orderId, paymentReceiptImage, baseUrl, locale);
            }
        }

        // Operaciones que corresponden al usuario (review) - SOLO el comprador puede puntuar
        if (hasRating && rating != null) {
            // Validar que el usuario actual es el comprador
            if (order.getUser() == null || order.getUser().getId() != currentUser.getId()) {
                throw new ar.edu.itba.paw.interfaces.exceptions.UnauthorizedOperationException(
                    "Only the buyer can rate this order");
            }

            // Normalizar comentario: trim espacios en blanco (ya validado como obligatorio)
            String normalizedComment = comment != null ? comment.trim() : null;
            reviewService.rateOrder(orderId, rating, normalizedComment, currentUser);
        }

        // Retornar la orden actualizada con detalles
        return getOrderByIdWithDetailOrThrow(orderId);
    }

    private byte[] readInputStream(InputStream inputStream) throws IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int nRead;
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

    private MultipartFile createMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
        return new MultipartFile() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public String getOriginalFilename() {
                return originalFilename;
            }

            @Override
            public String getContentType() {
                return contentType;
            }

            @Override
            public boolean isEmpty() {
                return content == null || content.length == 0;
            }

            @Override
            public long getSize() {
                return content != null ? content.length : 0;
            }

            @Override
            public byte[] getBytes() throws IOException {
                return content != null ? content : new byte[0];
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return new ByteArrayInputStream(content != null ? content : new byte[0]);
            }

            @Override
            public void transferTo(java.io.File dest) throws IOException, IllegalStateException {
                if (content == null) {
                    return;
                }
                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(dest)) {
                    fos.write(content);
                }
            }
        };
    }

    @Transactional(readOnly = false)
    @Override
    public Order createOrder(int chefId, int[] dishIds, int[] quantities, String paymentMethod,
                             String baseUrl, Locale locale, User currentUser) {
        LOGGER.atDebug().setMessage("Creating order (USER: {}. CHEF: {}. DISHES: {}. QUANTITIES: {})")
                .addArgument(currentUser.getId())
                .addArgument(chefId)
                .addArgument(dishIds)
                .addArgument(quantities)
                .log();

        // Validate chef exists
        Chef chef = chefService.findChefById(chefId)
                .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.ChefNotFoundException(chefId));

        // Validate dishes exist, belong to chef, and have sufficient stock
        for (int i = 0; i < dishIds.length; i++) {
            int dishId = dishIds[i];
            int quantity = quantities[i];

            // Validate dish exists
            Dish dish = dishService.getDishById(dishId)
                    .orElseThrow(() -> new ar.edu.itba.paw.interfaces.exceptions.DishNotFoundException(dishId));

            // Validate dish belongs to chef
            if (dish.getChef() == null || dish.getChef().getId() != chef.getId()) {
                throw new ar.edu.itba.paw.interfaces.exceptions.DishNotBelongsToChefException(dishId, chef.getId());
            }

            // Validate sufficient stock
            if (dish.getStock() < quantity) {
                String dishName = dish.getName() != null ? dish.getName() : "el plato";
                throw new ar.edu.itba.paw.interfaces.exceptions.InsufficientStockException(dishName, dish.getStock(), quantity);
            }
        }

        // Parse payment method
        PaymentMethod parsedPaymentMethod = PaymentMethod.UNDEFINED;
        boolean hasPaymentMethod = paymentMethod != null && !paymentMethod.trim().isEmpty();
        if (hasPaymentMethod) {
            Optional<PaymentMethod> methodOpt = getPaymentMethodByValue(paymentMethod);
            parsedPaymentMethod = methodOpt.orElse(PaymentMethod.UNDEFINED);
        }

        // Create order
        Order order;
        if (parsedPaymentMethod != null && parsedPaymentMethod != PaymentMethod.UNDEFINED) {
            order = create(currentUser, chef, LocalDateTime.now(), dishIds, quantities, parsedPaymentMethod);
        } else {
            order = create(currentUser, chef, LocalDateTime.now(), dishIds, quantities);
        }

        // Finish order (send email, update stock, etc.)
        finishOrder(order.getIdOrder(), parsedPaymentMethod, currentUser, baseUrl, locale);

        return order;
    }

    @Transactional(readOnly = true)
    @Override
    public ChefOrdersSearchResult searchChefOrders(Chef chef, int statusCode, int page, int size) {
        LOGGER.atDebug().setMessage("Searching orders for chef: {} with status code: {}, page: {}, size: {}")
                .addArgument(chef.getId())
                .addArgument(statusCode)
                .addArgument(page)
                .addArgument(size)
                .log();

        // Validate pagination parameters (throws InvalidPaginationException if invalid)
        paginationService.validatePaginationParamsOrThrow(page, size);

        // Parse and validate status code (throws IllegalArgumentException if invalid)
        OrderStatus orderStatus = parseOrderStatusFilter(statusCode);
        if (orderStatus == null) {
            throw new IllegalArgumentException("Status code 0 (all statuses) is not supported for chef orders");
        }

        // Get orders with pagination
        List<Order> orders = getOrdersFromChefByStatus(chef, orderStatus, page, size);

        // Approximate total count using nextPage (for performance reasons)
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
