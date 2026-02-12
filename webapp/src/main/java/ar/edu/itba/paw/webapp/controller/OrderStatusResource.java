package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.exceptions.OrderStatusNotFoundException;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.webapp.dto.OrderStatusDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/order-status")
@Produces(MediaType.APPLICATION_JSON)
public class OrderStatusResource {

    private final OrderService orderService;

    @Autowired
    public OrderStatusResource(OrderService orderService) {
        this.orderService = orderService;
    }

    @GET
    public Response list() {
        List<OrderStatusDto> status = orderService.getAllOrderStatuses().stream()
                .map(OrderStatusDto::from)
                .collect(Collectors.toList());
        return Response.ok(status).build();
    }

    @GET
    @Path("/{status}")
    public Response getByStatus(@PathParam("status") String status) {
        OrderStatus orderStatus = orderService.getOrderStatusByValue(status)
                .orElseThrow(() -> new OrderStatusNotFoundException(status));
        return Response.ok(OrderStatusDto.from(orderStatus)).build();
    }
}