package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.models.Dish;

import java.util.ArrayList;
import java.util.List;

@Controller
public class HelloWorldController {

    private final UserService us;
    private final DishService dish_service;

    @Autowired
    public HelloWorldController(final UserService us, final DishService dish_service) {
        this.us = us;
        this.dish_service = dish_service;
    }

    @RequestMapping(method = RequestMethod.GET, path="/")
    public ModelAndView landing(){
        return new ModelAndView("helloworld/landing");
    }

    @RequestMapping(method = RequestMethod.GET, path ="/createDish")
    public ModelAndView createDish() {
        return new ModelAndView("helloworld/createDish");
    }
    @RequestMapping(method = RequestMethod.POST, path ="/createDish")
    public ModelAndView createDish(
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("description") String description,
            @RequestParam("stock") int stock,
            @RequestParam("status") boolean status,
            @RequestParam("price") Double price,
            @RequestParam("step") String step,
            @RequestParam("mail") String mail,
            @RequestParam("phone") String phone) {
        final Dish dish = dish_service.create(name, category, description, stock, status, price, step, mail, phone);
        return new ModelAndView("redirect:/" + dish.getDish_id());
    }

    @RequestMapping(method = RequestMethod.GET, path = "/showDish")
    public ModelAndView showDishes() {
        final ModelAndView mav = new ModelAndView("helloworld/showDish");

        List<Dish> dishes = dish_service.getDishes();
        mav.addObject("dishes", dishes);

        return mav;
    }
/*
    @RequestMapping(method = RequestMethod.GET, path = "/{userId:\\d+}")
    public ModelAndView userProfile(@PathVariable("userId") final long userId) {
        final ModelAndView mav = new ModelAndView("helloworld/hello");
        mav.addObject("user", us.findById(userId).orElseThrow(UserNotFoundException::new));

        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/{nonnumeric: [a-z]+}")
    public ModelAndView userProfile() {
        final ModelAndView mav = new ModelAndView("helloworld/hello");
        mav.addObject("user", us.findById(-1).orElseThrow(UserNotFoundException::new));

        return mav;
    }
*/
}
