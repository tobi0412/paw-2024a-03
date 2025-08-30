// package ar.edu.itba.paw.webapp.controller;

// import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
// import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
// import ar.edu.itba.paw.webapp.exception.InvalidOrderException;
// import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.http.HttpStatus;
// import org.springframework.web.bind.annotation.ControllerAdvice;
// import org.springframework.web.bind.annotation.ExceptionHandler;
// import org.springframework.web.bind.annotation.ResponseStatus;
// import org.springframework.web.servlet.ModelAndView;

// import java.io.IOException;

// @ControllerAdvice
// public class ExceptionHandlingAdvice {
//     private final static Logger LOGGER = LoggerFactory.getLogger(ExceptionHandlingAdvice.class);


//     @ExceptionHandler(UserNotFoundException.class)
//     @ResponseStatus(HttpStatus.NOT_FOUND)
//     public ModelAndView userNotFound(){
//         LOGGER.atError().setMessage("User not found").log();
//         return new ModelAndView("exception/userNotFound");
//     }

//     @ExceptionHandler(IOException.class)
//     public ModelAndView imageError(){
//         LOGGER.atError().setMessage("Image error").log();
//         return new ModelAndView("exception/imageError");
//     }

//     @ExceptionHandler(DishNotFoundException.class)
//     @ResponseStatus(HttpStatus.NOT_FOUND)
//     public ModelAndView dishNotFound(){
//         LOGGER.atError().setMessage("Dish not found").log();
//         return new ModelAndView("exception/dishNotFound");
//     }

//     @ExceptionHandler(ChefNotFoundException.class)
//     @ResponseStatus(HttpStatus.NOT_FOUND)
//     public ModelAndView chefNotFound(){
//         LOGGER.atError().setMessage("Chef not found").log();
//         return new ModelAndView("exception/chefNotFound");
//     }

//     @ExceptionHandler(InvalidOrderException.class)
//     @ResponseStatus(HttpStatus.BAD_REQUEST)
//     public ModelAndView invalidOrder(){
//         LOGGER.atError().setMessage("User not found").log();
//         return new ModelAndView("exception/InvalidOrder");
//     }

// }
