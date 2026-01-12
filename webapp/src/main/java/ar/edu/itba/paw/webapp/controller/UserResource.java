package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.ValidationService;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.dto.UserDto;
import ar.edu.itba.paw.webapp.form.EditUserForm;
import ar.edu.itba.paw.webapp.form.PasswordResetRequestForm;
import ar.edu.itba.paw.webapp.form.PasswordResetTokenRequestForm;
import ar.edu.itba.paw.webapp.form.UserCreateFormData;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

@Component
@Path("/api/users")
public class UserResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente

    // DTO de respuesta (no es un Form de entrada)
    public static class TokenValidationResponse {
        public int userId;
        public boolean valid;

        public TokenValidationResponse(int userId, boolean valid) {
            this.userId = userId;
            this.valid = valid;
        }
    }


    private final UserService userService;
    private final SecurityService securityService;
    private final PasswordResetService passwordResetService;
    private final ValidationService validationService;
    private final OrderService orderService;
    private final PaginationService paginationService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public UserResource(UserService userService, SecurityService securityService, 
            PasswordResetService passwordResetService, ValidationService validationService,
            OrderService orderService, PaginationService paginationService) {
        this.userService = userService;
        this.securityService = securityService;
        this.passwordResetService = passwordResetService;
        this.validationService = validationService;
        this.orderService = orderService;
        this.paginationService = paginationService;
    }

    @GET
    @Path("/{userId}")
    public Response getUserById(@PathParam("userId") int userId, @Context Request request) {
        java.util.Optional<User> userOpt = userService.findById(userId);

        if (userOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        User user = userOpt.get();

        // Cache condicional: generar ETag basado en el usuario
        String etagValue = CacheUtils.buildEtagForObject(user, "user-" + userId);
        EntityTag etag = new EntityTag(etagValue);

        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, true, false, false))
                    .build();
        }

        // Retornar el usuario con headers de cache (privado porque está autenticado)
        return Response.ok(UserDto.fromUser(uriInfo, user))
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, true, false, false))
                .build();
    }

    @PUT
    @Path("/{userId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response edit(@PathParam("userId") int userId, @Valid @NotNull EditUserForm req) {
        try {
            User edited = userService.editUser(userId, req.getFirstName(), req.getLastName(), req.getPhone());
            if (edited == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"User not found\"}")
                        .build();
            }
            return Response.ok(UserDto.fromUser(uriInfo, edited)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error updating user: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    // POST /api/users - Crear nuevo usuario (registro)
    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(@Valid @BeanParam UserCreateFormData formData) {
        // Validate email availability (business validation, not input validation)
        if (!validationService.validateEmailAvailability(formData.getEmail())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"Email is already taken\"}")
                    .build();
        }

            User newUser = userService.register(
                    formData.getFirstName(), formData.getLastName(), formData.getEmail(), 
                    formData.getPassword(), formData.getPhone());

            return Response.status(Response.Status.CREATED)
                    .entity(UserDto.fromUser(uriInfo, newUser))
                    .location(uriInfo.getAbsolutePathBuilder()
                            .path(String.valueOf(newUser.getId()))
                            .build())
                    .build();

    }

    // PATCH /api/users/{userId} - Resetear contraseña usando token
    @PATCH
    @Path("/{userId}")
    @Consumes(CustomMediaType.APPLICATION_USERS_PASSWORD_RESET)
    @Produces(MediaType.APPLICATION_JSON)
    public Response resetPassword(@PathParam("userId") int userId, @Valid @NotNull PasswordResetRequestForm req) {
        try {
            passwordResetService.resetPassword(userId, req.getToken(), req.getPassword());
            return Response.ok()
                    .entity("{\"message\": \"Password reset successfully\"}")
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error resetting password: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    // POST /api/users - Solicitar reset de contraseña (forgot password)
    @POST
    @Path("/")
    @Consumes(CustomMediaType.APPLICATION_USERS_PASSWORD_RESET_REQUEST)
    @Produces(MediaType.APPLICATION_JSON)
    public Response requestPasswordReset(@Valid @NotNull PasswordResetTokenRequestForm req) {
        passwordResetService.requestPasswordReset(req.getEmail(), LocaleContextHolder.getLocale());

        // Always return OK to prevent email enumeration
        return Response.ok()
                .entity("{\"message\": \"If the email exists, a reset link will be sent\"}")
                .build();
    }

    // GET /api/users?token=xxx - Validar token y obtener userId
    @GET
    @Path("/")
    @Produces(CustomMediaType.APPLICATION_USERS_TOKEN_VALIDATION)
    public Response validatePasswordResetToken(@QueryParam("token") @NotBlank(message = "Token is required") String token) {
        java.util.Optional<PasswordResetService.TokenValidationResult> resultOpt = passwordResetService.validateToken(token);
        if (resultOpt.isPresent()) {
            PasswordResetService.TokenValidationResult result = resultOpt.get();
            TokenValidationResponse response = new TokenValidationResponse(result.getUserId(), result.isValid());
            return Response.ok(response).build();
        }

        return Response.status(Response.Status.BAD_REQUEST)
                .entity("{\"error\": \"Invalid or expired token\", \"valid\": false}")
                .build();
    }

    /**
     * GET /api/users/{userId}/orders
     * Lista órdenes del usuario (comprador).
     * - status: código de OrderStatus (0 = todos los estados)
     */
    @GET
    @Path("/{userId}/orders")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listUserOrders(@PathParam("userId") int userId,
                                   @QueryParam("status") @DefaultValue("0") int statusCode,
                                   @QueryParam("page") @DefaultValue("1") int page,
                                   @QueryParam("size") @DefaultValue("16") int size,
                                   @Context Request request) {
        // Validar paginación
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(page, size);
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        User user = securityService.getCurrentUser().orElseThrow(() -> 
            new IllegalStateException("User should be authenticated at this point"));

        OrderStatus orderStatus = orderService.parseOrderStatusFilter(statusCode);

        List<OrderDto> orderDtos =  orderService.getOrdersWithDetails(user, orderStatus, page, size).stream()
                .map(o -> OrderDto.fromOrder(uriInfo, o))
                .collect(Collectors.toList());

        // Construir respuesta paginada con links HATEOAS
        Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                uriInfo,
                orderDtos,
                orderService.getTotalOrdersCount(user, orderStatus),
                page,
                size,
                baseUri -> {
                    if (statusCode != 0) {
                        baseUri.replaceQueryParam("status", statusCode);
                    }
                }
        );

        // No cachear órdenes para asegurar estado actualizado
        responseBuilder.cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, true, true));

        return responseBuilder.build();
    }

}
