package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
//import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.models.Dish;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.validation.Valid;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

import org.springframework.security.core.context.SecurityContextHolder;


@Controller
public class DishController extends MainAbstractController {

/*    private final DishService dish_service;
    private final CategoryService category_service;
    private final NeighborhoodService neighborhood_service;
    private final ImageService image_service;
    @Autowired
    @Qualifier("userServiceImpl")
    private final UserService user_service;

    private final OrderService order_service;
    private final OrderDetailsService order_details_service;
    private final EmailService email_service;
    private final ChefService chef_service;*/


    // En algún método de tu controlador
    PawUserDetails user_details;


    @Autowired
    public DishController(@Qualifier("userServiceImpl") final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
        super(user_service, dish_service, image_service, category_service, neighborhood_service, order_service, order_details_service, email_service, chef_service);
    }


    @RequestMapping(method = RequestMethod.POST, path = "/dish/createDish")
    public ModelAndView createDish(@Valid @ModelAttribute("dishform") DishForm form,
                                   final BindingResult errors) throws IOException {
        if (errors.hasErrors()) {
            return createDish(form);
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName(); // Nombre de usuario, en este caso el email

        Optional<User> u = user_service.findByMail(mail);
        User user = u.get();
        byte[] fileBytes = convertMultipartFileToByteArray(form.getImage());
        int fk_image = image_service.uploadImage(fileBytes);
        final Dish dish = dish_service.create(form.getName(), form.getCategory(), form.getDescription(), form.getStock(), true, form.getPrice(), form.getStep(), fk_image, user.getId());
        return showSelectedDish(dish.getId());
    }

    //Dish
    @RequestMapping(method = RequestMethod.GET, path = "/dish/createDish")
    public ModelAndView createDish(@ModelAttribute("dishform") DishForm form) {

        final ModelAndView mav = new ModelAndView("helloworld/createDish");
        List<Category> categories = category_service.getCategories();
        mav.addObject("categories", categories);

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        return mav;
    }

    //Dish
    @RequestMapping(method = RequestMethod.GET, path = "/dish/showSelectedDish/{dishId:\\d+}")
    public ModelAndView showSelectedDish(@PathVariable("dishId") int dishId) {

        final ModelAndView mav = new ModelAndView("helloworld/showSelectedDish");

        Optional<Dish> dishOptional = dish_service.getDishById(dishId);
        if (dishOptional.isPresent()) {
            Dish dish = dishOptional.get();
            mav.addObject("dish", dish);
            List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
            mav.addObject("neighborhoods", neighborhoods);
            Optional<User> opt_chef = user_service.findById(dish.getFk_user());
            if (opt_chef.isPresent()) {
                User chef = opt_chef.get();
                mav.addObject("chef", chef);
            }
        } else {
            mav.addObject("errorMessage", "El plato seleccionado no esta disponible.");
        }
        return mav;
    }
}