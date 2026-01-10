package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Component
@Path("/api/orders")
public class OrderResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente
    private static final String FRONTEND_BASE_URL = "http://pawserver.it.itba.edu.ar/paw-2024a-03";

    private final OrderService orderService;
    private final SecurityService securityService;
    private final ReviewService reviewService;
    private final OrderStatisticsService orderStatisticsService;

    @Autowired
    public OrderResource(OrderService orderService,
                         SecurityService securityService,
                         ReviewService reviewService,
                         OrderStatisticsService orderStatisticsService) {
        this.orderService = orderService;
        this.securityService = securityService;
        this.reviewService = reviewService;
        this.orderStatisticsService = orderStatisticsService;
    }

    @Context
    private UriInfo uriInfo;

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
        // Deshabilitar cache también para los contadores de órdenes
        return Response.ok(countsMap)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, true, true, true))
                .build();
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

        OrderDto orderDto = OrderDto.fromOrder(uriInfo, o);

        // Retornar la orden deshabilitando completamente la cache del lado del cliente
        return Response.ok(orderDto)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, true, true, true))
                .build();
    }

    @PATCH
    @Path("/{orderId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchOrder(
            @PathParam("orderId") int orderId,
            @FormDataParam("status") String statusValue,
            @FormDataParam("paymentAction") String paymentAction,
            @FormDataParam("image") final InputStream imageInputStream,
            @FormDataParam("rating") Integer rating,
            @FormDataParam("comment") String comment) throws IOException {

        Locale locale = LocaleContextHolder.getLocale();
        boolean didSomething = false;

        boolean hasStatusChange = statusValue != null && !statusValue.isEmpty();
        boolean isUploadReceiptAction = paymentAction != null
                && "UPLOAD_RECEIPT".equalsIgnoreCase(paymentAction);
        boolean isRejectPaymentAction = paymentAction != null
                && "REJECT_PAYMENT".equalsIgnoreCase(paymentAction);

        // Operaciones que corresponden al chef (estado y rechazo de pago)
        if (hasStatusChange || isRejectPaymentAction) {
            if (!securityService.canChefUpdateOrder(orderId)) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("{\"error\": \"Only the chef can update order status or reject payment\"}")
                        .build();
            }

            if (hasStatusChange) {
                Optional<OrderStatus> statusOpt = orderService.getOrderStatusByValue(statusValue);
                if (statusOpt.isEmpty()) {
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity("{\"error\": \"Invalid status\"}")
                            .build();
                }
                OrderStatus newStatus = statusOpt.get();
                orderService.updatePaymentStatus(orderId, newStatus, FRONTEND_BASE_URL, locale, true);
                didSomething = true;
            }

            if (isRejectPaymentAction) {
                orderService.rejectPayment(orderId, FRONTEND_BASE_URL, locale);
                didSomething = true;
            }
        }

        // Subida de comprobante: SOLO la puede hacer el comprador
        if (isUploadReceiptAction || (paymentAction == null && imageInputStream != null)) {
            User currentUser = securityService.getCurrentUser().orElse(null);
            if (currentUser == null) {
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

            if (order.getUser() == null || order.getUser().getId() != currentUser.getId()) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("{\"error\": \"Only the buyer can upload payment receipt\"}")
                        .build();
            }

            if (imageInputStream == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Image is required for UPLOAD_RECEIPT\"}")
                        .build();
            }
            byte[] bytes = IOUtils.toByteArray(imageInputStream);
            if (bytes.length > 0) {
                MultipartFile imageFile = new SimpleMultipartFile("file", "payment.jpg", "image/jpeg", bytes);
                orderService.uploadPaymentReceipt(orderId, imageFile, FRONTEND_BASE_URL, locale);
                didSomething = true;
            }
        }

        // Operaciones que corresponden al usuario (review) - SOLO el comprador puede puntuar
        if (rating != null) {
            User user = securityService.getCurrentUser().orElse(null);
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

            if (order.getUser() == null || order.getUser().getId() != user.getId()) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("{\"error\": \"Only the buyer can rate this order\"}")
                        .build();
            }

            try {
                reviewService.rateOrder(orderId, rating, comment, user);
                didSomething = true;
            } catch (IllegalArgumentException e) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Order not found\"}")
                        .build();
            }
        }

        if (!didSomething) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"No valid operations specified\"}")
                    .build();
        }

        // Retornar la orden actualizada sin cache (es un recurso recién modificado)
        Order updatedOrder = orderService.getOrderByIdWithDetail(orderId);
        if (updatedOrder == null) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error updating order\"}")
                    .build();
        }
        return Response.ok(OrderDto.fromOrder(uriInfo, updatedOrder))
                .cacheControl(CacheUtils.createCacheControl(0, true, true, true, true))
                .build();
    }

}
