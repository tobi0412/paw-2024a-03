// package ar.edu.itba.paw.webapp.controller;

// import ar.edu.itba.paw.interfaces.*;
// import ar.edu.itba.paw.models.*;
// //import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
// import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
// import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
// import ar.edu.itba.paw.webapp.form.*;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.core.Authentication;
// import org.springframework.stereotype.Controller;
// import org.springframework.validation.BindingResult;
// import org.springframework.web.bind.annotation.*;
// import org.springframework.web.servlet.ModelAndView;
// import ar.edu.itba.paw.models.Dish;

// import javax.servlet.RequestDispatcher;
// import javax.servlet.ServletInputStream;
// import javax.servlet.http.Cookie;
// import javax.servlet.http.HttpServletRequest;
// import javax.servlet.http.HttpSession;
// import javax.validation.Valid;
// import java.io.BufferedReader;
// import java.io.IOException;
// import java.io.UnsupportedEncodingException;
// import java.security.Principal;
// import java.sql.Timestamp;
// import java.time.Instant;
// import java.time.LocalDateTime;
// import java.util.*;

// import org.springframework.security.core.context.SecurityContextHolder;


// @Controller
// public class DishController extends AbstractController{
//     private final DishService dishService;
//     private final CategoryService categoryService;
//     private final NeighborhoodService neighborhoodService;
//     private final OrderService orderService;


//     @Autowired
//     public DishController(final DishService dishService, final CategoryService categoryService, final NeighborhoodService neighborhoodService, final OrderService orderService, final ChefService chefService, final UserService userService) {
//         super(userService, chefService);
//         this.dishService = dishService;
//         this.categoryService = categoryService;
//         this.neighborhoodService = neighborhoodService;
//         this.orderService = orderService;
//     }

//     @RequestMapping(method = RequestMethod.POST, path = "/dish/createDish")
//     public ModelAndView createDish(@Valid @ModelAttribute("DishForm") DishForm form,
//                                    final BindingResult errors) throws IOException {
//         User current = getCurrentUser();
//         if (errors.hasErrors()) {
//             return createDish(form);
//         }
//         Category category = categoryService.getCategory(form.getCategory()).orElse(null);
//         final Dish dish = dishService.create(form.getName(), category, form.getDescription(), form.getStock(), true, form.getPrice(), Step.fromCode(form.getStep()), form.getImage(), (Chef) current);
//         return new ModelAndView("redirect:/dish/showSelectedDish/"+dish.getId());
//     }

//     @RequestMapping(method = RequestMethod.GET, path = "/dish/createDish")
//     public ModelAndView createDish(@ModelAttribute("DishForm") DishForm form) {

//         final ModelAndView mav = new ModelAndView("dish/createDish");
//         mav.addObject("categories", categoryService.getCategories());
//         mav.addObject("neighborhoods", neighborhoodService.getNeighborhoods());
//         return mav;
//     }



//     @RequestMapping(method = RequestMethod.GET, path ="/dish/showSelectedDish/{dishId:\\d+}")
//     public ModelAndView showSelectedDish(
//             @PathVariable("dishId")int dishId,
//             @ModelAttribute("orderForm") OrderOneDishForm form
//             ) {

//         final ModelAndView mav = new ModelAndView("dish/showSelectedDish");
//         Dish dish = dishService.getDishById(dishId).orElseThrow(DishNotFoundException::new);
//         mav.addObject("dish", dish);
//         mav.addObject("neighborhoods", neighborhoodService.getNeighborhoods());
//         mav.addObject("chef", dish.getChef());
//         return mav;
//     }

//     @RequestMapping(method = RequestMethod.POST, path ="/dish/showSelectedDish/{dishId:\\d+}")
//     public ModelAndView showSelectedDish(
//             @PathVariable("dishId")int dishId,
//             @Valid @ModelAttribute("orderForm") OrderOneDishForm form,
//             BindingResult error) {
//         User current = getCurrentUser();
//         Dish d = dishService.getDishById(dishId).orElseThrow(DishNotFoundException::new);
//         int stock =d.getStock();

//         if(form.getCant() > stock){
//             error.rejectValue("cant", "cant.exceeded", new Object[]{stock},"La cantidad no puede superar el stock maximo ("+stock+")");
//         }
//         if(error.hasErrors()){
//             return showSelectedDish(dishId,form);
//         }
//         LocalDateTime time = LocalDateTime.now();
//         Order order = orderService.create(current,d.getChef(), time,dishId,form.getCant());
//         return new ModelAndView("redirect:/chefMenu/confirmedOrder/"+order.getIdOrder());

//     }
//     private String getBaseUrl(HttpServletRequest req) {
//         return req.getScheme() + "://" +
//                 req.getServerName() + ":" +
//                 req.getServerPort() +
//                 req.getContextPath();
//     }
// }