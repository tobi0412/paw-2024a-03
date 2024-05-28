package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.ChefNotFoundException;
import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.OrderOneDishForm;
import ar.edu.itba.paw.webapp.form.SearchInChefForm;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

@Controller
public class ChefMenuController {
    private final static Logger LOGGER = LoggerFactory.getLogger(ChefMenuController.class);
    private final DishService dishService;
    private final CategoryService categoryService;
    private final OrderService orderService;
    private final ChefService chefService;


    @Autowired
    public ChefMenuController( final DishService dishService, final CategoryService categoryService, final OrderService orderService, final ChefService chefService) {
        this.dishService = dishService;
        this.categoryService = categoryService;
        this.orderService = orderService;
        this.chefService = chefService;
    }

    @RequestMapping(method = RequestMethod.GET, path = "chefMenu/{chefId:\\d+}/searchDish")
    public ModelAndView searchDish(@PathVariable("chefId")int chefId,
                                   @Valid @ModelAttribute("search") SearchInChefForm form,
                                   final BindingResult errors)  {

        LOGGER.atDebug().setMessage("Searching dishes which contain {} from chef {}").addArgument(form.getText()).addArgument(chefId).log();
        final ModelAndView mav = new ModelAndView("chefMenu/chefMenu");
        Chef chef = chefService.findChefById(chefId).orElseThrow(UserNotFoundException::new);
        mav.addObject("user", chef);
        mav.addObject("dishes", dishService.searchDishesByNameAndChef(form.getText(),chef));
        mav.addObject("isSearch",true);
        mav.addObject("searchResult",form.getText());
        return mav;
    }

    // TODO: RECIBE ARRAY DE CATEGORIES - VER SI SIRVE
    @RequestMapping(method = RequestMethod.GET, path = "/chefMenu/{userId:\\d+}")
    public ModelAndView dishesByChef(
            @PathVariable("userId")int userId,
            @RequestParam(value = "category", required = false) int[] category){
        LOGGER.atDebug().setMessage("Dishes from chef {}").addArgument(userId).log();

        final ModelAndView mav = new ModelAndView("chefMenu/chefMenu");
        Chef chef = chefService.findChefById(userId).orElseThrow(UserNotFoundException::new);
        mav.addObject("user",chef);

        Category[] categories = null;
        if(category != null) {
            categories= new Category[category.length];
            for (int i = 0; i < category.length; i++) {
                categories[i] = categoryService.getCategory(category[i]).orElse(null);
            }
        }

        Menu menu = dishService.getMenuByChef(chef, categories);;
        mav.addObject("entries", menu.getEntries());
        mav.addObject("mainDishes", menu.getMainDishes());
        mav.addObject("desserts", menu.getDesserts());

        mav.addObject("categories",categoryService.getCategoriesAndCantFromChef(chef));
        mav.addObject("selectedCats", category);
        mav.addObject("isSearch",false);
        return mav;

    }

    @RequestMapping(method = RequestMethod.POST, path ="/chefMenu/makeOrder")
    public ModelAndView makeOrder(@ModelAttribute("json") String j,
                                  @ModelAttribute("currentUser") User current,
                                  HttpServletRequest request) {
        if(current == null){
            throw new UserNotFoundException();
        }
        Gson gson = new Gson();
        JsonArray jsonArray = gson.fromJson(j, JsonArray.class);
        int[] dishIds = new int[jsonArray.size()];
        int[] cantidades = new int[jsonArray.size()];
        for (int i = 0; i < jsonArray.size(); i++) {
            JsonObject jsonObject = jsonArray.get(i).getAsJsonObject();
            dishIds[i] = jsonObject.get("id").getAsInt();
            cantidades[i] = jsonObject.get("cant").getAsInt();
        }
        Dish d = dishService.getDishById(dishIds[0]).orElseThrow(DishNotFoundException::new);
        Instant instant = Instant.now();
        Timestamp time = Timestamp.from(instant);
        Order order =orderService.create(current, d.getChef(), time, dishIds,cantidades,getBaseUrl(request),request.getLocale());
        return new ModelAndView("redirect:/order/orderDetail/"+order.getIdOrder());

    }
    private String getBaseUrl(HttpServletRequest req) {
        return req.getScheme() + "://" +
                req.getServerName() + ":" +
                req.getServerPort() +
                req.getContextPath();
    }


}
