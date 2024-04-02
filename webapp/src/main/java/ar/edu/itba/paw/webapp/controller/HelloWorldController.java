package ar.edu.itba.paw.webapp.controller;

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

    @Autowired
    public HelloWorldController(final UserService us) {
        this.us = us;
    }

    @RequestMapping(method = RequestMethod.GET, path="/")
    public ModelAndView registerForm(){
        final ModelAndView mav = new ModelAndView("helloworld/landing");
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path ="/createDish")
    public ModelAndView register(){
        return new ModelAndView("helloworld/createDish");
    }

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

    @RequestMapping(method = RequestMethod.GET, path = "/showDish")
    public ModelAndView showDishes() {
        final ModelAndView mav = new ModelAndView("helloworld/showDish");

        // todo reemplazar todo esto por query a BD
        List<Dish> dishes = new ArrayList<>();
        Dish d1 = new Dish(1, "Arroz", "Carbs", "Un platazo" , 5, true, 530.2, "Entrada","tony@gmail.com","1122223333" );
        Dish d2 = new Dish(2, "Fideos", "Carbssss", "Un platazoooo" , 5, true, 10.2, "Postre","tony@gmail.com","1122223333" );
        dishes.add(d1);
        dishes.add(d2);
        // todo hasta aca

        mav.addObject("dishes", dishes);

        return mav;
    }
}
