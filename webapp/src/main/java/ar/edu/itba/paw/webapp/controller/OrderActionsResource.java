package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CreateOrderRequest;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.CreateOrderRequestForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;

@Component
@Path("/api/orders")
public class OrderActionsResource {

    private final OrderService orderService;
    private final SecurityService securityService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public OrderActionsResource(OrderService orderService, SecurityService securityService) {
        this.orderService = orderService;
        this.securityService = securityService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createOrder(@Valid @NotNull CreateOrderRequestForm req) {
        User currentUser = securityService.getCurrentUser().orElseThrow(() ->
            new IllegalStateException("User should be authenticated at this point"));

        CreateOrderRequest request = new CreateOrderRequest();
        request.setChefId(req.getChefId());
        request.setDishIds(req.getDishIds());
        request.setQuantities(req.getQuantities());
        request.setPaymentMethod(req.getPaymentMethod());
        request.setBaseUrl("http://pawserver.it.itba.edu.ar/paw-2024a-03");
        request.setLocale(LocaleContextHolder.getLocale());

        Order order = orderService.createOrder(request, currentUser);

        URI location = uriInfo.getBaseUriBuilder()
                .path("api/orders")
                .path(String.valueOf(order.getIdOrder()))
                .build();

        return Response.status(Response.Status.CREATED)
                .location(location)
                .entity(OrderDto.fromOrder(uriInfo, order))
                .build();
    }
}
