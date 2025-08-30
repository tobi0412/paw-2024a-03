//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.*;
//import ar.edu.itba.paw.models.*;
////import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
//import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
//import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
//import ar.edu.itba.paw.webapp.form.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Controller;
//import org.springframework.validation.BindingResult;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.ModelAndView;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.validation.Valid;
//import java.io.IOException;
//import java.util.*;
//
//
//@Controller
//public class ProfileController extends AbstractController{
//
//    private final NeighborhoodService neighborhoodService;
//    private final OrderService orderService;
//    private final OrderDetailsService orderDetailsService;
//    private final AuthenticationManager authenticationManager;
//
//    private int currentPage = 1;
//
//    @Autowired
//    public ProfileController(final UserService userService,
//                             final NeighborhoodService neighborhoodService,
//                             final OrderService orderService,
//                             final OrderDetailsService orderDetailsService,
//                             final ChefService chefService,
//                             final AuthenticationManager authenticationManager
//                             ) {
//        super(userService, chefService);
//        this.neighborhoodService = neighborhoodService;
//        this.orderService = orderService;
//        this.orderDetailsService = orderDetailsService;
//        this.authenticationManager = authenticationManager;
//    }
//
//
//    @RequestMapping(method = RequestMethod.GET, path ="/profile/registerChef")
//    public ModelAndView registerChef(@ModelAttribute("ChefForm") ChefForm form) {
//
//        final ModelAndView mav = new ModelAndView("profile/registerChef");
//        mav.addObject("neighborhoods", neighborhoodService.getNeighborhoods());
//        return mav;
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path ="/profile/registerChef")
//    public ModelAndView registerChef(@Valid @ModelAttribute("ChefForm") ChefForm form,
//                                     final BindingResult errors) throws IOException {
//        User current = getCurrentUser();
//        if(!form.isCash() && !form.isTransfer()){
//            errors.rejectValue("cbu", "no.method", "Debe elegir un metodo de pago");
//            return registerChef(form);
//        }
//        if(form.isTransfer() && form.getCbu().isEmpty()){
//            errors.rejectValue("cbu", "no.cbu", "Debe ingresar su CBU");
//            form.setTransfer(false);
//            return registerChef(form);
//        }
//        if(errors.hasErrors()) {
//            return registerChef(form);
//        }
//        Neighborhood neighborhood = neighborhoodService.getNeighborhood(form.getFkNeighborhood()).orElse(null);
//        chefService.registerChef(current, neighborhood, form.getAddress(), form.getImage(), form.getDescription(), form.isCash(), form.isTransfer(), form.getCbu());
//        userService.setIsChef(current.getId());
//
//        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(current.getEmail(), current.getPassword());
//        Authentication authentication = authenticationManager.authenticate(token);
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//
//        return new ModelAndView("/profile/welcomeChef");
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path ="/profile/changePassword")
//    public ModelAndView changePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
//                                       final BindingResult errors)  {
//        User current = getCurrentUser();
////        if(!form.getPassword().equals(form.getRepeatPassword())){
////            errors.rejectValue("repeatPassword", "password.mismatch", "Las contraseñas no coinciden");
////        }
//        if(errors.hasErrors()) {
//            return changePassword(form);
//        }
//        userService.changePassword(current.getEmail(), form.getPassword());
//        return myProfile();
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path="/profile/changePassword")
//    public ModelAndView changePassword(@ModelAttribute("changePasswordForm") ChangePasswordForm form){
//        return new ModelAndView("profile/changePassword");
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path = "/profile/myProfile")
//    public ModelAndView myProfile(){
//        return new ModelAndView("profile/myProfile");
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path = "/profile/updateStatusPayment/{idOrder:\\d+}/{newStatus:\\d+}")
//    public ModelAndView updateStatusPayment(@PathVariable(value = "idOrder", required = true) int idOrder,
//                                            @PathVariable(value = "newStatus", required = true) int newStatus,
//                                            HttpServletRequest request){
//        orderService.updatePaymentStatus(idOrder, newStatus+1,getBaseUrl(request),request.getLocale(),false);
//        return new ModelAndView("redirect:/profile/myOrders");
//    }
////
////    @RequestMapping(method = RequestMethod.GET, path = "/profile/myOrders/{page:\\d+}")
////    public ModelAndView myOrders(@PathVariable(value = "page", required = false) Integer page){
////        if(page == null || page < 1){
////            currentPage = 1;
////        }else{
////            currentPage = page;
////        }
////        User current = getCurrentUser();
////        final ModelAndView mav = new ModelAndView("profile/myOrders");
////        List<Order> orders = orderService.getOrders(current,currentPage);
////        for(Order order : orders) {
////            order.setDetails(orderDetailsService.getOrderDetails(order.getIdOrder()));
////        }
////        mav.addObject("orders", orders);
////        mav.addObject("nextPage",orderService.nextPage(current,currentPage));
////        mav.addObject("page", currentPage);
////        return mav;
////    }
//
////    @RequestMapping(method = RequestMethod.GET, path = "/profile/myOrders")
////    public ModelAndView myOrders(){
////        return myOrders(1);
////    }
//
//
//
//    @RequestMapping(method = RequestMethod.GET, path = "/profile/myOrders/rateOrder/{idOrder:\\d+}")
//    public ModelAndView rateOrder(@PathVariable(value = "idOrder", required = true) int idOrder,
//                                  @ModelAttribute("ratingForm") RatingForm form){
//        ModelAndView mav = new ModelAndView("profile/rateOrder");
//        Order order = orderService.getOrderById(idOrder).orElse(null);
//
//        mav.addObject("order", order);
//        return mav;
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path = "/profile/myOrders/rateOrder/{idOrder:\\d+}")
//    public ModelAndView rateOrder(@PathVariable(value = "idOrder", required = true) int idOrder,
//                                  @Valid @ModelAttribute("ratingForm") RatingForm form, BindingResult errors
//    ){
//        if(form.getRating() <= 0 || form.getRating() > 5){
//
//            return new ModelAndView("redirect:/profile/myOrders");
//
//        }
//        Order order = orderService.getOrderById(idOrder).orElse(null);
//
//        chefService.rateChef(order.getChef(),form.getRating(), form.getComment(), getCurrentUser());
//        orderService.setRated(order);
//
//        return new ModelAndView("redirect:/profile/myOrders");
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path ="/profile/editChefProfile")
//    public ModelAndView editChefProfile(@Valid @ModelAttribute("EditChefForm") EditChefForm form,
//                                        final BindingResult errors) throws IOException {
//        User current = getCurrentUser();
//        if(!form.isCash() && !form.isTransfer()){
//            errors.rejectValue("cbu", "no.method", "Debe elegir un metodo de pago");
//            return editChefProfile(form);
//        }
//        if(form.isTransfer() && form.getCbu().isEmpty()){
//            errors.rejectValue("cbu", "no.cbu", "Debe ingresar su CBU");
//            form.setTransfer(false);
//            return editChefProfile(form);
//        }
//        if(errors.hasErrors()) {
//            return editChefProfile(form);
//        }
//        chefService.editChef(current.getId(),form.getFirstName(),form.getLastName(),form.getPhone(),form.getAddress(),form.getDescription(),form.getFkNeighborhood(),form.getImage(),form.isCash(), form.isTransfer(),form.getCbu());
//        return new ModelAndView("redirect:/profile/myProfile");
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path="/profile/editChefProfile")
//    public ModelAndView editChefProfile(@ModelAttribute("EditChefForm") EditChefForm form){
//        User current = getCurrentUser();
//        final ModelAndView mav = new ModelAndView("profile/editChefProfile");
//        mav.addObject("neighborhoods",neighborhoodService.getNeighborhoods());
//        Chef chef = chefService.findChefById(current.getId()).orElseThrow(ChefNotFoundException::new);
//        if(form.getFirstName()==null && form.getLastName()==null && form.getDescription()==null && form.getAddress()==null && form.getPhone()==null){
//            form.setFirstName(chef.getFirstName());
//            form.setLastName(chef.getLastName());
//            form.setPhone(chef.getPhoneNumber());
//            form.setAddress(chef.getAddress());
//            form.setDescription(chef.getDescription());
//            form.setFkNeighborhood(chef.getNeighborhood().getId());
//            form.setCash(chef.isCash());
//            form.setTransfer(chef.isTransfer());
//            form.setCbu(chef.getCbu());
//        }
//        return mav;
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path ="/profile/editUserProfile")
//    public ModelAndView editUserProfile(@Valid @ModelAttribute("userForm") EditUserForm form,
//                                        final BindingResult errors){
//        User current = getCurrentUser();
//        if(errors.hasErrors()) {
//            return editUserProfile(form);
//        }
//        userService.editUser(current.getId(),form.getFirstName(),form.getLastName(),form.getPhone());
//        return new ModelAndView("redirect:/profile/myProfile");
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path="/profile/editUserProfile")
//    public ModelAndView editUserProfile(@ModelAttribute("userForm") EditUserForm form){
//        User current = getCurrentUser();
//        final ModelAndView mav = new ModelAndView("profile/editUserProfile");
//        User user = userService.findById(current.getId()).orElseThrow(UserNotFoundException::new);
//        if(form.getFirstName()==null && form.getLastName()==null && form.getPhone()==null){
//            form.setFirstName(user.getFirstName());
//            form.setLastName(user.getLastName());
//            form.setPhone(user.getPhoneNumber());
//        }
//        return mav;
//    }
//    private String getBaseUrl(HttpServletRequest req) {
//        return req.getScheme() + "://" +
//                req.getServerName() + ":" +
//                req.getServerPort() +
//                req.getContextPath();
//    }
//
//
//}