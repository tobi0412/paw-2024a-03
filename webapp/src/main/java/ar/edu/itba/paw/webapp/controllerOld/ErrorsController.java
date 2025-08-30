// package ar.edu.itba.paw.webapp.controller;

// import org.springframework.http.HttpStatus;
// import org.springframework.stereotype.Controller;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestMethod;
// import org.springframework.web.bind.annotation.ResponseStatus;
// import org.springframework.web.servlet.ModelAndView;

// @Controller
// public class ErrorsController {

//     @RequestMapping("/errors/403")
//     @ResponseStatus(code = HttpStatus.FORBIDDEN)
//     public ModelAndView error403() {
//         return new ModelAndView("errors/error403");
//     }

//     @RequestMapping(method = RequestMethod.GET, path = "/errors/404")
//     @ResponseStatus(code = HttpStatus.NOT_FOUND)
//     public ModelAndView error404(){
//         return new ModelAndView("errors/error404");

//     }

//     @RequestMapping("/errors/500")
//     public ModelAndView error500() {
//         return new ModelAndView("errors/error500");
//     }
// }
