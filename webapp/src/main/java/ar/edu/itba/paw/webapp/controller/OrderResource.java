package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.AccessValidator;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.OrderCountsQueryParams;
import ar.edu.itba.paw.webapp.form.OrderPatchFormData;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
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
    private final AccessValidator accessValidator;

    @Autowired
    public OrderResource(OrderService orderService,
                         SecurityService securityService,
                         ReviewService reviewService,
                         OrderStatisticsService orderStatisticsService,
                         AccessValidator accessValidator) {
        this.orderService = orderService;
        this.securityService = securityService;
        this.reviewService = reviewService;
        this.orderStatisticsService = orderStatisticsService;
        this.accessValidator = accessValidator;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/counts")
    @Produces(MediaType.APPLICATION_JSON)
    @PreAuthorize("@accessValidator.chefCanAccessOrderCounts(#params.chefId)")
    public Response getOrdersCounts(@Valid @BeanParam OrderCountsQueryParams params) {
        // Obtener chef autenticado (ya validado por Spring Security)
        Chef chef = securityService.getCurrentChef().orElseThrow(() -> 
            new IllegalStateException("Chef should be authenticated at this point"));
        Map<Integer, Integer> countsMap = orderStatisticsService.getChefOrderCounts(chef);
        // Deshabilitar cache también para los contadores de órdenes
        return Response.ok(countsMap)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, true, true, true))
                .build();
    }

    @GET
    @Path("/{orderId}")
    @Produces(MediaType.APPLICATION_JSON)
    // Autorización delegada a Spring Security en WebAuthConfig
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
            @Valid @BeanParam OrderPatchFormData formData) throws IOException {

        Locale locale = LocaleContextHolder.getLocale();

        boolean hasStatusChange = formData.getStatus() != null && !formData.getStatus().trim().isEmpty();
        boolean isUploadReceiptAction = formData.getPaymentAction() != null
                && "UPLOAD_RECEIPT".equalsIgnoreCase(formData.getPaymentAction());
        boolean isRejectPaymentAction = formData.getPaymentAction() != null
                && "REJECT_PAYMENT".equalsIgnoreCase(formData.getPaymentAction());

        // Operaciones que corresponden al chef (estado y rechazo de pago)
        if (hasStatusChange || isRejectPaymentAction) {
            if (!accessValidator.chefCanUpdateOrder(orderId)) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("{\"error\": \"Only the chef can update order status or reject payment\"}")
                        .build();
            }

            if (hasStatusChange) {
                // Validate status exists (business validation, not input validation)
                Optional<OrderStatus> statusOpt = orderService.getOrderStatusByValue(formData.getStatus());
                if (statusOpt.isEmpty()) {
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity("{\"error\": \"Invalid status\"}")
                            .build();
                }
                OrderStatus newStatus = statusOpt.get();
                orderService.updatePaymentStatus(orderId, newStatus, FRONTEND_BASE_URL, locale, true);
            }

            if (isRejectPaymentAction) {
                orderService.rejectPayment(orderId, FRONTEND_BASE_URL, locale);
            }
        }

        // Subida de comprobante: SOLO la puede hacer el comprador
        if (isUploadReceiptAction || (formData.getPaymentAction() == null && formData.getImageInputStream() != null)) {
            if (!accessValidator.userCanUploadReceipt(orderId)) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("{\"error\": \"Only the buyer can upload payment receipt\"}")
                        .build();
            }

            Order order = orderService.getOrderById(orderId).orElse(null);
            if (order == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Order not found\"}")
                        .build();
            }

            byte[] bytes = IOUtils.toByteArray(formData.getImageInputStream());
            if (bytes.length > 0) {
                MultipartFile imageFile = new SimpleMultipartFile("file", "payment.jpg", "image/jpeg", bytes);
                orderService.uploadPaymentReceipt(orderId, imageFile, FRONTEND_BASE_URL, locale);
            }
        }

        // Operaciones que corresponden al usuario (review) - SOLO el comprador puede puntuar
        if (formData.getRating() != null) {
            if (!accessValidator.userCanRateOrder(orderId)) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("{\"error\": \"Only the buyer can rate this order\"}")
                        .build();
            }

            Order order = orderService.getOrderById(orderId).orElse(null);
            if (order == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Order not found\"}")
                        .build();
            }

            User user = securityService.getCurrentUser().orElseThrow(() -> 
                new IllegalStateException("User should be authenticated at this point"));

            try {
                reviewService.rateOrder(orderId, formData.getRating(), formData.getComment(), user);
            } catch (IllegalArgumentException e) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Order not found\"}")
                        .build();
            }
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
