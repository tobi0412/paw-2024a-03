package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.PasswordResetTokenService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.PasswordResetToken;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Locale;
import java.util.Optional;

@Component
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PasswordResetResource {

    private final UserService userService;
    private final PasswordResetTokenService passwordResetTokenService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public PasswordResetResource(UserService userService, PasswordResetTokenService passwordResetTokenService, EmailService emailService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordResetTokenService = passwordResetTokenService;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    public static class ForgotPasswordRequest {
        public String email;
    }

    public static class ResetPasswordRequest {
        public String token;
        public String password;
        public String repeatPassword;
    }

    @POST
    @Path("/forgot-password")
    public Response forgotPassword(ForgotPasswordRequest req) {
        if (req == null || req.email == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        Optional<User> user = userService.findByMail(req.email);
        if (user.isPresent()) {
            PasswordResetToken token = passwordResetTokenService.createToken(user.get());
            emailService.sendPasswordResetEmail(user.get().getEmail(), token.getToken(), Locale.getDefault());
        }

        // Always return OK to prevent email enumeration
        return Response.ok().build();
    }

    @POST
    @Path("/reset-password")
    public Response resetPassword(ResetPasswordRequest req) {
        if (req == null || req.token == null || req.password == null || req.repeatPassword == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        if (!req.password.equals(req.repeatPassword)) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Passwords do not match").build();
        }

        if (!passwordResetTokenService.isValidToken(req.token)) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid or expired token").build();
        }

        Optional<PasswordResetToken> token = passwordResetTokenService.findByToken(req.token);
        if (token.isPresent()) {
            User user = token.get().getUser();
            userService.changePassword(user.getEmail(), req.password);
            passwordResetTokenService.deleteToken(req.token);
            return Response.ok().build();
        }

        return Response.status(Response.Status.BAD_REQUEST).entity("Invalid token").build();
    }
    @GET
    @Path("/validate-token")
    public Response validateToken(@QueryParam("token") String token) {
        if (token == null || !passwordResetTokenService.isValidToken(token)) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid or expired token").build();
        }
        return Response.ok().build();
    }
}
