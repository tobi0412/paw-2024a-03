package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
//import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.io.IOException;
import java.util.*;

import org.springframework.security.core.context.SecurityContextHolder;


@Controller
public class ProfileController {

    private final NeighborhoodService neighborhood_service;
    private final ImageService image_service;
    private final UserService user_service;
    private final OrderService order_service;
    private final OrderDetailsService order_details_service;
    private final ChefService chef_service;

    protected int current_page = 1;

    @Autowired
    public ProfileController(final UserService user_service, final ImageService image_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final ChefService chef_service) {
        this.neighborhood_service = neighborhood_service;
        this.image_service = image_service;
        this.order_service = order_service;
        this.order_details_service = order_details_service;
        this.user_service = user_service;
        this.chef_service = chef_service;
    }

    private byte[] convertMultipartFileToByteArray(MultipartFile file) throws IOException {
        return file.getBytes();
    }
    @RequestMapping(method = RequestMethod.GET, path ="/profile/registerChef")
    public ModelAndView registerChef(@ModelAttribute("ChefForm") ChefForm form) {

        final ModelAndView mav = new ModelAndView("profile/registerChef");

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path ="/profile/registerChef")
    public ModelAndView registerChef(@Valid @ModelAttribute("ChefForm") ChefForm form,
                                     final BindingResult errors,
                                     @ModelAttribute("currentUser") User current) throws IOException {
        if(errors.hasErrors()) {
            return registerChef(form);
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName(); // Nombre de usuario, en este caso el email

        byte[] fileBytes = convertMultipartFileToByteArray(form.getImage());
        int fk_image = image_service.uploadImage(fileBytes);
        user_service.setIsChef(current.getId());
        chef_service.registerChef(current.getId(), form.getFk_neighborhood(),form.getAddress(),fk_image,form.getDescription());
        return myProfile();
    }
    @RequestMapping(method = RequestMethod.POST, path ="/profile/changePassword")
    public ModelAndView changePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
                                       final BindingResult errors,
                                       @ModelAttribute("currentUser") User current)  {
        if(!form.getPassword().equals(form.getRepeatPassword())){
            errors.rejectValue("repeatPassword", "password.mismatch", "Las contraseñas no coinciden");
        }
        if(errors.hasErrors()) {
            return changePassword(form);
        }
        user_service.changePassword(current.getEmail(), form.getPassword());


        return myProfile();
    }
    @RequestMapping(method = RequestMethod.GET, path="/profile/changePassword")
    public ModelAndView changePassword(@ModelAttribute("changePasswordForm") ChangePasswordForm form){
        ModelAndView mav = new ModelAndView("profile/changePassword");
        //mav.addObject("changePasswordForm", new ChangePasswordForm()); // Agregar el objeto loginForm a la solicitud
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/profile/myProfile")
    public ModelAndView myProfile(){

        final ModelAndView mav = new ModelAndView("profile/myProfile");
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/profile/updateStatusPayment")
    public ModelAndView updateStatusPayment(@Valid @ModelAttribute("updateStatusPayment") UpdateStatusPayment form){
        if(form.getNewStatus() == 4){
            // avisar x mail al chef q fue pago
        }else if(form.getNewStatus() == 3){
            // avisar x mail q fue cancelado
        }
        order_service.updatePaymentStatus(form.getIdDish(), form.getNewStatus());
        return new ModelAndView("redirect:/profile/myOrders");
    }

    @RequestMapping(method = RequestMethod.GET, path = "/profile/myOrders")
    public ModelAndView myOrders(@ModelAttribute("currentUser") User current){
        final ModelAndView mav = new ModelAndView("profile/myOrders");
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