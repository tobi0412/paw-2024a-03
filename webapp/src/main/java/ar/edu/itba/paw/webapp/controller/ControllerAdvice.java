package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ModelAttribute;

@org.springframework.web.bind.annotation.ControllerAdvice
public class ControllerAdvice {

    private final UserService user_service;

    private final ChefService chef_service;
    @Autowired
    public ControllerAdvice(UserService user_service,ChefService chef_service){
        this.user_service = user_service;
        this.chef_service = chef_service;
    }

    @ModelAttribute("currentUser")
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName();
        User user = user_service.findByMail(mail).orElseGet(()-> null);
        if(user != null && user.isIs_chef()){
            return chef_service.findChefById(user.getId()).orElseThrow(ChefNotFoundException::new);
        }
        return user;
    }
}
