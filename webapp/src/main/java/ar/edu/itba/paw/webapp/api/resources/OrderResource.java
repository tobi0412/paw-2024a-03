package ar.edu.itba.paw.webapp.api.resources;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.webapp.api.dto.OrderDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {

    private final OrderService orderService;

    @Autowired
    public OrderResource(OrderService orderService) {
        this.orderService = orderService;
    }

    @GET
    public Response listByUser(@QueryParam("userId") int userId,
                               @QueryParam("page") @DefaultValue("1") int page) {
        if (userId <= 0) {
            return Response.status(Response.Status.BAD_REQUEST).entity("userId is required").build();
        }
        // Por ahora devolvemos ordenes del usuario; la obtención de User real se hará en auth
        List<Order> orders = orderService.getOrders(null, page);
        List<OrderDto> dto = orders.stream().map(OrderDto::fromModel).collect(Collectors.toList());
        return Response.ok(dto).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") int id) {
        return orderService.getOrderById(id)
                .map(o -> Response.ok(OrderDto.fromModel(o)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


