package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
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
    private final DishService dishService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final OrderService orderService;
    private final OrderDetailsService orderDetailsService;
    private final EmailService emailService;
    private final ChefService chefService;


    @Autowired
    public ChefMenuController(final UserService userService, final DishService dishService, final CategoryService categoryService, final OrderService orderService, final OrderDetailsService orderDetailsService, final EmailService emailService, final ChefService chefService) {
        this.dishService = dishService;
        this.categoryService = categoryService;
        this.orderService = orderService;
        this.orderDetailsService = orderDetailsService;
        this.userService = userService;
        this.emailService = emailService;
        this.chefService = chefService;
    }


    @RequestMapping(method = RequestMethod.POST, path = "chefMenu/searchDish")
    public ModelAndView searchDish(@Valid @ModelAttribute("search") SearchInChefForm form,
                                   final BindingResult errors)  {
        Chef u= chefService.findChefById(form.getIdChef()).orElseThrow(UserNotFoundException::new);
        LOGGER.atDebug().setMessage("Searching dishes which contain {} from chef {}").addArgument(form.getText()).addArgument(form.getIdChef()).log();
        final ModelAndView mav = new ModelAndView("chefMenu/chefMenu");
        List<Dish> dishes = dishService.searchDishesByNameAndChef(form.getText(),form.getIdChef());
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
        Chef u= chefService.findChefById(userId).orElseThrow(UserNotFoundException::new);
        final ModelAndView mav = new ModelAndView("chefMenu/chefMenu");
        List<Dish> dishes;
        if(category == null) {
            dishes = dishService.getDishByUser(userId);
        }else{
            dishes = dishService.getDishByUserAndCategories(userId,category);
        }
        List<Category> categories = categoryService.getCategoriesAndCantFromChef(userId);
        LOGGER.atDebug().setMessage("Dishes from chef {}").addArgument(userId).log();
        mav.addObject("categories",categories);
        mav.addObject("user", u);
        mav.addObject("dishes", dishes);
        mav.addObject("selectedCats", category);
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
        int[] dishIds = new int[jsonArray.size()];
        int[] cantidades = new int[jsonArray.size()];

        for (int i = 0; i < jsonArray.size(); i++) {

            JsonObject jsonObject = jsonArray.get(i).getAsJsonObject();
            dishIds[i] = jsonObject.get("id").getAsInt();
            cantidades[i] = jsonObject.get("cant").getAsInt();
            int newStock = dishService.decreaseStock(dishIds[i],cantidades[i]);
            if(newStock == -1){
                // TODO: NO HAY SUFICIENTE STOCK
            }
        }
        int idChef;
        Dish d = dishService.getDishById(dishIds[0]).orElseThrow(DishNotFoundException::new);
        idChef = d.getFkUser();
        //todo hacer que el status sea un fk a "Confirmada", "En camino", "Entregada" y con el Pago tambien
        Instant instant = Instant.now();
        Timestamp time = Timestamp.from(instant);
        Order order = orderService.create(id, idChef, time, "a");

        for(int i = 0;i<jsonArray.size();i++){
            orderDetailsService.create(order.getIdOrder(), dishIds[i], cantidades[i]);
        }

        User chef = userService.findById(idChef).orElseThrow(()-> new UsernameNotFoundException("Chef not found"));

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
        emailService.sendOrderEmail(chef.getEmail(), locale, params);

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
