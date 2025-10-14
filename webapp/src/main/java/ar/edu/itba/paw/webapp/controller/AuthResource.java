//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.models.User;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
//import javax.ws.rs.*;
//import javax.ws.rs.core.MediaType;
//import javax.ws.rs.core.Response;
//
//// TODO: CHECK
//@Component
//@Path("/auth")
//@Produces(MediaType.APPLICATION_JSON)
//@Consumes(MediaType.APPLICATION_JSON)
//public class AuthResource {
//
//    public static class LoginRequest { public String mail; public String password; }
//    public static class RegisterRequest { public String firstName; public String lastName; public String email; public String password; public String phone; }
//
//    private final AuthenticationManager authenticationManager;
//    private final UserService userService;
//    private final PasswordEncoder passwordEncoder;
//
//    @Autowired
//    public AuthResource(AuthenticationManager authenticationManager, UserService userService, PasswordEncoder passwordEncoder) {
//        this.authenticationManager = authenticationManager;
//        this.userService = userService;
//        this.passwordEncoder = passwordEncoder;
//    }
//
//
//    // TODO: CHECK
//    @POST
//    @Path("/login")
//    public Response login(LoginRequest req) {
//        if (req == null || req.mail == null || req.password == null) {
//            return Response.status(Response.Status.BAD_REQUEST).build();
//        }
//        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.mail, req.password));
//        SecurityContextHolder.getContext().setAuthentication(auth);
//        return Response.ok().build();
//    }
//
//    // TODO: CHECK
//    @POST
//    @Path("/register")
//    public Response register(RegisterRequest req) {
//        if (req == null || req.email == null || req.password == null || req.firstName == null || req.lastName == null || req.phone == null) {
//            return Response.status(Response.Status.BAD_REQUEST).build();
//        }
//        if (!userService.mailAvailable(req.email)) {
//            return Response.status(Response.Status.CONFLICT).entity("email taken").build();
//        }
//        User u = userService.register(req.firstName, req.lastName, req.email, req.password, req.phone);
//        return Response.status(Response.Status.CREATED).build();
//    }
//
//    // TODO: CHECK
//    @POST
//    @Path("/logout")
//    public Response logout() {
//        SecurityContextHolder.clearContext();
//        return Response.noContent().build();
//    }
//}


