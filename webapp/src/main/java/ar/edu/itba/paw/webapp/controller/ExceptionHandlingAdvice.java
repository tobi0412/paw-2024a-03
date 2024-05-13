package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;

@ControllerAdvice
public class ExceptionHandlingAdvice {

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView userNotFound(){
        return new ModelAndView("exception/userNotFound");
    }

    @ExceptionHandler(IOException.class)
    public ModelAndView imageError(){return new ModelAndView("exception/imageError");}
    @ExceptionHandler(DishNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView dishNotFound(){
        return new ModelAndView("exception/dishNotFound");
    }

    @ExceptionHandler(ChefNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView chefNotFound(){
        return new ModelAndView("exception/chefNotFound");
    }

}
