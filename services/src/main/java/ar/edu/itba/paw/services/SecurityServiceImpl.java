package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class SecurityServiceImpl implements SecurityService {

    private final UserService userService;
    private final ChefService chefService;
    private final OrderService orderService;

    @Autowired
    public SecurityServiceImpl(UserService userService, ChefService chefService, OrderService orderService) {
        this.userService = userService;
        this.chefService = chefService;
        this.orderService = orderService;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
                String email = authentication.getName();
                return userService.findByMail(email);
            }
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Chef> getCurrentChef() {
        Optional<User> userOpt = getCurrentUser();
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        User user = userOpt.get();
        if (user.isIsChef()) {
            return chefService.findChefById(user.getId());
        }
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canEditUser(int userId) {
        Optional<User> currentUserOpt = getCurrentUser();
        if (currentUserOpt.isEmpty()) {
            return false;
        }
        User currentUser = currentUserOpt.get();
        return currentUser.getId() == userId;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canAccessChefDishes(int chefId) {
        Optional<User> currentUserOpt = getCurrentUser();
        if (currentUserOpt.isEmpty()) {
            return false;
        }
        User currentUser = currentUserOpt.get();
        return currentUser.getId() == chefId;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canChefUpdateOrder(int orderId) {
        Optional<Chef> currentChefOpt = getCurrentChef();
        if (currentChefOpt.isEmpty()) {
            return false;
        }
        Chef currentChef = currentChefOpt.get();
        Optional<Order> orderOpt = orderService.getOrderById(orderId);
        if (orderOpt.isEmpty()) {
            return false;
        }
        Order order = orderOpt.get();
        return order.getChef().getId() == currentChef.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> getOrderIfAccessible(int orderId) {
        Optional<Order> orderOpt = orderService.getOrderById(orderId);
        if (orderOpt.isEmpty()) {
            return Optional.empty();
        }
        Order order = orderOpt.get();
        
        Optional<User> currentUserOpt = getCurrentUser();
        if (currentUserOpt.isEmpty()) {
            return Optional.empty();
        }
        User currentUser = currentUserOpt.get();
        
        // User can access if they are the order owner or the chef
        if (order.getUser().getId() == currentUser.getId() || 
            (order.getChef() != null && order.getChef().getId() == currentUser.getId())) {
            return orderOpt;
        }
        
        return Optional.empty();
    }
}

