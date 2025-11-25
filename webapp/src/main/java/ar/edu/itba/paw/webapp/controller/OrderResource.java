package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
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
import ar.edu.itba.paw.webapp.form.RatingForm;
import ar.edu.itba.paw.webapp.form.UploadPaymentForm;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Component
@Path("/api")
public class OrderResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente
    
    private final OrderService orderService;
    private final UserService userService;
    private final ChefService chefService;
    private final OrderDetailsService orderDetailsService;

    @Autowired
    public OrderResource(OrderService orderService, UserService userService, ChefService chefService, OrderDetailsService orderDetailsService) {
        this.orderService = orderService;
        this.userService = userService;
        this.chefService = chefService;
        this.orderDetailsService = orderDetailsService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/orders/{orderId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOrderById(@PathParam("orderId") int orderId, @Context Request request) {
        Order o = orderService.getOrderById(orderId).orElse(null);
        if(o == null) {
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
        
        // Retornar la orden con headers de cache (privado porque requiere autenticación)
        return Response.ok(orderDto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, true, false, false))
                .build();
    }


   @POST
   @Path("/orders/{orderId}")
   @Consumes(CustomMediaType.APPLICATION_ORDERS_UPLOAD_PAYMENT)
   @Produces(MediaType.APPLICATION_JSON)
   public Response updatePayment(@PathParam("orderId") int orderId,@Valid @NotNull UploadPaymentForm uploadPaymentForm) throws IOException {
       Order o = orderService.getOrderById(orderId).orElse(null);
       if (o == null) {
           return Response.status(Response.Status.NOT_FOUND).build();
       }
       // todo check email
       orderService.uploadPaymentReceipt(orderId, uploadPaymentForm.getImage(),null, null);
       return Response.noContent().build();
   }


    //reviews
    @POST
    @Path("/orders/{orderId}")
    @Consumes(CustomMediaType.APPLICATION_ORDERS_RATE)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rateOrder(@PathParam("orderId") int orderId, @Valid @NotNull RatingForm ratingForm) {
        if(ratingForm.getRating() < 1 || ratingForm.getRating() > 5) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Rate must be between 1 and 5").build();
        }

        User user = SecurityUtils.getCurrentUser(userService);
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}").build();
        }


        Order order = orderService.getOrderById(orderId).orElse(null);
        if(order == null) return Response.status(Response.Status.NOT_FOUND).build();

        chefService.rateChef(order.getChef(),ratingForm.getRating(), ratingForm.getComment(), user);
        orderService.setRated(order);

        return Response.noContent().build();
    }

    @POST
    @Path("/orders/{orderId}")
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
        // todo check email
        Order uploaded = orderService.uploadPaymentReceipt(orderId, imageFile,null, null);
        
        // Retornar la orden actualizada sin cache (es un recurso recién modificado)
        uploaded.setDetails(orderDetailsService.getOrderDetails(orderId));
        return Response.ok(OrderDto.fromOrder(uriInfo, uploaded))
                .cacheControl(CacheUtils.createCacheControl(0, false, false, false, false))
                .build();
    }


    @PATCH
    @Path("/orders/{orderId}")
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

        // Si se está aceptando un pedido (pasando de PENDING_CONFIRMATION a PENDING_PAYMENT),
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
        orderService.updatePaymentStatus(orderId, newStatus, null, null, true);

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
    @Path("/orders/{orderId}")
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
        orderService.rejectPayment(orderId, uriInfo.getBaseUri().toString(), null);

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

    public static class UpdateStatusRequest {
        public String status;
    }

}


