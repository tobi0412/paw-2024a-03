package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.CreateOrderRequestForm;
import ar.edu.itba.paw.webapp.form.OrderPatchFormData;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;

@Component
@Path("/api/orders")
public class OrderResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente
    private static final String FRONTEND_BASE_URL = "http://pawserver.it.itba.edu.ar/paw-2024a-03";

    private final OrderService orderService;
    private final SecurityService securityService;

    @Autowired
    public OrderResource(OrderService orderService,
                         SecurityService securityService) {
        this.orderService = orderService;
        this.securityService = securityService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/{orderId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOrderById(@PathParam("orderId") int orderId, @Context Request request) {
        OrderDto orderDto = OrderDto.fromOrder(uriInfo, orderService.getOrderByIdWithDetailOrThrow(orderId));

        return Response.ok(orderDto)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, true, true, true))
                .build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createOrder(@Valid CreateOrderRequestForm formData) {
        User currentUser = securityService.getCurrentUser().orElseThrow(() -> 
            new IllegalStateException("User should be authenticated at this point"));

        Order createdOrder = orderService.createOrder(
                formData.getChefId(),
                formData.getDishIds(),
                formData.getQuantities(),
                formData.getPaymentMethod(),
                FRONTEND_BASE_URL,
                LocaleContextHolder.getLocale(),
                currentUser
        );

        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(createdOrder.getIdOrder())).build())
                .entity(OrderDto.fromOrder(uriInfo, createdOrder))
                .cacheControl(CacheUtils.createCacheControl(0, true, true, true, true))
                .build();
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOrders(@QueryParam("user") Integer userId,
                             @QueryParam("page") @DefaultValue("1") int page,
                             @QueryParam("size") @DefaultValue("16") int size,
                             @QueryParam("status") @DefaultValue("0") int statusCode) {
        User user = securityService.getCurrentUser().orElseThrow(() -> 
            new IllegalStateException("User should be authenticated at this point"));
        
        OrderStatus orderStatus = orderService.parseOrderStatusFilter(statusCode);
        
        // Service validates userId and access permissions
        java.util.List<OrderDto> orderDtos = orderService.getOrdersWithDetailsForUser(user, userId, orderStatus, page, size).stream()
                .map(o -> OrderDto.fromOrder(uriInfo, o))
                .collect(java.util.stream.Collectors.toList());
        
        Response.ResponseBuilder responseBuilder = ar.edu.itba.paw.webapp.utils.PaginationUtils.buildPaginatedResponse(
                uriInfo,
                orderDtos,
                orderService.getTotalOrdersCount(user, orderStatus),
                page,
                size,
                baseUri -> {
                    if (statusCode != 0) {
                        baseUri.replaceQueryParam("status", statusCode);
                    }
                }
        );
        
        responseBuilder.cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, true, true));
        
        return responseBuilder.build();
    }

    @PATCH
    @Path("/{orderId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchOrder(
            @PathParam("orderId") int orderId,
            @Valid @BeanParam OrderPatchFormData formData) throws IOException {

        User currentUser = securityService.getCurrentUser().orElseThrow(() -> 
            new IllegalStateException("User should be authenticated at this point"));

        // Normalizar comentario: trim espacios en blanco (ya validado como obligatorio)
        String comment = formData.getComment() != null ? formData.getComment().trim() : null;

        Order updatedOrder = orderService.patchOrder(
                orderId,
                formData.getStatus(),
                formData.getPaymentAction(),
                formData.getImageInputStream(),
                formData.getRating(),
                comment,
                FRONTEND_BASE_URL,
                LocaleContextHolder.getLocale(),
                currentUser
        );

        return Response.ok(OrderDto.fromOrder(uriInfo, updatedOrder))
                .cacheControl(CacheUtils.createCacheControl(0, true, true, true, true))
                .build();
    }

}
