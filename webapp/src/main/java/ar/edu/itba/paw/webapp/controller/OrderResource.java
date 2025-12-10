package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.auth.SecurityUtils;
import ar.edu.itba.paw.webapp.dto.DishDto;
import ar.edu.itba.paw.webapp.dto.OrderDetailsDto;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.UploadPaymentForm;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Component
@Path("/api/orders")
public class OrderResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente
    private static final String FRONTEND_BASE_URL = "http://pawserver.it.itba.edu.ar/paw-2024a-03";

    private final OrderService orderService;
    private final UserService userService;
    private final OrderDetailsService orderDetailsService;
    private final ChefService chefService;

    @Autowired
    public OrderResource(OrderService orderService, UserService userService, OrderDetailsService orderDetailsService,
            ChefService chefService) {
        this.orderService = orderService;
        this.userService = userService;
        this.orderDetailsService = orderDetailsService;
        this.chefService = chefService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/{orderId}")
    @Produces(MediaType.APPLICATION_JSON)
    @PreAuthorize("@accessValidator.orderBelongs(#orderId)")
    public Response getOrderById(@PathParam("orderId") int orderId, @Context Request request) {
        Order o = orderService.getOrderById(orderId).orElse(null);
        if (o == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        o.setDetails(orderDetailsService.getOrderDetails(orderId));

        // Cache condicional: generar ETag basado en la orden
        String etagValue = CacheUtils.buildEtagForObject(o, "order-" + orderId);
        EntityTag etag = new EntityTag(etagValue);

        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, true, false, false))
                    .build();
        }

        OrderDto orderDto = OrderDto.fromOrder(uriInfo, o);

        // Retornar la orden con headers de cache (privado porque requiere
        // autenticación)
        return Response.ok(orderDto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, true, false, false))
                .build();
    }

    @POST
    @Path("/{orderId}")
    @Consumes(CustomMediaType.APPLICATION_ORDERS_UPLOAD_PAYMENT)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updatePayment(@PathParam("orderId") int orderId,
            @Valid @NotNull UploadPaymentForm uploadPaymentForm) throws IOException {
        Order o = orderService.getOrderById(orderId).orElse(null);
        if (o == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        Locale locale = LocaleContextHolder.getLocale();
        orderService.uploadPaymentReceipt(orderId, uploadPaymentForm.getImage(), FRONTEND_BASE_URL, locale);
        return Response.noContent().build();
    }

    @POST
    @Path("/{orderId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadPayment(@PathParam("orderId") int orderId,
            @FormDataParam("image") final InputStream imageInputStream) throws IOException {
        Logger.getLogger(OrderResource.class.getName()).info("uploadPayment called for orderId: " + orderId);
        Order o = orderService.getOrderById(orderId).orElse(null);
        if (o == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] imageBytes = IOUtils.toByteArray(imageInputStream);
            if (imageBytes.length > 0) {
                imageFile = new SimpleMultipartFile("image", "payment.jpg", "image/jpeg", imageBytes);
            }
        }
        Locale locale = LocaleContextHolder.getLocale();
        Order uploaded = orderService.uploadPaymentReceipt(orderId, imageFile, FRONTEND_BASE_URL, locale);

        // Retornar la orden actualizada sin cache (es un recurso recién modificado)
        uploaded.setDetails(orderDetailsService.getOrderDetails(orderId));
        return Response.ok(OrderDto.fromOrder(uriInfo, uploaded))
                .cacheControl(CacheUtils.createCacheControl(0, false, false, false, false))
                .build();
    }

    @PATCH
    @Path("/{orderId}")
    @Consumes(CustomMediaType.APPLICATION_ORDERS_UPDATE_STATUS)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateOrderStatus(@PathParam("orderId") int orderId, UpdateStatusRequest request) {
        User user = SecurityUtils.getCurrentUser(userService);
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"User not authenticated\"}")
                    .build();
        }

        Order order = orderService.getOrderById(orderId).orElse(null);
        if (order == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Order not found\"}")
                    .build();
        }

        // Verificar que el usuario sea el chef del pedido
        if (order.getChef().getId() != user.getId()) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\": \"Only the chef can update order status\"}")
                    .build();
        }

        // Validar el nuevo estado
        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(request.status);
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Invalid status\"}")
                    .build();
        }

        // Si se está aceptando un pedido (pasando de PENDING_CONFIRMATION a
        // PENDING_PAYMENT),
        // verificar el método de pago para determinar el estado correcto
        if (order.getStatus() == OrderStatus.PENDING_CONFIRMATION && newStatus == OrderStatus.PENDING_PAYMENT) {
            // Si el método de pago es CASH, pasar directamente a PAYMENT_MADE
            if (order.getPaymentMethod() != null && order.getPaymentMethod() == PaymentMethod.CASH) {
                newStatus = OrderStatus.PAYMENT_MADE;
                // Marcar como pagado automáticamente
                order.setPaid(true);
            }
            // Si es TRANSFER, mantener PENDING_PAYMENT (el usuario debe subir comprobante)
        }

        // Actualizar el estado
        Locale locale = LocaleContextHolder.getLocale();
        orderService.updatePaymentStatus(orderId, newStatus, FRONTEND_BASE_URL, locale, true);

        // Retornar la orden actualizada sin cache (es un recurso recién modificado)
        Order updatedOrder = orderService.getOrderById(orderId).orElse(null);
        if (updatedOrder == null) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error updating order\"}")
                    .build();
        }
        updatedOrder.setDetails(orderDetailsService.getOrderDetails(orderId));
        return Response.ok(OrderDto.fromOrder(uriInfo, updatedOrder))
                .cacheControl(CacheUtils.createCacheControl(0, false, false, false, false))
                .build();
    }

    @POST
    @Path("/{orderId}")
    @Consumes(CustomMediaType.APPLICATION_ORDERS_REJECT_PAYMENT)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rejectPayment(@PathParam("orderId") int orderId, @Context UriInfo uriInfo) {
        User user = SecurityUtils.getCurrentUser(userService);
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"User not authenticated\"}")
                    .build();
        }

        Order order = orderService.getOrderById(orderId).orElse(null);
        if (order == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Order not found\"}")
                    .build();
        }

        // Verificar que el usuario sea el chef del pedido
        if (order.getChef().getId() != user.getId()) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\": \"Only the chef can reject payment\"}")
                    .build();
        }

        // Rechazar el pago (resetea el comprobante y mantiene PENDING_PAYMENT)
        Locale locale = LocaleContextHolder.getLocale();
        orderService.rejectPayment(orderId, FRONTEND_BASE_URL, locale);

        // Retornar la orden actualizada sin cache
        Order updatedOrder = orderService.getOrderById(orderId).orElse(null);
        if (updatedOrder == null) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error rejecting payment\"}")
                    .build();
        }
        updatedOrder.setDetails(orderDetailsService.getOrderDetails(orderId));
        return Response.ok(OrderDto.fromOrder(uriInfo, updatedOrder))
                .cacheControl(CacheUtils.createCacheControl(0, false, false, false, false))
                .build();
    }

    @GET
    @Path("/{userId}")
    @Produces(CustomMediaType.APPLICATION_USERS_ORDERS)
    @PreAuthorize("@accessValidator.userBelongs(#userId)")
    public Response listByUser(@PathParam("userId") int userId,
            @QueryParam("status") @DefaultValue("0") int status,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("16") final int size,
            @Context Request request) {
        User user = SecurityUtils.getCurrentUser(userService);
        if (user == null || user.getId() != userId) {
            return Response.status(Response.Status.FORBIDDEN).entity("{\"error\": \"Access denied\"}")
                    .build();
        }
        if (page < 1) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Page number must be greater than 0")
                    .build();
        }

        // Map status code to OrderStatus enum (0 = all orders)
        OrderStatus orderStatus = null;
        if (status != 0) {
            if (status == 1) {
                orderStatus = OrderStatus.PENDING_CONFIRMATION;
            } else if (status == 2) {
                orderStatus = OrderStatus.PENDING_PAYMENT;
            } else if (status == 3) {
                orderStatus = OrderStatus.PAYMENT_MADE;
            } else if (status == 4) {
                orderStatus = OrderStatus.REJECTED;
            } else if (status == 5) {
                orderStatus = OrderStatus.READY_FOR_PICKUP;
            } else if (status == 6) {
                orderStatus = OrderStatus.DELIVERED;
            } else {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid status code")
                        .build();
            }
        }

        // Get all orders for the user (we'll filter in memory since OrderService
        // doesn't have a method for this)
        List<Order> allOrders = orderService.getOrders(user, page, size);

        // Load details for each order
        for (Order order : allOrders) {
            if (order.getDetails() == null) {
                order.setDetails(orderDetailsService.getOrderDetails(order.getIdOrder()));
            }
        }

        // Filter by status if specified
        List<Order> filteredOrders;
        if (orderStatus != null) {
            final OrderStatus finalStatus = orderStatus;
            filteredOrders = allOrders.stream()
                    .filter(o -> o.getStatus() == finalStatus)
                    .collect(Collectors.toList());
        } else {
            filteredOrders = allOrders;
        }

        List<OrderDto> orders = filteredOrders.stream()
                .map(o -> OrderDto.fromOrder(uriInfo, o))
                .collect(Collectors.toList());

        // Get total count for pagination metadata
        long totalElements;
        if (orderStatus != null) {
            // Count only orders with the specified status
            final OrderStatus finalStatus = orderStatus;
            totalElements = orderService.getOrders(user, 1, Integer.MAX_VALUE).stream()
                    .filter(o -> o.getStatus() == finalStatus)
                    .count();
        } else {
            totalElements = orderService.getTotalOrdersCount(user);
        }

        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size;

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder()
                .replaceQueryParam("page")
                .replaceQueryParam("status");

        if (status != 0) {
            baseUri.queryParam("status", status);
        }

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<OrderDto>>(orders) {
        })
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");

        // Add previous page link if not on first page
        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }

        // Add next page link if not on last page
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }

        // No cachear órdenes para asegurar estado actualizado
        responseBuilder.cacheControl(CacheControl.valueOf("no-cache, no-store, must-revalidate"));

        return responseBuilder.build();
    }

    // Chef Orders Endpoints
    @GET
    @Path("/{chefId}")
    @Produces(CustomMediaType.APPLICATION_CHEFS_SALES)
    @PreAuthorize("@accessValidator.chefBelongs(#chefId)")
    public Response listChefOrders(@PathParam("chefId") int chefId,
            @QueryParam("status") int status,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("16") final int size) {
        // Validate pagination parameters
        if (page < 1) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Page number must be greater than 0")
                    .build();
        }

        OrderStatus orderStatus;
        if (status == 1) {
            orderStatus = OrderStatus.PENDING_CONFIRMATION;
        } else if (status == 2) {
            orderStatus = OrderStatus.PENDING_PAYMENT;
        } else if (status == 3) {
            orderStatus = OrderStatus.PAYMENT_MADE;
        } else if (status == 4) {
            orderStatus = OrderStatus.REJECTED;
        } else if (status == 5) {
            orderStatus = OrderStatus.READY_FOR_PICKUP;
        } else if (status == 6) {
            orderStatus = OrderStatus.DELIVERED;
        } else {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Status not valid")
                    .build();
        }

        // Obtener el Chef del usuario
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if (chef == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Chef not found\"}")
                    .build();
        }

        List<Order> listSales = orderService.getOrdersFromChefByStatus(chef, orderStatus, page, size);

        List<OrderDto> sales = listSales.stream().map(s -> OrderDto.fromOrder(uriInfo, s)).collect(Collectors.toList());

        // Get total count for pagination metadata - contar solo las ventas del estado
        // específico
        boolean hasNextPage = orderService.nextPage(chef, orderStatus, page, size);
        long totalElements;
        if (hasNextPage) {
            // Si hay más páginas, estimamos el total (aproximado)
            totalElements = (long) page * size + (hasNextPage ? size : listSales.size());
        } else {
            // Si no hay más páginas, el total es exacto
            totalElements = (long) (page - 1) * size + listSales.size();
        }
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size;

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<OrderDto>>(sales) {
        })
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");

        // Add previous page link if not on first page
        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }

        // Add next page link if not on last page
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }

        return responseBuilder.build();
    }

    @GET
    @Path("/{chefId}")
    @Produces(CustomMediaType.APPLICATION_CHEFS_SALES_COUNTS)
    @PreAuthorize("@accessValidator.chefBelongs(#chefId)")
    public Response getChefOrdersCounts(@PathParam("chefId") int chefId) {
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if (chef == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Chef not found\"}")
                    .build();
        }

        int[] counts = orderService.getCantSales(chef);

        Map<Integer, Integer> countsMap = new HashMap<>();
        if (counts.length > 0) {
            countsMap.put(1, counts[0]);
            countsMap.put(2, counts.length > 2 ? counts[2] : 0);
            countsMap.put(3, counts.length > 3 ? counts[3] : 0); // PAYMENT_MADE (código 4, índice 3) -> frontend id 3
            countsMap.put(4, counts.length > 1 ? counts[1] : 0); // REJECTED (código 2, índice 1) -> frontend id 4
            countsMap.put(5, counts.length > 4 ? counts[4] : 0); // READY_FOR_PICKUP (código 5, índice 4) -> frontend id
                                                                 // 5
        } else {
            countsMap.put(1, 0);
            countsMap.put(2, 0);
            countsMap.put(3, 0);
            countsMap.put(4, 0);
            countsMap.put(5, 0);
        }

        return Response.ok(countsMap).build();
    }

    public static class UpdateStatusRequest {
        public String status;
    }

}
