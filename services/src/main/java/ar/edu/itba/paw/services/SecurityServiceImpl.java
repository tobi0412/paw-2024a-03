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
}

