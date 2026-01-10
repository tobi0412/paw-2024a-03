package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.SecurityUtils;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.CreateOrderRequestForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.logging.Logger;

@Component
@Path("/api/orders")
public class OrderActionsResource {

    private final OrderService orderService;
    private final UserService userService;
    private final ChefService chefService;
    private final DishService dishService;

    @Context
    private UriInfo uriInfo;

    private Logger logger = Logger.getLogger(OrderActionsResource.class.getName());

    @Autowired
    public OrderActionsResource(OrderService orderService, UserService userService, ChefService chefService,
            DishService dishService) {
        this.orderService = orderService;
        this.userService = userService;
        this.chefService = chefService;
        this.dishService = dishService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createOrder(@Valid @NotNull CreateOrderRequestForm req) {
        User user = SecurityUtils.getCurrentUser(userService);
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"User not authenticated\"}")
                    .build();
        }

        // Validate chef exists (business validation, not input validation)
        Chef chef = chefService.findChefById(req.getChefId()).orElse(null);
        if (chef == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"invalid chefId\"}")
                    .build();
        }

        // Validar stock disponible para todos los platos antes de crear el pedido
        for (int i = 0; i < req.getDishIds().length; i++) {
            int dishId = req.getDishIds()[i];
            int quantity = req.getQuantities()[i];

            // Validate dish exists (business validation, not input validation)
            Dish dish = dishService.getDishById(dishId).orElse(null);
            if (dish == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Dish not found with ID: " + dishId + "\"}")
                        .build();
            }

            // Verificar que el plato pertenece al chef (business validation)
            if (dish.getChef().getId() != chef.getId()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Dish ID " + dishId + " does not belong to the specified chef\"}")
                        .build();
            }

            // Verificar que hay stock suficiente (business validation)
            if (dish.getStock() < quantity) {
                String dishName = dish.getName() != null ? dish.getName() : "el plato";
                String message;
                if (dish.getStock() == 0) {
                    message = "Lo sentimos, " + dishName + " ya no está disponible. El stock se ha agotado.";
                } else if (dish.getStock() == 1) {
                    message = "Lo sentimos, solo queda 1 unidad disponible de " + dishName + ". Has solicitado "
                            + quantity + ".";
                } else {
                    message = "Lo sentimos, solo quedan " + dish.getStock() + " unidades disponibles de " + dishName
                            + ". Has solicitado " + quantity + ".";
                }
                // Escapar comillas dobles para JSON
                message = message.replace("\"", "\\\"");
                dishName = dishName.replace("\"", "\\\"");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"" + message + "\", \"dishName\": \"" + dishName + "\", \"available\": "
                                + dish.getStock() + ", \"requested\": " + quantity + "}")
                        .build();
            }
        }

        // Convertir el método de pago de String a enum
        PaymentMethod paymentMethod = PaymentMethod.UNDEFINED;
        if (req.getPaymentMethod() != null) {
            Optional<PaymentMethod> methodOpt = orderService.getPaymentMethodByValue(req.getPaymentMethod());
            paymentMethod = methodOpt.orElse(PaymentMethod.UNDEFINED);
        }

        Order order;
        if (paymentMethod != null && paymentMethod != PaymentMethod.UNDEFINED) {
            order = orderService.create(user, chef, LocalDateTime.now(), req.getDishIds(), req.getQuantities(), paymentMethod);
        } else {
            order = orderService.create(user, chef, LocalDateTime.now(), req.getDishIds(), req.getQuantities());
        }

        // Enviar email al chef notificando la nueva orden
        String baseUrl = "http://pawserver.it.itba.edu.ar/paw-2024a-03";
        Locale locale = LocaleContextHolder.getLocale();
        orderService.finishOrder(order.getIdOrder(), paymentMethod, user, baseUrl, locale);

        // Construir URI del recurso creado para el header Location
        URI location = uriInfo.getBaseUriBuilder()
                .path("api/orders")
                .path(String.valueOf(order.getIdOrder()))
                .build();

        return Response.status(Response.Status.CREATED)
                .location(location)
                .entity(OrderDto.fromOrder(uriInfo, order))
                .build();
    }
}
