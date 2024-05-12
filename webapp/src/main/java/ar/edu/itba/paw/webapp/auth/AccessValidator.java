package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Order;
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
    @Autowired
    public AccessValidator(OrderService orderService, UserService userService, ChefService chefService){
        this.orderService = orderService;
        this.userService = userService;
        this.chefService = chefService;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName();
        User user = userService.findByMail(mail).orElse(null);
        if(user != null && user.isIsChef()){
            return chefService.findChefById(user.getId()).orElseThrow(ChefNotFoundException::new);
        }
        return user;
    }
    public boolean orderBelongs(int id){
        System.out.println();
        Optional<Order> optional = orderService.getOrderById(id);
        if(optional.isPresent()){
            return optional.get().getUser() == getCurrentUser().getId();
        }
        return false;
    }
    public boolean saleBelongs(int id){
        System.out.println();
        Optional<Order> optional = orderService.getOrderById(id);
        if(optional.isPresent()){
            return optional.get().getChef() == getCurrentUser().getId();
        }
        return false;
    }
}
