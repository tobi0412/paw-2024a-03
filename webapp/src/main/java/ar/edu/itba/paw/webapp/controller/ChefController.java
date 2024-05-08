package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.DishForm;
import ar.edu.itba.paw.webapp.form.UpdateStatusPayment;
import ar.edu.itba.paw.webapp.form.UpdateStockForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
public class ChefController {

    private final static Logger LOGGER = LoggerFactory.getLogger(ChefController.class);
    private final DishService dish_service;
    private final CategoryService category_service;
    private final NeighborhoodService neighborhood_service;
    private final UserService user_service;
    private final OrderService order_service;
    private final OrderDetailsService order_details_service;

    protected int current_page = 1;

    @Autowired
    public ChefController(final UserService user_service, final DishService dish_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service) {
        this.dish_service = dish_service;
        this.category_service = category_service;
        this.neighborhood_service = neighborhood_service;
        this.order_service = order_service;
        this.order_details_service = order_details_service;
        this.user_service = user_service;

    }




    @RequestMapping(method = RequestMethod.GET, path = "/chef/myDishes")
    public ModelAndView myDishes(@ModelAttribute("updateStockForm") UpdateStockForm form, @ModelAttribute("currentUser") User current){
        final ModelAndView mav = new ModelAndView("chef/myDishes");
        List<Dish> dishes;
        dishes = dish_service.getDishByUserWithoutStatus(current.getId());
        LOGGER.atDebug().setMessage("Showing my dishes").log();
        mav.addObject("dishes", dishes);
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/chef/updateStockDish")
    public ModelAndView updateStockDish(@Valid @ModelAttribute("updateStockForm") UpdateStockForm form, final BindingResult errors, @ModelAttribute("currentUser") User current){
        if(errors.hasErrors()){
            LOGGER.atInfo().setMessage("An error has ocurred, redirect to myDishes").log();
            return myDishes(form, current);
        }
        dish_service.updateStock(current.getId(), form.getStock(), form.getIdDish());
        LOGGER.atDebug().setMessage("Update stock and recirect to myDishes").log();
        return new ModelAndView("redirect:/chef/myDishes");
    }

    @RequestMapping(method = RequestMethod.GET, path = "/chef/mySales/{code:\\d+}")
    public ModelAndView mySales(@PathVariable(value = "code", required = true) int code, @ModelAttribute("currentUser") User current){
        final ModelAndView mav = new ModelAndView("chef/mySales");
        List<Order> sales;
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
            LOGGER.atError().setMessage("An error has ocurred, 404").log();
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
        LOGGER.atDebug().setMessage("Getting {} from my sales").addArgument(code).log();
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
        LOGGER.atDebug().setMessage("Update status payment").log();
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
    public ModelAndView deleteDish( @PathVariable int dishId, @ModelAttribute("currentUser") User current) {
        dish_service.deleteDish(current.getId(),dishId);
        LOGGER.atDebug().setMessage("Dish {} deleted").addArgument(dishId).log();
        return new ModelAndView("redirect:/chef/myDishes?deleted=1");

    }
    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/chef/changeAvailability")
    public ModelAndView changeAvailability(
            @RequestParam(value = "dishId", required = true) int dishId,
            @RequestParam(value = "available", required = true) boolean available) {
        LOGGER.atDebug().setMessage("Change availability dish {} to {}").addArgument(dishId).addArgument(available).log();
        dish_service.setAvailability(dishId,available);
        return new ModelAndView("redirect:/chef/myDishes");
//        return myDishes();
    }

    @RequestMapping(method = RequestMethod.GET, path = "/chef/editDish/{dishId:\\d+}")
    public ModelAndView editDish(@PathVariable int dishId, @ModelAttribute("dishform") DishForm form) {
        LOGGER.atDebug().setMessage("Edit dish dish {} ").addArgument(dishId).log();
        final ModelAndView mav = new ModelAndView("dish/editDish");
        List<Category> categories = category_service.getCategories();
        mav.addObject("categories", categories);

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);
        Dish dish = dish_service.getDishById(dishId).orElseThrow(DishNotFoundException::new);
        mav.addObject("dish",dish);

        form.setName(dish.getName());
        form.setCategory(dish.getFk_category());
        form.setDescription(dish.getDescription());
        form.setPrice(dish.getPrice());
        form.setStock(dish.getStock());
        form.setStep(dish.getFk_step());
        return mav;
    }


}
