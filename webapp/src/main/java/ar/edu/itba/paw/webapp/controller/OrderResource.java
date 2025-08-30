package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderDetailsService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.DishDto;
import ar.edu.itba.paw.webapp.dto.OrderDetailsDto;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.RatingForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api")
public class OrderResource {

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

//todo hacer esto!
//    @GET
//    @Path("/orders/{orderId}")
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response getOrderId(@PathParam("orderId") int orderId) {
//        return orderDetailsService.getOrderDetails(orderId)
//                .stream().map(o -> Response.ok(OrderDetailsDto.fromOrderDetails(o)).build())
//                        .orElse(Response.status(Response.Status.NOT_FOUND).build());
//    }
//
////todo hacer esto!
//    @GET
//    @Path("/sales/{saleId}")
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response getSaleById(@PathParam("saleId") int saleId) {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
//        User user = userService.findByMail(auth.getName()).orElse(null);
//        if (user == null) return Response.status(Response.Status.UNAUTHORIZED).build();
//
//        return orderDetailsService.getOrderDetails(saleId)
//    }


    //reviews
    @POST
    @Path("/orders/{orderId}")
    @Consumes(CustomMediaType.APPLICATION_ORDERS_RATE)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rateOrder(@PathParam("orderId") int orderId, @Valid @NotNull RatingForm ratingForm) {
        if(ratingForm.getRating() < 1 || ratingForm.getRating() > 5) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Rate must be between 1 and 5").build();
        }

        //todo ver bien lo de auth
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User user = userService.findByMail(auth.getName()).orElse(null);
        if (user == null) return Response.status(Response.Status.UNAUTHORIZED).build();


        Order order = orderService.getOrderById(orderId).orElse(null);
        if(order == null) return Response.status(Response.Status.NOT_FOUND).build();

        chefService.rateChef(order.getChef(),ratingForm.getRating(), ratingForm.getComment(), user);
        orderService.setRated(order);

        return Response.noContent().build();
    }
}


