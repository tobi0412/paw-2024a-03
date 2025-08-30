//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.OrderService;
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.models.Order;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.webapp.dto.DishDto;
//import ar.edu.itba.paw.webapp.dto.OrderDto;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.ws.rs.*;
//import javax.ws.rs.core.*;
//import java.net.URI;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Component
//@Path("/api/orders")
//public class OrderResource {
//
//    private final OrderService orderService;
//    private final UserService userService;
//
//    @Autowired
//    public OrderResource(OrderService orderService, UserService userService) {
//        this.orderService = orderService;
//        this.userService = userService;
//    }
//
//    @Context
//    private UriInfo uriInfo;
//
//
//    //orders (not sales)
//    @GET
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response listByUser(@QueryParam("userId") int userId,
//                               @QueryParam("page") @DefaultValue("1") int page,
//                               @QueryParam("size") @DefaultValue("16") final int size) {
//        //todo ver cómo obtenemos el userId
//        if (userId <= 0) {
//            return Response.status(Response.Status.BAD_REQUEST).entity("userId is required").build();
//        }
//        User user = userService.findById(userId).orElse(null);
//        // Validate pagination parameters
//        if (page < 1) {
//            return Response.status(Response.Status.BAD_REQUEST)
//                    .entity("Page number must be greater than 0")
//                    .build();
//        }
//
//        // todo Por ahora devolvemos ordenes del usuario; la obtención de User real se hará en auth
//        List<Order> listOrders = orderService.getOrders(user, page, size);
//
//        List<OrderDto> orders = listOrders.stream().map(o -> OrderDto.fromOrder(uriInfo, o)).collect(Collectors.toList());
//
//        //Get total count for pagination metadata
//        long totalElements = orderService.getTotalOrdersCount(user);
//        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size;
//
//        // Build pagination links
//        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");
//
//        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
//        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();
//
//        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<OrderDto>>(orders) {})
//                .header("X-Total-Count", totalElements)
//                .header("X-Total-Pages", totalPages)
//                .header("X-Current-Page", page)
//                .header("X-Page-Size", size)
//                .link(firstPageUri, "first")
//                .link(lastPageUri, "last");
//
//        // Add previous page link if not on first page
//        if (page > 1) {
//            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
//            responseBuilder.link(prevPageUri, "prev");
//        }
//
//        // Add next page link if not on last page
//        if (page < totalPages) {
//            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
//            responseBuilder.link(nextPageUri, "next");
//        }
//
//        return responseBuilder.build();
//    }
//
//    @GET
//    @Path("/{id}")
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response getById(@PathParam("id") int id) {
//        return orderService.getOrderById(id)
//                .map(o -> Response.ok(OrderDto.fromOrder(uriInfo, o)).build())
//                .orElse(Response.status(Response.Status.NOT_FOUND).build());
//    }
//}
//
//
