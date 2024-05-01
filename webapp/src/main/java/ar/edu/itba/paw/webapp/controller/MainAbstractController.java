package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;

@Controller
public abstract class MainAbstractController {
    protected final DishService dish_service;
    protected final CategoryService category_service;
    protected final NeighborhoodService neighborhood_service;
    protected final ImageService image_service;
    @Autowired
    @Qualifier("userServiceImpl")
    protected final UserService user_service;

    protected final OrderService order_service;
    protected final OrderDetailsService order_details_service;
    protected final EmailService email_service;
    protected final ChefService chef_service;



    @Autowired
    public MainAbstractController(@Qualifier("userServiceImpl") final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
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
}
