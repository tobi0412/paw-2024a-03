package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.dto.UserDto;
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
@Path("/api/user")
public class  UserResource {

    public static class EditUserRequest { public String firstName; public String lastName; public String phone; }

    private final UserService userService;
    private final OrderService orderService;
    private final ChefService chefService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public UserResource(UserService userService, OrderService orderService, ChefService chefService) {
        this.userService = userService;
        this.orderService = orderService;
        this.chefService = chefService;
    }

    //todo: revisar tobi
    @GET
    @Path("/")
    public Response me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        return userService.findByMail(auth.getName())
                .map(u -> Response.ok(UserDto.fromUser(u)).build())
                .orElse(Response.status(Response.Status.UNAUTHORIZED).build());
    }

    //todo: revisar tobi
    @PUT
    @Path("/")
    public Response edit(EditUserRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User u = userService.findByMail(auth.getName()).orElse(null);
        if (u == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User edited = userService.editUser(u.getId(), req.firstName, req.lastName, req.phone);
        return Response.ok(UserDto.fromUser(edited)).build();
    }

    //orders
    @GET
    @Path("/{userId}/orders")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listByUser(@PathParam("userId") int userId,
                               @QueryParam("page") @DefaultValue("1") int page,
                               @QueryParam("size") @DefaultValue("16") final int size) {
        //todo ver cómo obtenemos el userId
        if (userId <= 0) {
            return Response.status(Response.Status.BAD_REQUEST).entity("userId is required").build();
        }
        User user = userService.findById(userId).orElse(null);
        // Validate pagination parameters
        if (page < 1) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Page number must be greater than 0")
                    .build();
        }

        // todo Por ahora devolvemos ordenes del usuario; la obtención de User real se hará en auth
        List<Order> listOrders = orderService.getOrders(user, page, size);

        List<OrderDto> orders = listOrders.stream().map(o -> OrderDto.fromOrder(uriInfo, o)).collect(Collectors.toList());

        //Get total count for pagination metadata
        long totalElements = orderService.getTotalOrdersCount(user);
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size;

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<OrderDto>>(orders) {})
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");

        // Add previous page link if not on first page
        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }

        // Add next page link if not on last page
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }

        return responseBuilder.build();
    }

    @GET
    @Path("/orders/{orderId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("orderId") int orderId) {
        return orderService.getOrderById(orderId)
                .map(o -> Response.ok(OrderDto.fromOrder(uriInfo, o)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    //reviews
    @POST
    @Path("/orders/{orderId}")
    @Consumes(CustomMediaType.APPLICATION_ORDERS_RATE)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rateOrder(@PathParam("orderId") int orderId, @Valid  @NotNull RatingForm ratingForm) {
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


