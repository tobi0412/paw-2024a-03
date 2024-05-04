package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
import ar.edu.itba.paw.webapp.form.UpdateStatusPayment;
import ar.edu.itba.paw.webapp.form.UpdateStockForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
public class ChefController extends MainAbstractController{

    @Autowired
    public ChefController( final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
        super(user_service, dish_service, image_service, category_service, neighborhood_service, order_service, order_details_service, email_service, chef_service);
    }

    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/chef/myDishes")
    public ModelAndView myDishes(){
        User current = getCurrentUser();
        final ModelAndView mav = new ModelAndView("chef/myDishes");
        List<Dish> dishes;
        dishes = dish_service.getDishByUserWithoutStatus(current.getId());

        mav.addObject("dishes", dishes);
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/chef/myPending")
    public ModelAndView myPending(){
        User current = getCurrentUser();
        final ModelAndView mav = new ModelAndView("chef/myPending");
        List<Order> sales = order_service.getOrdersPendingConf(current.getId());
        Optional<User> op;
        for (Order o : sales){
            o.setDetails(order_details_service.getOrderDetails(o.getId_order()));
            op = user_service.findById(o.getUser());
            if(op.isPresent()) {
                o.setClient(op.get());
            }
        }
        mav.addObject("user", current);
        mav.addObject("sales", sales);
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/chef/myPaidOrders")
    public ModelAndView myPaidOrders(){
        User current = getCurrentUser();
        final ModelAndView mav = new ModelAndView("chef/myPaidOrders");
        List<Order> sales = order_service.getPaidOrders(current.getId());
        Optional<User> op;
        for (Order o : sales){
            o.setDetails(order_details_service.getOrderDetails(o.getId_order()));
            op = user_service.findById(o.getUser());
            if(op.isPresent()) {
                o.setClient(op.get());
            }
        }
        mav.addObject("user", current);
        mav.addObject("sales", sales);
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/chef/myFinishedOrders")
    public ModelAndView myFinishedOrders(){
        User current = getCurrentUser();
        final ModelAndView mav = new ModelAndView("chef/myFinishedOrders");
        List<Order> sales = order_service.getFinishedOrders(current.getId());
        Optional<User> op;
        for (Order o : sales){
            o.setDetails(order_details_service.getOrderDetails(o.getId_order()));
            op = user_service.findById(o.getUser());
            if(op.isPresent()) {
                o.setClient(op.get());
            }
        }
        mav.addObject("user", current);
        mav.addObject("sales", sales);
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/chef/mySales")
    public ModelAndView mySales(){
        return null;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/chef/updateStatusPayment")
    public ModelAndView updateStatusPayment(@Valid @ModelAttribute("updateStatusPayment") UpdateStatusPayment form){
        if(form.getNewStatus() == 2){
            // avisar x mail q fue aceptado
        }else if(form.getNewStatus() == 3){
            // avisar x mail q fue rechazado
        }else if(form.getNewStatus() == 5){
            // avisar x mail q el pedido esta listo para retirar
        }
        order_service.updatePaymentStatus(form.getIdDish(), form.getNewStatus());
        if(form.getNewStatus() <=3) {
            return new ModelAndView("redirect:/chef/myPending");
            //return myDishes();
        }else{
            // ver donde lo dirigo
            return new ModelAndView("redirect:/chef/myPaidOrders");
        }
    }

    //Chef
    @RequestMapping(method = RequestMethod.POST, path = "/chef/updateStockDish")
    public ModelAndView updateStockDish(@Valid @ModelAttribute("updateStockForm") UpdateStockForm form/*, final BindingResult errors*/){
        User current = getCurrentUser();
//        if(errors.hasErrors()){
//            myDishes();
//        }
        dish_service.updateStock(current.getId(), form.getStock(), form.getIdDish());
        return new ModelAndView("redirect:/chef/myDishes");
        //return myDishes();
    }
    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/chef/deleteDish")
    public ModelAndView deleteDish(
            @RequestParam(value = "dishId", required = true) int dishId) {
        dish_service.deleteDish(getCurrentUser().getId(),dishId);
        return new ModelAndView("redirect:/chef/myDishes");
        //return myDishes();

    }
    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/chef/changeAvailability")
    public ModelAndView changeAvailability(
            @RequestParam(value = "dishId", required = true) int dishId,
            @RequestParam(value = "available", required = true) boolean available) {
        User current = getCurrentUser();
        dish_service.setAvailability(dishId,available);
        return new ModelAndView("redirect:/chef/myDishes");
//        return myDishes();
    }
}
