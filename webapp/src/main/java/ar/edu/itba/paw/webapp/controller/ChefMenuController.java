package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

@Controller
public class ChefMenuController extends MainAbstractController{

    @Autowired
    public ChefMenuController(final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
        super(user_service, dish_service, image_service, category_service, neighborhood_service, order_service, order_details_service, email_service, chef_service);
    }

    @RequestMapping(method = RequestMethod.GET, path = "/chefMenu/{userId:\\d+}")
    public ModelAndView dishesByChef(@PathVariable("userId")int userId){

        // Cambiar la excepcion x alguna mas puntual
        // TODO: REPLICAR ESTE COMPORTAMIENTO PARA TODOS LOS OPTIONAL
        Chef u= chef_service.findChefById(userId).orElseThrow(RuntimeException::new);
        final ModelAndView mav = new ModelAndView("helloworld/chefMenu");
        List<Dish> dishes;
        dishes = dish_service.getDishByUser(userId);
        mav.addObject("user", u);

        mav.addObject("dishes", dishes);
        return mav;

    }

    //ChefMenu
    @RequestMapping(method = RequestMethod.POST, path ="/chefMenu/makeOrder")
    public ModelAndView makeOrder(@ModelAttribute("json") String j) {
//TODO: enviar a una vist de postOrder, mostrarle algun codigo de pedido y alguna boludes mas

        int id = getCurrentUser().getId();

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
        Optional<Dish> o = dish_service.getDishById(dish_ids[0]);
        if(!o.isPresent()){
            return new ModelAndView("error403");
        }
        Dish d = o.get();
        id_chef = d.getFk_user();
        //todo hacer que el status sea un fk a "Confirmada", "En camino", "Entregada" y con el Pago tambien
        Instant instant = Instant.now();
        Timestamp time = Timestamp.from(instant);
        Order order = order_service.create(id, id_chef, "a", time, "a");

        for(int i = 0;i<jsonArray.size();i++){
            order_details_service.create(order.getId_order(), dish_ids[i], cantidades[i]);
        }

//        order_details_service.create(order.getId_order(), dish_ids, cantidades);
        Optional<User> opt_chef = user_service.findById(id_chef);

        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");

        if(opt_chef.isPresent()){
            User chef = opt_chef.get();
            List<OrderDetails> list = order_details_service.getOrderDetails(order.getId_order());
            List<String> stringlist= new ArrayList<>();
            for(OrderDetails od : list){
                stringlist.add(od.toString());
            }
            params.put("orderDetails", stringlist);
            params.put("chefName", chef.getName());
            params.put("userName", getCurrentUser().getName());
            params.put("mail", getCurrentUser().getEmail());
            params.put("phone", getCurrentUser().getPhone_number());
            email_service.sendOrderEmail(chef.getEmail(), locale, params);

        }

//        ModelAndView modelAndView = ProfileController.myOrders();
//        return modelAndView;

        // Tiene q devolver lo de arriba

        return dishesByChef(id_chef);
    }

}
