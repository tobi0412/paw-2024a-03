package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.UpdateStatusPayment;
import ar.edu.itba.paw.webapp.form.UpdateStockForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.util.ArrayList;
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
    public ModelAndView myDishes(@ModelAttribute("updateStockForm") UpdateStockForm form){
        User current = getCurrentUser();
        final ModelAndView mav = new ModelAndView("chef/myDishes");
        List<Dish> dishes;
        dishes = dish_service.getDishByUserWithoutStatus(current.getId());

        mav.addObject("dishes", dishes);
        return mav;
    }

    //Chef
    @RequestMapping(method = RequestMethod.POST, path = "/chef/updateStockDish")
    public ModelAndView updateStockDish(@Valid @ModelAttribute("updateStockForm") UpdateStockForm form, final BindingResult errors){
        User current = getCurrentUser();
        if(errors.hasErrors()){
            return myDishes(form);
        }
        dish_service.updateStock(current.getId(), form.getStock(), form.getIdDish());
        return new ModelAndView("redirect:/chef/myDishes");

    }

    @RequestMapping(method = RequestMethod.GET, path = "/chef/mySales/{code:\\d+}")
    public ModelAndView mySales(@PathVariable(value = "code", required = true) int code){
        final ModelAndView mav = new ModelAndView("chef/mySales");
        List<Order> sales;
        User current = getCurrentUser();
        if(code == 1) {
            sales = order_service.getOrdersPendingConf(current.getId());
        }
        else if(code == 2) {
            sales = order_service.getPaidOrders(current.getId());
        }
        else if(code == 3) {
            sales = order_service.getFinishedOrders(current.getId());
        }
        else{
            return new ModelAndView("redirect:/errors/error404");
        }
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

    @RequestMapping(method = RequestMethod.POST, path = "/chef/updateStatusPayment")
    public ModelAndView updateStatusPayment(@Valid @ModelAttribute("updateStatusPayment") UpdateStatusPayment form){
        Order order = order_service.getOrderById(form.getIdDish()).orElseThrow(DishNotFoundException::new);
        User user = user_service.findById(order.getUser()).orElseThrow(UserNotFoundException::new);
        // ACA ESTA EL USER PARA Q LE MANDES MAIL
        if(form.getNewStatus() == 2){
            // avisar x mail q fue rechaza
        }else if(form.getNewStatus() == 3){
            // avisar x mail q fue aceptado
        }else if(form.getNewStatus() == 5){
            // avisar x mail q el pedido esta listo para retirar
        }
        order_service.updatePaymentStatus(form.getIdDish(), form.getNewStatus());
        if(form.getNewStatus() <=3) {
            return new ModelAndView("redirect:/chef/mySales/1");
            //return myDishes();
        }else{
            // ver donde lo dirigo
            return new ModelAndView("redirect:/chef/mySales/2");
        }
    }

    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/chef/deleteDish/{dishId:\\d+}")
    public ModelAndView deleteDish( @PathVariable int dishId) {
        dish_service.deleteDish(getCurrentUser().getId(),dishId);
        return new ModelAndView("redirect:/chef/myDishes?deleted=1");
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
