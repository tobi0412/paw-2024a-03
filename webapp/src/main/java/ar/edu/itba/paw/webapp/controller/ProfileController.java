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
public class ProfileController extends MainAbstractController {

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
    public ProfileController(final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
        super(user_service, dish_service, image_service, category_service, neighborhood_service, order_service, order_details_service, email_service, chef_service);
    }

    @RequestMapping(method = RequestMethod.GET, path ="/profile/registerChef")
    public ModelAndView registerChef(@ModelAttribute("ChefForm") ChefForm form) {

        final ModelAndView mav = new ModelAndView("helloworld/registerChef");

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path ="/profile/registerChef")
    public ModelAndView registerChef(@Valid @ModelAttribute("ChefForm") ChefForm form, final BindingResult errors) throws IOException {
        if(errors.hasErrors()) {
            return registerChef(form);
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName(); // Nombre de usuario, en este caso el email

        byte[] fileBytes = convertMultipartFileToByteArray(form.getImage());
        int fk_image = image_service.uploadImage(fileBytes);
        User user = getCurrentUser();
        user_service.setIsChef(user.getId());
        chef_service.registerChef(user.getId(), form.getFk_neighborhood(),form.getAddress(),fk_image,form.getDescription());
        return myProfile();
    }
    @RequestMapping(method = RequestMethod.POST, path ="/profile/changePassword")
    public ModelAndView changePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
                                       final BindingResult errors)  {
        // TODO: corregir las validaciones y q muestre el texto de error
        if(!form.getPassword().equals(form.getRepeatPassword())){
            errors.rejectValue("repeatPassword", "password.mismatch", "Las contraseñas no coinciden");
        }
        if(errors.hasErrors()) {
            return changePassword(form);
        }
        User user = getCurrentUser();
        user_service.changePassword(user.getEmail(), form.getPassword());


        return myProfile();
    }
    @RequestMapping(method = RequestMethod.GET, path="/profile/changePassword")
    public ModelAndView changePassword(@ModelAttribute("changePasswordForm") ChangePasswordForm form){
        ModelAndView mav = new ModelAndView("helloworld/changePassword");
        //mav.addObject("changePasswordForm", new ChangePasswordForm()); // Agregar el objeto loginForm a la solicitud
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/profile/myProfile")
    public ModelAndView myProfile(){

        final ModelAndView mav = new ModelAndView("helloworld/myProfile");
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/profile/myOrders")
    public ModelAndView myOrders(){
        User current = getCurrentUser();
        final ModelAndView mav = new ModelAndView("helloworld/myOrders");
        List<Order> orders = order_service.getOrders(current.getId());
        List<User> chefs = new ArrayList<>();
        Optional<User> chef;
        for(Order order : orders) {
            order.setDetails(order_details_service.getOrderDetails(order.getId_order()));
            chef = user_service.findById(order.getChef());
            if(chef.isPresent()) {
                chefs.add(chef.get());
            }
            else{
                chefs.add(null);
            }
        }
        mav.addObject("chefs", chefs);
        mav.addObject("orders", orders);
        return mav;
    }


}