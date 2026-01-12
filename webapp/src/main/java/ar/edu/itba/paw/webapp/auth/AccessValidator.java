package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AccessValidator {

    OrderService orderService;
    UserService userService;
    ChefService chefService;
    DishService dishService;

    @Autowired
    public AccessValidator(OrderService orderService, UserService userService, ChefService chefService,
            DishService dishService) {
        this.orderService = orderService;
        this.userService = userService;
        this.chefService = chefService;
        this.dishService = dishService;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName();
        User user = userService.findByMail(mail).orElse(null);
        if (user != null && user.isIsChef()) {
            final int userId = user.getId();
            return chefService.findChefById(userId).orElseThrow(() -> new ChefNotFoundException(userId));
        }
        return user;
    }

    public boolean orderBelongs(int id) {
        Optional<Order> optional = orderService.getOrderById(id);
        if (optional.isPresent()) {
            return optional.get().getUser().getId() == getCurrentUser().getId();
        }
        return false;
    }

    public boolean orderBelongsAndFinished(int id) {
        Optional<Order> optional = orderService.getOrderById(id);
        if (optional.isPresent()) {
            Order o = optional.get();
            return o.getUser().getId() == getCurrentUser().getId()
                    && o.getStatus().getCode() == OrderStatus.READY_FOR_PICKUP.getCode();
        }
        return false;
    }

    public boolean saleBelongs(int id) {
        Optional<Order> optional = orderService.getOrderById(id);
        if (optional.isPresent()) {
            return optional.get().getChef().getId() == getCurrentUser().getId();
        }
        return false;
    }

    public boolean orderOrSaleBelongs(int id) {
        Optional<Order> optional = orderService.getOrderById(id);
        if (optional.isPresent()) {
            Order order = optional.get();
            User currentUser = getCurrentUser();
            // Permite acceso si el usuario es el comprador o el chef es el vendedor
            return order.getUser().getId() == currentUser.getId() ||
                    order.getChef().getId() == currentUser.getId();
        }
        return false;
    }

    public boolean dishBelongs(int idDish) {
        Optional<Dish> optional = dishService.getDishById(idDish);
        if (optional.isPresent()) {
            return optional.get().getChef().getId() == getCurrentUser().getId();
        }
        return false;
    }

    public boolean userBelongs(int idUser) {
        User currentUser = getCurrentUser();
        return currentUser != null && currentUser.getId() == idUser;
    }

    public boolean chefBelongs(int chefId) {
        User currentUser = getCurrentUser();
        return currentUser != null && currentUser.getId() == chefId;
    }

    /**
     * Validates that the current authenticated user can access orders counts for the specified chef.
     * Only the chef themselves can access their order counts.
     */
    public boolean chefCanAccessOrderCounts(int chefId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return false;
        }
        // Check if current user is a chef and matches the chefId
        if (currentUser.isIsChef() && currentUser.getId() == chefId) {
            return true;
        }
        return false;
    }

    /**
     * Validates that the current authenticated user can upload payment receipt for an order.
     * Only the buyer (order owner) can upload payment receipt.
     */
    public boolean userCanUploadReceipt(int orderId) {
        Optional<Order> optional = orderService.getOrderById(orderId);
        if (optional.isPresent()) {
            Order order = optional.get();
            User currentUser = getCurrentUser();
            return currentUser != null && order.getUser() != null 
                    && order.getUser().getId() == currentUser.getId();
        }
        return false;
    }

    /**
     * Validates that the current authenticated user can rate an order.
     * Only the buyer (order owner) can rate an order.
     */
    public boolean userCanRateOrder(int orderId) {
        Optional<Order> optional = orderService.getOrderById(orderId);
        if (optional.isPresent()) {
            Order order = optional.get();
            User currentUser = getCurrentUser();
            return currentUser != null && order.getUser() != null 
                    && order.getUser().getId() == currentUser.getId();
        }
        return false;
    }

    /**
     * Validates that the current authenticated chef can update order status or reject payment.
     */
    public boolean chefCanUpdateOrder(int orderId) {
        Optional<Order> optional = orderService.getOrderById(orderId);
        if (optional.isPresent()) {
            Order order = optional.get();
            User currentUser = getCurrentUser();
            return currentUser != null && order.getChef() != null 
                    && order.getChef().getId() == currentUser.getId();
        }
        return false;
    }

    /**
     * Validates that the current authenticated user is a chef.
     */
    public boolean isChef() {
        User currentUser = getCurrentUser();
        return currentUser != null && currentUser.isIsChef();
    }
}
