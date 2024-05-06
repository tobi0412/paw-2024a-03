package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class ExceptionHandlingAdvice {
    @ExceptionHandler(UserNotFoundException.class)
    public ModelAndView userNotFound(){
        return new ModelAndView("exception/userNotFound");
    }

    @ExceptionHandler(DishNotFoundException.class)
    public ModelAndView dishNotFound(){
        return new ModelAndView("exception/dishNotFound");
    }

    @ExceptionHandler(ChefNotFoundException.class)
    public ModelAndView chefNotFound(){
        return new ModelAndView("exception/chefNotFound");
    }

}
