package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.dto.UserDto;
import ar.edu.itba.paw.webapp.form.UserCreateForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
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

    @GET
    @Path("/")
    public Response me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        return userService.findByMail(auth.getName())
                .map(u -> Response.ok(UserDto.fromUser(uriInfo, u)).build())
                .orElse(Response.status(Response.Status.UNAUTHORIZED).build());
    }

    //todo: revisar
    @PUT
    @Path("/")
    public Response edit(EditUserRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User u = userService.findByMail(auth.getName()).orElse(null);
        if (u == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User edited = userService.editUser(u.getId(), req.firstName, req.lastName, req.phone);
        return Response.ok(UserDto.fromUser(uriInfo, edited)).build();
    }

   @POST
   @Path("/")
   @Consumes(MediaType.APPLICATION_JSON)
   @Produces(MediaType.APPLICATION_JSON)
   public Response create(@Valid UserCreateForm form) {
       if (form == null) {
           return Response.status(Response.Status.BAD_REQUEST)
                   .entity("Request body is required")
                   .build();
       }

       // Check if email is available
       if (!userService.mailAvailable(form.getEmail())) {
           return Response.status(Response.Status.CONFLICT)
                   .entity("Email is already taken")
                   .build();
       }

       try {
           // Create the user
           User newUser = userService.register(
               form.getFirstName(), 
               form.getLastName(), 
               form.getEmail(), 
               form.getPassword(), 
               form.getPhone()
           );

           // Create the URI for the created resource
           URI location = uriInfo.getAbsolutePathBuilder()
                   .path(String.valueOf(newUser.getId()))
                   .build();

           // Return the created user with location header
           return Response.status(Response.Status.CREATED)
                   .entity(UserDto.fromUser(uriInfo, newUser))
                   .location(location)
                   .build();

       } catch (Exception e) {
           return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                   .entity("Error creating user: " + e.getMessage())
                   .build();
       }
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
}


