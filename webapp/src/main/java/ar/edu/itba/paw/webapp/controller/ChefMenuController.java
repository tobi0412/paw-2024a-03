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

import javax.validation.Valid;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

@Controller
public class ChefMenuController {
    private final static Logger LOGGER = LoggerFactory.getLogger(ChefMenuController.class);
    private final DishService dish_service;
    private final CategoryService category_service;
    private final UserService user_service;
    private final OrderService order_service;
    private final OrderDetailsService order_details_service;
    private final EmailService email_service;
    private final ChefService chef_service;

    protected int current_page = 1;

    @Autowired
    public ChefMenuController(final UserService user_service, final DishService dish_service, final CategoryService category_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
        this.dish_service = dish_service;
        this.category_service = category_service;
        this.order_service = order_service;
        this.order_details_service = order_details_service;
        this.user_service = user_service;
        this.email_service = email_service;
        this.chef_service = chef_service;
    }


    @RequestMapping(method = RequestMethod.POST, path = "chefMenu/searchDish")
    public ModelAndView searchDish(@Valid @ModelAttribute("search") SearchInChefForm form,
                                   final BindingResult errors)  {
        Chef u= chef_service.findChefById(form.getIdChef()).orElseThrow(UserNotFoundException::new);
        LOGGER.atDebug().setMessage("Searching dishes which contain {} from chef {}").addArgument(form.getText()).addArgument(form.getIdChef()).log();
        final ModelAndView mav = new ModelAndView("chefMenu/chefMenu");
        List<Dish> dishes = dish_service.searchDishesByNameAndChef(form.getText(),form.getIdChef());
        mav.addObject("user", u);
        mav.addObject("dishes", dishes);
        mav.addObject("isSearch",true);
        mav.addObject("searchResult",form.getText());
        return mav;
    }
    @RequestMapping(method = RequestMethod.GET, path = "/chefMenu/{userId:\\d+}")
    public ModelAndView dishesByChef(
            @PathVariable("userId")int userId,
            @RequestParam(value = "category", required = false) int[] category){


        // TODO: REPLICAR ESTE COMPORTAMIENTO PARA TODOS LOS OPTIONAL
        Chef u= chef_service.findChefById(userId).orElseThrow(UserNotFoundException::new);
        final ModelAndView mav = new ModelAndView("chefMenu/chefMenu");
        List<Dish> dishes;
        if(category == null) {
            dishes = dish_service.getDishByUser(userId);
        }else{
            dishes = dish_service.getDishByUserAndCategories(userId,category);
        }
        List<Category> categories = category_service.getCategoriesAndCantFromChef(userId);
        LOGGER.atDebug().setMessage("Dishes from chef {}").addArgument(userId).log();
        mav.addObject("categories",categories);
        mav.addObject("user", u);
        mav.addObject("dishes", dishes);
        mav.addObject("selected_cats", category);
        mav.addObject("isSearch",false);

        return mav;

    }

    //ChefMenu
    @RequestMapping(method = RequestMethod.POST, path ="/chefMenu/makeOrder")
    public ModelAndView makeOrder(@ModelAttribute("json") String j, @ModelAttribute("currentUser") User current) {
//TODO: enviar a una vist de postOrder, mostrarle algun codigo de pedido y alguna boludes mas

        int id = current.getId();

        Gson gson = new Gson();
        JsonArray jsonArray = gson.fromJson(j, JsonArray.class);
        int[] dish_ids = new int[jsonArray.size()];
        int[] cantidades = new int[jsonArray.size()];

        for (int i = 0; i < jsonArray.size(); i++) {

            JsonObject jsonObject = jsonArray.get(i).getAsJsonObject();
            dish_ids[i] = jsonObject.get("id").getAsInt();
            cantidades[i] = jsonObject.get("cant").getAsInt();
            int newStock = dish_service.decreaseStock(dish_ids[i],cantidades[i]);
            if(newStock == -1){
                // TODO: NO HAY SUFICIENTE STOCK
            }
        }
        int id_chef;
        Dish d = dish_service.getDishById(dish_ids[0]).orElseThrow(DishNotFoundException::new);
        id_chef = d.getFk_user();
        //todo hacer que el status sea un fk a "Confirmada", "En camino", "Entregada" y con el Pago tambien
        Instant instant = Instant.now();
        Timestamp time = Timestamp.from(instant);
        Order order = order_service.create(id, id_chef, time, "a");

        for(int i = 0;i<jsonArray.size();i++){
            order_details_service.create(order.getId_order(), dish_ids[i], cantidades[i]);
        }

        User chef = user_service.findById(id_chef).orElseThrow(()-> new UsernameNotFoundException("Chef not found"));

        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");

        List<OrderDetails> list = order_details_service.getOrderDetails(order.getId_order());
        List<String> stringlist= new ArrayList<>();
        for(OrderDetails od : list){
            stringlist.add(od.toString());
        }
        params.put("orderDetails", stringlist);
        params.put("chefName", chef.getName());
        params.put("userName", current.getName());
        params.put("mail", current.getEmail());
        params.put("phone", current.getPhone_number());
        email_service.sendOrderEmail(chef.getEmail(), locale, params);

        return new ModelAndView("redirect:/profile/myOrders");
    }

//    @RequestMapping(method = RequestMethod.GET, path ="/chefMenu/orderOneDish")
//    public ModelAndView orderOneDish(@ModelAttribute("orderForm") OrderOneDishForm form) {
//        return new ModelAndView("redirect:/dish/showSelectedDish/" +form.getIdDish());
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path ="/chefMenu/orderOneDish")
//    public ModelAndView orderOneDish(@Valid @ModelAttribute("orderForm") OrderOneDishForm form, BindingResult error) {
//
//        if(error.hasErrors()){
//            return orderOneDish(form);
//        }
//
//        int id = getCurrentUser().getId();
//
//        Dish d = dish_service.getDishById(form.getIdDish()).orElseThrow(DishNotFoundException::new);
//        int id_chef = d.getFk_user();
//
//        Instant instant = Instant.now();
//        Timestamp time = Timestamp.from(instant);
//        Order order = order_service.create(id, id_chef, time, "a");
//
//        order_details_service.create(order.getId_order(), form.getIdDish(), form.getCant());
//
//        User chef = user_service.findById(id_chef).orElseThrow(ChefNotFoundException::new);
//
//        Map<String, Object> params = new HashMap<>();
//        Locale locale = new Locale("es");
//
//        List<OrderDetails> list = order_details_service.getOrderDetails(order.getId_order());
//        List<String> stringlist= new ArrayList<>();
//        for(OrderDetails od : list){
//            stringlist.add(od.toString());
//        }
//        params.put("orderDetails", stringlist);
//        params.put("chefName", chef.getName());
//        params.put("userName", getCurrentUser().getName());
//        params.put("mail", getCurrentUser().getEmail());
//        params.put("phone", getCurrentUser().getPhone_number());
//        email_service.sendOrderEmail(chef.getEmail(), locale, params);
//
//        return new ModelAndView("redirect:/profile/myOrders");
//    }
//
}
