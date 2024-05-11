package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.DishForm;
import ar.edu.itba.paw.webapp.form.UpdateDishForm;
import ar.edu.itba.paw.webapp.form.UpdateStatusPayment;
import ar.edu.itba.paw.webapp.form.UpdateStockForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Controller
public class ChefController {

    private final static Logger LOGGER = LoggerFactory.getLogger(ChefController.class);
    private final DishService dishService;
    private final CategoryService categoryService;
    private final NeighborhoodService neighborhoodService;
    private final UserService userService;
    private final OrderService orderService;
    private final OrderDetailsService orderDetailsService;


    @Autowired
    public ChefController(final UserService userService, final DishService dishService, final CategoryService categoryService, final NeighborhoodService neighborhoodService, final OrderService orderService, final OrderDetailsService orderDetailsService) {
        this.dishService = dishService;
        this.categoryService = categoryService;
        this.neighborhoodService = neighborhoodService;
        this.orderService = orderService;
        this.orderDetailsService = orderDetailsService;
        this.userService = userService;

    }




    @RequestMapping(method = RequestMethod.GET, path = "/chef/myDishes")
    public ModelAndView myDishes(@ModelAttribute("updateStockForm") UpdateStockForm form,
                                 @ModelAttribute("currentUser") User current){
        final ModelAndView mav = new ModelAndView("chef/myDishes");
        List<Dish> dishes;
        dishes = dishService.getDishByUserWithoutStatus(current.getId());
        LOGGER.atDebug().setMessage("Showing my dishes").log();
        mav.addObject("dishes", dishes);
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/chef/updateStockDish/{dishId:\\d+}")
    public ModelAndView updateStockDish(@Valid @ModelAttribute("updateStockForm") UpdateStockForm form,
                                        final BindingResult errors,
                                        @PathVariable(value = "dishId", required = true) int dishId,
                                        @ModelAttribute("currentUser") User current){
        if(errors.hasErrors() ){
            LOGGER.atInfo().setMessage("Update stock form empty or negative").log();
            return updateStockDish(form,dishId,current);
        }

        dishService.updateStock(current.getId(), form.getStock(), dishId);
        LOGGER.atDebug().setMessage("Update stock and recirect to myDishes").log();
        return new ModelAndView("redirect:/chef/myDishes");
    }

    @RequestMapping(method = RequestMethod.GET, path = "/chef/updateStockDish/{dishId:\\d+}")
    public ModelAndView updateStockDish(@ModelAttribute("updateStockForm") UpdateStockForm form,
                                        @PathVariable int dishId,
                                        @ModelAttribute("currentUser") User current){

        return new ModelAndView("redirect:/chef/myDishes");
    }
    @RequestMapping(method = RequestMethod.GET, path = "/chef/mySales")
    public ModelAndView mySales(@ModelAttribute("currentUser") User current) {
        return new ModelAndView("redirect:/chef/mySales/1");
    }

        @RequestMapping(method = RequestMethod.GET, path = "/chef/mySales/{code:\\d+}")
    public ModelAndView mySales(@PathVariable(value = "code", required = true) int code,
                                @ModelAttribute("currentUser") User current){
        final ModelAndView mav = new ModelAndView("chef/mySales");
        List<Order> sales;
        if(code == 1) {
            sales = orderService.getOrdersPendingConf(current.getId());
        }
        else if(code == 2) {
            sales = orderService.getPaidOrders(current.getId());
        }
        else if(code == 3) {
            sales = orderService.getFinishedOrders(current.getId());
        }
        else{
            LOGGER.atError().setMessage("An error has ocurred, 404").log();
            return new ModelAndView("redirect:/errors/error404");
        }
        Optional<User> op;
        for (Order o : sales){
            o.setDetails(orderDetailsService.getOrderDetails(o.getIdOrder()));
            op = userService.findById(o.getUser());
            if(op.isPresent()) {
                o.setClient(op.get());
            }
        }
        LOGGER.atDebug().setMessage("Getting {} from my sales").addArgument(code).log();
        mav.addObject("user", current);
        mav.addObject("sales", sales);
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/chef/updateStatusPayment/{idOrder:\\d+}/{newStatus:\\d+}")
    public ModelAndView updateStatusPayment(@PathVariable(value = "idOrder", required = true) int idOrder,
                                            @PathVariable(value = "newStatus", required = true) int newStatus,
                                            HttpServletRequest request){


        orderService.updatePaymentStatus(idOrder,newStatus,getBaseUrl(request));

        LOGGER.atDebug().setMessage("Update status payment").log();

        if(newStatus <=3) {
            return new ModelAndView("redirect:/chef/mySales/1");
        }else{
            return new ModelAndView("redirect:/chef/mySales/2");
        }
    }

    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/chef/deleteDish/{dishId:\\d+}")
    public ModelAndView deleteDish( @PathVariable int dishId, @ModelAttribute("currentUser") User current) {
        dishService.deleteDish(current.getId(),dishId);
        LOGGER.atDebug().setMessage("Dish {} deleted").addArgument(dishId).log();
        return new ModelAndView("redirect:/chef/myDishes?deleted=1");

    }
    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/chef/changeAvailability")
    public ModelAndView changeAvailability(
            @RequestParam(value = "dishId", required = true) int dishId,
            @RequestParam(value = "available", required = true) boolean available) {
        LOGGER.atDebug().setMessage("Change availability dish {} to {}").addArgument(dishId).addArgument(available).log();
        dishService.setAvailability(dishId,available);
        return new ModelAndView("redirect:/chef/myDishes");
//        return myDishes();
    }

    @RequestMapping(method = RequestMethod.GET, path = "/chef/editDish/{dishId:\\d+}")
    public ModelAndView editDish(@PathVariable int dishId,
                                 @ModelAttribute("updateDishForm") UpdateDishForm form) {

        LOGGER.atDebug().setMessage("Edit dish dish {} ").addArgument(dishId).log();
        final ModelAndView mav = new ModelAndView("dish/editDish");
        List<Category> categories = categoryService.getCategories();
        mav.addObject("categories", categories);

        List<Neighborhood> neighborhoods = neighborhoodService.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);
        Dish dish = dishService.getDishById(dishId).orElseThrow(DishNotFoundException::new);
        mav.addObject("dish",dish);
        if(form.getName() == null && form.getDescription() == null && form.getPrice() == null) {
            form.setName(dish.getName());
            form.setCategory(dish.getFkCategory());
            form.setDescription(dish.getDescription());
            form.setPrice(dish.getPrice());
            form.setStock(dish.getStock());
            form.setStep(dish.getFkStep());
        }
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/chef/editDish/{dishId:\\d+}")
    public ModelAndView editDish(@PathVariable int dishId,
                                 @ModelAttribute("updateDishForm") UpdateDishForm form,
                                 final BindingResult errors) throws IOException {


        if(errors.hasErrors()){
            System.out.println("Hubo un error de form");
            return editDish(dishId,form);
        }
        System.out.println("Luz verde campeon");
        dishService.updateDish(dishId, form.getName(), form.getCategory(), form.getDescription(), form.getStock(), form.getPrice(), form.getStep(), form.getImage());
        return new ModelAndView("redirect:/chef/myDishes");
    }

    public String getBaseUrl(HttpServletRequest req) {
        return req.getScheme() + "://" +
                req.getServerName() + ":" +
                req.getServerPort() +
                req.getContextPath();
    }
}
