package ar.edu.itba.paw.webapp.api.resources;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.api.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Component
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class  UserResource {

    public static class EditUserRequest { public String firstName; public String lastName; public String phone; }

    private final UserService userService;

    @Autowired
    public UserResource(UserService userService) {
        this.userService = userService;
    }

    @GET
    @Path("/me")
    public Response me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        return userService.findByMail(auth.getName())
                .map(u -> Response.ok(UserDto.fromModel(u)).build())
                .orElse(Response.status(Response.Status.UNAUTHORIZED).build());
    }

    @PUT
    @Path("/me")
    public Response edit(EditUserRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User u = userService.findByMail(auth.getName()).orElse(null);
        if (u == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User edited = userService.editUser(u.getId(), req.firstName, req.lastName, req.phone);
        return Response.ok(UserDto.fromModel(edited)).build();
    }
}


