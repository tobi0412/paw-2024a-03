package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
public abstract class MainAbstractController {
    private final static Logger LOGGER = LoggerFactory.getLogger(MainAbstractController.class);
    protected final DishService dish_service;
    protected final CategoryService category_service;
    protected final NeighborhoodService neighborhood_service;
    protected final ImageService image_service;
    protected final UserService user_service;
    protected final OrderService order_service;
    protected final OrderDetailsService order_details_service;
    protected final EmailService email_service;
    protected final ChefService chef_service;

    protected int current_page = 1;

    @Autowired
    public MainAbstractController(final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
        this.dish_service = dish_service;
        this.category_service = category_service;
        this.neighborhood_service = neighborhood_service;
        this.image_service = image_service;
        this.order_service = order_service;
        this.order_details_service = order_details_service;
        this.user_service = user_service;
        this.email_service = email_service;
        this.chef_service = chef_service;
//        user_details = (PawUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public DishService getDish_service() {
        return dish_service;
    }

    public CategoryService getCategory_service() {
        return category_service;
    }

    public NeighborhoodService getNeighborhood_service() {
        return neighborhood_service;
    }

    public ImageService getImage_service() {
        return image_service;
    }

    public UserService getUser_service() {
        return user_service;
    }

    public OrderService getOrder_service() {
        return order_service;
    }

    public OrderDetailsService getOrder_details_service() {
        return order_details_service;
    }

    public EmailService getEmail_service() {
        return email_service;
    }

    public ChefService getChef_service() {
        return chef_service;
    }

    protected byte[] convertMultipartFileToByteArray(MultipartFile file) throws IOException {
        return file.getBytes();
    }

    @ModelAttribute("currentUser")
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName();
        User user = user_service.findByMail(mail).orElseGet(()-> null);
        if(user != null && user.isIs_chef()){
            LOGGER.atDebug().setMessage("The user {} is chef").addArgument(user.getName()).log();
            return chef_service.findChefById(user.getId()).orElseThrow(ChefNotFoundException::new);
        }
        return user;
    }
}
