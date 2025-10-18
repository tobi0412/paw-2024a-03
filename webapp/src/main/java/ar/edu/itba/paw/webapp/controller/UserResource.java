package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.SecurityUtils;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.dto.UserDto;
import ar.edu.itba.paw.webapp.form.UserCreateForm;
import org.glassfish.jersey.media.multipart.FormDataParam;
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
@Path("/api/users")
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

//    @GET
//    @Path("/")
//    public Response me() {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
//        return userService.findByMail(auth.getName())
//                .map(u -> Response.ok(UserDto.fromUser(uriInfo, u)).build())
//                .orElse(Response.status(Response.Status.UNAUTHORIZED).build());
//    }

    @GET
    @Path("/{userId}")
    public Response getUserById(@PathParam("userId") int userId) {
        return userService.findById(userId)
                .map(u -> Response.ok(UserDto.fromUser(uriInfo, u)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }


    @PUT
    @Path("/{userId}")
    public Response edit(@PathParam("userId") int userId,EditUserRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User u = userService.findByMail(auth.getName()).orElse(null);
        if (u == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        if (u.getId() != userId) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authorized to edit this profile\"}").build();
        }
        User edited = userService.editUser(u.getId(), req.firstName, req.lastName, req.phone);
        return Response.ok(UserDto.fromUser(uriInfo, edited)).build();
    }

   @POST
   @Path("/")
   @Consumes(MediaType.MULTIPART_FORM_DATA)
   @Produces(MediaType.APPLICATION_JSON)
   public Response create(@FormDataParam("firstName") String firstName,
                          @FormDataParam("lastName") String lastName,
                          @FormDataParam("email") String email,
                          @FormDataParam("password") String password,
                          @FormDataParam("repeatPassword") String repeatPassword,
                          @FormDataParam("phone") String phone) {

       if (!userService.mailAvailable(email)) {
           return Response.status(Response.Status.CONFLICT)
                   .entity("{\"error\": \"Email is already taken\"}")
                   .build();
       }

        if(!password.equals(repeatPassword)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Password and repeat password do not match")
                    .build();
        }


       try {
           // Create the user
           User newUser = userService.register(
               firstName,lastName,email,password,phone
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
        User user = SecurityUtils.getCurrentUser(userService);
        if (user == null || user.getId() != userId) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}").build();
        }
        if (page < 1) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Page number must be greater than 0")
                    .build();
        }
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


