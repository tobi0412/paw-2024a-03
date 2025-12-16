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
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.ws.rs.core.GenericEntity;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;

@Component
@Path("/api/users")
public class UserResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente

    public static class EditUserRequest {
        private String firstName;
        private String lastName;
        private String phone;

        public EditUserRequest() {
            // Constructor por defecto necesario para deserialización JSON
        }

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
    }

    public static class PasswordResetRequest {
        public String token;
        public String password;
        public String repeatPassword;

        public PasswordResetRequest() {
            // Constructor por defecto necesario para deserialización JSON
        }
    }

    public static class PasswordResetTokenRequest {
        public String email;

        public PasswordResetTokenRequest() {
            // Constructor por defecto necesario para deserialización JSON
        }
    }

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

    // @GET
    // @Path("/")
    // public Response me() {
    // Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    // if (auth == null) return
    // Response.status(Response.Status.UNAUTHORIZED).build();
    // return userService.findByMail(auth.getName())
    // .map(u -> Response.ok(UserDto.fromUser(uriInfo, u)).build())
    // .orElse(Response.status(Response.Status.UNAUTHORIZED).build());
    // }

    @GET
    @Path("/{userId}/orders")
    @Produces(MediaType.APPLICATION_JSON)
    @PreAuthorize("@accessValidator.userBelongs(#userId)")
    public Response listUserOrders(@PathParam("userId") int userId,
            @QueryParam("status") @DefaultValue("0") int status,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("16") final int size,
            @Context Request request) {
        // Check authorization
        if (!securityService.canEditUser(userId)) {
            return Response.status(Response.Status.FORBIDDEN).entity("{\"error\": \"Access denied\"}")
                    .build();
        }
        
        // Validate pagination
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(page, size);
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        // Map status code to OrderStatus enum (0 = all orders)
        OrderStatus orderStatus = null;
        if (status != 0) {
            Optional<OrderStatus> statusOpt = orderService.getOrderStatusByCode(status);
            if (statusOpt.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid status code")
                        .build();
            }
            orderStatus = statusOpt.get();
        }

        // Get orders with details, filtered by status if specified
        java.util.Optional<User> userOpt = securityService.getCurrentUser();
        if (userOpt.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        User user = userOpt.get();
        
        List<Order> orders = orderService.getOrdersWithDetails(user, orderStatus, page, size);

        List<OrderDto> orderDtos = orders.stream()
                .map(o -> OrderDto.fromOrder(uriInfo, o))
                .collect(Collectors.toList());

        // Get total count for pagination metadata
        long totalElements = orderService.getTotalOrdersCount(user, orderStatus);
        long totalPages = paginationService.calculateTotalPages(totalElements, size);

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder()
                .replaceQueryParam("page")
                .replaceQueryParam("status");

        if (status != 0) {
            baseUri.queryParam("status", status);
        }

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<OrderDto>>(orderDtos) {
        })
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

        // No cachear órdenes para asegurar estado actualizado
        responseBuilder.cacheControl(CacheUtils.createCacheControl(0, true, false, true, true));

        return responseBuilder.build();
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
    public Response edit(@PathParam("userId") int userId, EditUserRequest req) {
        // Check authorization
        if (!securityService.canEditUser(userId)) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"User not authorized to edit this profile\"}")
                    .build();
        }

        // Validar que el request tenga los campos necesarios
        if (req == null || req.firstName == null || req.lastName == null || req.phone == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Missing required fields: firstName, lastName, phone\"}")
                    .build();
        }

        try {
            User edited = userService.editUser(userId, req.firstName, req.lastName, req.phone);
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
    public Response create(@FormDataParam("firstName") String firstName,
            @FormDataParam("lastName") String lastName,
            @FormDataParam("email") String email,
            @FormDataParam("password") String password,
            @FormDataParam("repeatPassword") String repeatPassword,
            @FormDataParam("phone") String phone) {

        // Validate email availability
        if (!validationService.validateEmailAvailability(email)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"Email is already taken\"}")
                    .build();
        }

        // Validate password match
        ValidationService.ValidationResult passwordValidation = validationService.validatePasswordMatch(password, repeatPassword);
        if (!passwordValidation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + passwordValidation.getErrorMessage() + "\"}")
                    .build();
        }

        try {
            // Create the user
            User newUser = userService.register(
                    firstName, lastName, email, password, phone);

            // Validate that the user was created with a valid ID
            if (newUser == null || newUser.getId() <= 0) {
                throw new IllegalStateException("User registration failed - invalid user ID");
            }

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
                    .entity("{\"error\": \"Error creating user: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    // PATCH /api/users/{userId} - Resetear contraseña usando token
    @PATCH
    @Path("/{userId}")
    @Consumes(CustomMediaType.APPLICATION_USERS_PASSWORD_RESET)
    @Produces(MediaType.APPLICATION_JSON)
    public Response resetPassword(@PathParam("userId") int userId, PasswordResetRequest req) {
        if (req == null || req.token == null || req.password == null || req.repeatPassword == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Missing required fields: token, password, repeatPassword\"}")
                    .build();
        }

        // Validate password match
        ValidationService.ValidationResult passwordValidation = validationService.validatePasswordMatch(req.password, req.repeatPassword);
        if (!passwordValidation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + passwordValidation.getErrorMessage() + "\"}")
                    .build();
        }

        try {
            passwordResetService.resetPassword(userId, req.token, req.password);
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
    public Response requestPasswordReset(PasswordResetTokenRequest req) {
        if (req == null || req.email == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Email is required\"}")
                    .build();
        }

        passwordResetService.requestPasswordReset(req.email, LocaleContextHolder.getLocale());

        // Always return OK to prevent email enumeration
        return Response.ok()
                .entity("{\"message\": \"If the email exists, a reset link will be sent\"}")
                .build();
    }

    // GET /api/users?token=xxx - Validar token y obtener userId
    @GET
    @Path("/")
    @Produces(CustomMediaType.APPLICATION_USERS_TOKEN_VALIDATION)
    public Response validatePasswordResetToken(@QueryParam("token") String token) {
        if (token == null || token.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Token is required\", \"valid\": false}")
                    .build();
        }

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

}
