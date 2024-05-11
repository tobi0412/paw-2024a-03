package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.util.*;

import org.springframework.security.core.context.SecurityContextHolder;


@Controller
public class ProfileController {

    private final NeighborhoodService neighborhoodService;
    private final UserService userService;
    private final OrderService orderService;
    private final OrderDetailsService orderDetailsService;
    private final ChefService chefService;


    @Autowired
    public ProfileController(final UserService userService, final NeighborhoodService neighborhoodService, final OrderService orderService, final OrderDetailsService orderDetailsService, final ChefService chefService) {
        this.neighborhoodService = neighborhoodService;
        this.orderService = orderService;
        this.orderDetailsService = orderDetailsService;
        this.userService = userService;
        this.chefService = chefService;
    }


    @RequestMapping(method = RequestMethod.GET, path ="/profile/registerChef")
    public ModelAndView registerChef(@ModelAttribute("ChefForm") ChefForm form) {

        final ModelAndView mav = new ModelAndView("profile/registerChef");

        List<Neighborhood> neighborhoods = neighborhoodService.getNeighborhoods();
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


        userService.setIsChef(current.getId());
        chefService.registerChef(current.getId(), form.getFkNeighborhood(),form.getAddress(),form.getImage(),form.getDescription());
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
        userService.changePassword(current.getEmail(), form.getPassword());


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

    @RequestMapping(method = RequestMethod.POST, path = "/profile/updateStatusPayment/{idOrder:\\d+}/{newStatus:\\d+}")
    public ModelAndView updateStatusPayment(@PathVariable(value = "idOrder", required = true) int idOrder,
                                            @PathVariable(value = "newStatus", required = true) int newStatus,
                                            HttpServletRequest request){

        orderService.updatePaymentStatus(idOrder, newStatus,getBaseUrl(request));
        return new ModelAndView("redirect:/profile/myOrders");
    }

    @RequestMapping(method = RequestMethod.GET, path = "/profile/myOrders")
    public ModelAndView myOrders(@ModelAttribute("currentUser") User current){
        final ModelAndView mav = new ModelAndView("profile/myOrders");
        List<Order> orders = orderService.getOrders(current.getId());
        List<User> chefs = new ArrayList<>();
        Optional<User> chef;
        for(Order order : orders) {
            order.setDetails(orderDetailsService.getOrderDetails(order.getIdOrder()));
            chef = userService.findById(order.getChef());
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
    public String getBaseUrl(HttpServletRequest req) {
        return req.getScheme() + "://" +
                req.getServerName() + ":" +
                req.getServerPort() +
                req.getContextPath();
    }


}