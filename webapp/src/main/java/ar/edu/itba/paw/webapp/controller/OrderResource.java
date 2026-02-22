package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.CreateOrderRequestForm;
import ar.edu.itba.paw.webapp.form.OrderPatchFormData;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.util.List;

@Component
@Path("/api/orders")
public class OrderResource {

    private static final String FRONTEND_BASE_URL = "http://pawserver.it.itba.edu.ar/paw-2024a-03";

    private final OrderService orderService;

    @Autowired
    public OrderResource(OrderService orderService) {
        this.orderService = orderService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/{orderId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOrderById(@PathParam("orderId") int orderId, @Context Request request) {
        OrderDto orderDto = OrderDto.fromOrder(uriInfo, orderService.getOrderByIdWithDetailOrThrow(orderId));

        return Response.ok(orderDto).build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createOrder(@Valid CreateOrderRequestForm formData) {
        Order createdOrder = orderService.createOrder(
                formData.getChefId(),
                formData.getDishIds(),
                formData.getQuantities(),
                formData.getPaymentMethod(),
                FRONTEND_BASE_URL,
                LocaleContextHolder.getLocale());

        return Response
                .created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(createdOrder.getIdOrder())).build())
                .entity(OrderDto.fromOrder(uriInfo, createdOrder))
                .build();
    }

    @PATCH
    @Path("/{orderId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchOrder(
            @PathParam("orderId") int orderId,
            @Valid @BeanParam OrderPatchFormData formData) throws IOException {

        Order updatedOrder = orderService.patchOrder(
                orderId,
                formData.getStatus(),
                formData.getPaymentAction(),
                formData.getImageInputStream(),
                formData.getRating(),
                formData.getComment(),
                FRONTEND_BASE_URL,
                LocaleContextHolder.getLocale());

        return Response.ok(OrderDto.fromOrder(uriInfo, updatedOrder)).build();
    }

}
