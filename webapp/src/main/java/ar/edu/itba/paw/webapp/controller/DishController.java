package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
import ar.edu.itba.paw.webapp.form.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.models.Dish;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletInputStream;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.Principal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

import org.springframework.security.core.context.SecurityContextHolder;


@Controller
public class DishController {
    private final DishService dishService;
    private final CategoryService categoryService;
    private final NeighborhoodService neighborhoodService;
    private final UserService userService;
    private final ChefService chefService;
    private final OrderService orderService;


    @Autowired
    public DishController(final UserService userService, final DishService dishService, final CategoryService categoryService, final NeighborhoodService neighborhoodService, final ChefService chefService, final OrderService orderService) {
        this.dishService = dishService;
        this.categoryService = categoryService;
        this.neighborhoodService = neighborhoodService;
        this.userService = userService;
        this.chefService = chefService;
        this.orderService = orderService;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/dish/createDish")
    public ModelAndView createDish(@Valid @ModelAttribute("dishform") DishForm form,
                                   final BindingResult errors ) throws IOException {
        if (errors.hasErrors()) {
            return createDish(form);
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName(); // Nombre de usuario, en este caso el email

        Optional<User> u = userService.findByMail(mail);
        User user = u.get();
        final Dish dish = dishService.create(form.getName(), form.getCategory(), form.getDescription(), form.getStock(), true, form.getPrice(), form.getStep(), form.getImage(), user.getId());
        OrderOneDishForm o = new OrderOneDishForm();
        return showSelectedDish(dish.getId(),o);
    }

    //Dish
    @RequestMapping(method = RequestMethod.GET, path = "/dish/createDish")
    public ModelAndView createDish(@ModelAttribute("dishform") DishForm form) {

        final ModelAndView mav = new ModelAndView("dish/createDish");
        List<Category> categories = categoryService.getCategories();
        mav.addObject("categories", categories);

        List<Neighborhood> neighborhoods = neighborhoodService.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        return mav;
    }



    @RequestMapping(method = RequestMethod.GET, path ="/dish/showSelectedDish/{dishId:\\d+}")
    public ModelAndView showSelectedDish(
            @PathVariable("dishId")int dishId,
            @ModelAttribute("orderForm") OrderOneDishForm form
            ) {

        final ModelAndView mav = new ModelAndView("dish/showSelectedDish");

        Optional<Dish> dishOptional = dishService.getDishById(dishId);
        if (dishOptional.isPresent()) {
            Dish dish = dishOptional.get();
            mav.addObject("dish", dish);
            List<Neighborhood> neighborhoods = neighborhoodService.getNeighborhoods();
            mav.addObject("neighborhoods", neighborhoods);


            mav.addObject("chef", chefService.findChefById(dish.getFkUser()).orElseThrow(ChefNotFoundException::new));


        } else {
            mav.addObject("errorMessage", "El plato seleccionado no esta disponible.");
        }
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path ="/dish/showSelectedDish/{dishId:\\d+}")
    public ModelAndView showSelectedDish(
            @PathVariable("dishId")int dishId,
            @Valid @ModelAttribute("orderForm") OrderOneDishForm form,
            BindingResult error,
            @ModelAttribute("currentUser") User current,
            HttpServletRequest request) {
        Dish d = dishService.getDishById(dishId).orElseThrow(DishNotFoundException::new);
        int stock =d.getStock();

        if(form.getCant() > stock){
            error.rejectValue("cant", "cant.exceeded", "La cantidad no puede superar el stock maximo ("+stock+")");
        }
        if(error.hasErrors()){
            return showSelectedDish(dishId,form);
        }

        int id = current.getId();


        int idChef = d.getFkUser();

        Instant instant = Instant.now();
        Timestamp time = Timestamp.from(instant);

        Order order = orderService.create(id, idChef, time, "a",dishId,form.getCant(),getBaseUrl(request));

        // LO DE MANDAR MAIL SACARLO DE ACA
       /* User chef = userService.findById(idChef).orElseThrow(ChefNotFoundException::new);

        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");

        List<OrderDetails> list = orderDetailsService.getOrderDetails(order.getIdOrder());
        List<String> stringlist= new ArrayList<>();
        for(OrderDetails od : list){
            stringlist.add(od.toString());
        }
        params.put("orderDetails", stringlist);
        params.put("chefName", chef.getName());
        params.put("userName", current.getName());
        params.put("mail", current.getEmail());
        params.put("phone", current.getPhoneNumber());
*/
        // TODO: hacer q el mail se mande desde el service
        //email_service.sendOrderEmail(chef.getEmail(), locale, params);

        return new ModelAndView("redirect:/profile/myOrders");

    }
    public String getBaseUrl(HttpServletRequest req) {
        return req.getScheme() + "://" +
                req.getServerName() + ":" +
                req.getServerPort() +
                req.getContextPath();
    }
}