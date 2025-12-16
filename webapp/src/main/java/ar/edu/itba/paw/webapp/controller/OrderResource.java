package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.UploadPaymentForm;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Optional;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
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
    private final ChefService chefService;
    private final SecurityService securityService;
    private final PaginationService paginationService;
    private final OrderStatisticsService orderStatisticsService;

    @Autowired
    public OrderResource(OrderService orderService, ChefService chefService, SecurityService securityService,
            PaginationService paginationService, OrderStatisticsService orderStatisticsService) {
        this.orderService = orderService;
        this.chefService = chefService;
        this.securityService = securityService;
        this.paginationService = paginationService;
        this.orderStatisticsService = orderStatisticsService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/{orderId}")
    @Produces(MediaType.APPLICATION_JSON)
    @PreAuthorize("@accessValidator.orderBelongs(#orderId)")
    public Response getOrderById(@PathParam("orderId") int orderId, @Context Request request) {
        Order o = orderService.getOrderByIdWithDetail(orderId);
        if (o == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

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
            byte[] bytes = IOUtils.toByteArray(imageInputStream);
            if (bytes.length > 0) {
                imageFile = new SimpleMultipartFile("file", "payment.jpg", "image/jpeg", bytes);
            }
        }
        Locale locale = LocaleContextHolder.getLocale();
        Order uploaded = orderService.uploadPaymentReceipt(orderId, imageFile, FRONTEND_BASE_URL, locale);

        // Retornar la orden actualizada sin cache (es un recurso recién modificado)
        // La orden ya viene con detalles cargados desde el servicio
        return Response.ok(OrderDto.fromOrder(uriInfo, uploaded))
                .cacheControl(CacheUtils.createCacheControl(0, false, false, false, false))
                .build();
    }

    @PATCH
    @Path("/{orderId}")
    @Consumes(CustomMediaType.APPLICATION_ORDERS_UPDATE_STATUS)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateOrderStatus(@PathParam("orderId") int orderId, UpdateStatusRequest request) {
        // Check authorization
        if (!securityService.canChefUpdateOrder(orderId)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\": \"Only the chef can update order status\"}")
                    .build();
        }

        // Validar el nuevo estado
        Optional<OrderStatus> statusOpt = orderService.getOrderStatusByValue(request.status);
        if (statusOpt.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Invalid status\"}")
                    .build();
        }
        OrderStatus newStatus = statusOpt.get();

        // Actualizar el estado (el servicio maneja la lógica de CASH -> PAYMENT_MADE automáticamente)
        Locale locale = LocaleContextHolder.getLocale();
        orderService.updatePaymentStatus(orderId, newStatus, FRONTEND_BASE_URL, locale, true);

        // Retornar la orden actualizada sin cache (es un recurso recién modificado)
        Order updatedOrder = orderService.getOrderByIdWithDetail(orderId);
        if (updatedOrder == null) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error updating order\"}")
                    .build();
        }
        return Response.ok(OrderDto.fromOrder(uriInfo, updatedOrder))
                .cacheControl(CacheUtils.createCacheControl(0, false, false, false, false))
                .build();
    }

    @POST
    @Path("/{orderId}")
    @Consumes(CustomMediaType.APPLICATION_ORDERS_REJECT_PAYMENT)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rejectPayment(@PathParam("orderId") int orderId, @Context UriInfo uriInfo) {
        // Check authorization
        if (!securityService.canChefUpdateOrder(orderId)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\": \"Only the chef can reject payment\"}")
                    .build();
        }

        // Rechazar el pago (resetea el comprobante y mantiene PENDING_PAYMENT)
        Locale locale = LocaleContextHolder.getLocale();
        orderService.rejectPayment(orderId, FRONTEND_BASE_URL, locale);

        // Retornar la orden actualizada sin cache
        Order updatedOrder = orderService.getOrderByIdWithDetail(orderId);
        if (updatedOrder == null) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error rejecting payment\"}")
                    .build();
        }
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
        // Check authorization
        if (!securityService.canEditUser(userId)) {
            return Response.status(Response.Status.FORBIDDEN).entity("{\"error\": \"Access denied\"}")
                    .build();
        }
        
        // Validate pagination
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(page, size);
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        // Map status code to OrderStatus enum (0 = all orders)
        OrderStatus orderStatus = null;
        if (status != 0) {
            Optional<OrderStatus> statusOpt = orderService.getOrderStatusByCode(status);
            if (statusOpt.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid status code")
                        .build();
            }
            orderStatus = statusOpt.get();
        }

        // Get orders with details, filtered by status if specified
        java.util.Optional<User> userOpt = securityService.getCurrentUser();
        if (userOpt.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        User user = userOpt.get();
        
        List<Order> orders = orderService.getOrdersWithDetails(user, orderStatus, page, size);

        List<OrderDto> orderDtos = orders.stream()
                .map(o -> OrderDto.fromOrder(uriInfo, o))
                .collect(Collectors.toList());

        // Get total count for pagination metadata
        long totalElements = orderService.getTotalOrdersCount(user, orderStatus);
        long totalPages = paginationService.calculateTotalPages(totalElements, size);

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder()
                .replaceQueryParam("page")
                .replaceQueryParam("status");

        if (status != 0) {
            baseUri.queryParam("status", status);
        }

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<OrderDto>>(orderDtos) {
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
        responseBuilder.cacheControl(CacheUtils.createCacheControl(0, true, false, true, true));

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
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(page, size);
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        Optional<OrderStatus> statusOpt = orderService.getOrderStatusByCode(status);
        if (statusOpt.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Status not valid")
                    .build();
        }
        OrderStatus orderStatus = statusOpt.get();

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
        long totalPages = paginationService.calculateTotalPages(totalElements, size);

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

        Map<Integer, Integer> countsMap = orderStatisticsService.getChefOrderCounts(chef);
        return Response.ok(countsMap).build();
    }

    public static class UpdateStatusRequest {
        public String status;
    }

}
