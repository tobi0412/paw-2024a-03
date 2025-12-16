package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.RatingForm;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Component
@Path("/api/orders")
public class OrderResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente
    private static final String FRONTEND_BASE_URL = "http://pawserver.it.itba.edu.ar/paw-2024a-03";

    private final OrderService orderService;
    private final SecurityService securityService;
    private final ReviewService reviewService;
    private final PaginationService paginationService;
    private final OrderStatisticsService orderStatisticsService;

    @Autowired
    public OrderResource(OrderService orderService,
                         SecurityService securityService,
                         ReviewService reviewService,
                         PaginationService paginationService,
                         OrderStatisticsService orderStatisticsService) {
        this.orderService = orderService;
        this.securityService = securityService;
        this.reviewService = reviewService;
        this.paginationService = paginationService;
        this.orderStatisticsService = orderStatisticsService;
    }

    @Context
    private UriInfo uriInfo;

    /**
     * GET /api/orders
     * Lista órdenes filtradas por usuario o por chef.
     * - user: ID del usuario comprador
     * - chef: ID del chef vendedor
     * - status: código de OrderStatus (0 = todos los estados sólo para usuario)
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listOrders(@QueryParam("user") Integer userId,
                               @QueryParam("chef") Integer chefId,
                               @QueryParam("status") @DefaultValue("0") int statusCode,
                               @QueryParam("page") @DefaultValue("1") int page,
                               @QueryParam("size") @DefaultValue("16") int size,
                               @Context Request request) {

        // Debe venir exactamente uno de los dos filtros
        if (userId == null && chefId == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"At least one of 'user' or 'chef' must be provided\"}")
                    .build();
        }
        if (userId != null && chefId != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Only one of 'user' or 'chef' can be provided at the same time\"}")
                    .build();
        }

        // Validar paginación
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(page, size);
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        // Usuario autenticado
        Optional<User> currentUserOpt = securityService.getCurrentUser();
        if (currentUserOpt.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        User currentUser = currentUserOpt.get();

        // Mapear status
        OrderStatus orderStatus = null;
        if (statusCode != 0) {
            Optional<OrderStatus> statusOpt = orderService.getOrderStatusByCode(statusCode);
            if (statusOpt.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Invalid status code\"}")
                        .build();
            }
            orderStatus = statusOpt.get();
        }

        List<Order> orders;
        long totalElements;

        // Filtro por usuario (comprador)
        if (userId != null) {
            // El usuario sólo puede ver sus propias órdenes
            if (!securityService.canEditUser(userId)) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("{\"error\": \"Access denied\"}")
                        .build();
            }

            // Usamos el usuario autenticado, igual que en UserResource.listUserOrders
            User user = currentUser;
            orders = orderService.getOrdersWithDetails(user, orderStatus, page, size);
            totalElements = orderService.getTotalOrdersCount(user, orderStatus);

        } else { // Filtro por chef (vendedor)
            // El usuario autenticado debe ser ese chef
            Optional<Chef> currentChefOpt = securityService.getCurrentChef();
            if (currentChefOpt.isEmpty() || currentChefOpt.get().getId() != chefId) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("{\"error\": \"Access denied\"}")
                        .build();
            }
            Chef chef = currentChefOpt.get();

            if (orderStatus == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Status is required when filtering by chef\"}")
                        .build();
            }

            orders = orderService.getOrdersFromChefByStatus(chef, orderStatus, page, size);

            // Mantener la lógica de ChefResource: aproximar el total usando nextPage
            boolean hasNextPage = orderService.nextPage(chef, orderStatus, page, size);
            if (hasNextPage) {
                totalElements = (long) page * size + size;
            } else {
                totalElements = (long) (page - 1) * size + orders.size();
            }
        }

        List<OrderDto> orderDtos = orders.stream()
                .map(o -> OrderDto.fromOrder(uriInfo, o))
                .collect(Collectors.toList());

        long totalPages = paginationService.calculateTotalPages(totalElements, size);

        // Construir links de paginación
        UriBuilder baseUri = uriInfo.getRequestUriBuilder()
                .replaceQueryParam("page");

        if (userId != null) {
            baseUri.replaceQueryParam("user", userId);
        }
        if (chefId != null) {
            baseUri.replaceQueryParam("chef", chefId);
        }
        if (statusCode != 0) {
            baseUri.replaceQueryParam("status", statusCode);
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

        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }

        // No cachear órdenes para asegurar estado actualizado
        responseBuilder.cacheControl(CacheUtils.createCacheControl(0, true, false, true, true));

        return responseBuilder.build();
    }

    @GET
    @Path("/counts")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOrdersCounts(@QueryParam("chef") Integer chefId) {
        if (chefId == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Parameter 'chef' is required\"}")
                    .build();
        }

        Optional<Chef> currentChefOpt = securityService.getCurrentChef();
        if (currentChefOpt.isEmpty() || currentChefOpt.get().getId() != chefId) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\": \"Access denied\"}")
                    .build();
        }

        Chef chef = currentChefOpt.get();
        Map<Integer, Integer> countsMap = orderStatisticsService.getChefOrderCounts(chef);
        return Response.ok(countsMap).build();
    }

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
    @Path("/{orderId}/payment-receipt")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadPaymentReceipt(@PathParam("orderId") int orderId,
                                         @FormDataParam("image") final InputStream imageInputStream) throws IOException {
        Logger.getLogger(OrderResource.class.getName()).info("uploadPaymentReceipt called for orderId: " + orderId);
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
    @Consumes(MediaType.APPLICATION_JSON)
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
    @Path("/{orderId}/payment-rejection")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rejectPayment(@PathParam("orderId") int orderId) {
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

    @POST
    @Path("/{orderId}/review")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rateOrder(@PathParam("orderId") int orderId, @Valid @NotNull RatingForm ratingForm) {
        // Rating validation is handled by @Min/@Max in RatingForm

        User user = securityService.getCurrentUser().orElse(null);
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}")
                    .build();
        }

        try {
            reviewService.rateOrder(orderId, ratingForm.getRating(), ratingForm.getComment(), user);
            return Response.noContent().build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    public static class UpdateStatusRequest {
        public String status;
    }

}
