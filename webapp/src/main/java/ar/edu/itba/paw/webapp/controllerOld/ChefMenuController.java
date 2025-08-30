// package ar.edu.itba.paw.webapp.controller;

// import ar.edu.itba.paw.interfaces.*;
// import ar.edu.itba.paw.models.*;
// import ar.edu.itba.paw.webapp.exception.*;
// import ar.edu.itba.paw.webapp.form.OrderOneDishForm;
// import ar.edu.itba.paw.webapp.form.SearchInChefForm;
// import com.google.gson.Gson;
// import com.google.gson.JsonArray;
// import com.google.gson.JsonObject;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.core.Authentication;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.core.userdetails.UsernameNotFoundException;
// import org.springframework.stereotype.Controller;
// import org.springframework.validation.BindingResult;
// import org.springframework.web.bind.annotation.*;
// import org.springframework.web.servlet.ModelAndView;

// import javax.servlet.http.HttpServletRequest;
// import javax.validation.Valid;
// import java.sql.Timestamp;
// import java.time.Instant;
// import java.time.LocalDateTime;
// import java.util.*;

// @Controller
// public class ChefMenuController extends AbstractController{
//     private final static Logger LOGGER = LoggerFactory.getLogger(ChefMenuController.class);
//     private final DishService dishService;
//     private final CategoryService categoryService;
//     private final OrderService orderService;
//     private final OrderDetailsService orderDetailsService;

//     @Autowired
//     public ChefMenuController(final DishService dishService,
//                               final CategoryService categoryService,
//                               final OrderService orderService,
//                               final ChefService chefService,
//                               final UserService userService,
//                               final OrderDetailsService orderDetailsService) {
//         super(userService, chefService);
//         this.dishService = dishService;
//         this.categoryService = categoryService;
//         this.orderService = orderService;
//         this.orderDetailsService = orderDetailsService;
//     }

// //    @RequestMapping(method = RequestMethod.GET, path = "chefMenu/{chefId:\\d+}/searchDish")
// //    public ModelAndView searchDish(@PathVariable("chefId")int chefId,
// //                                   @Valid @ModelAttribute("search") SearchInChefForm form,
// //                                   final BindingResult errors)  {
// //
// //        LOGGER.atDebug().setMessage("Searching dishes which contain {} from chef {}").addArgument(form.getText()).addArgument(chefId).log();
// //        final ModelAndView mav = new ModelAndView("chefMenu/chefMenu");
// //        Chef chef = chefService.findChefById(chefId).orElseThrow(UserNotFoundException::new);
// //        mav.addObject("user", chef);
// //        mav.addObject("dishes", dishService.searchDishesByNameAndChef(form.getText(),chef));
// //        mav.addObject("isSearch",true);
// //        mav.addObject("searchResult",form.getText());
// //        return mav;
// //    }

//     @RequestMapping(method = RequestMethod.GET, path = "/chefMenu/{userId:\\d+}")
//     public ModelAndView dishesByChef(
//             @PathVariable("userId")int userId,
//             @RequestParam(value = "category", required = false) int[] category){
//         LOGGER.atDebug().setMessage("Dishes from chef {}").addArgument(userId).log();

//         if(getCurrentUser()!=null && userId == getCurrentUser().getId()){
//             return new ModelAndView("redirect:/profile/myProfile");
//         }

//         final ModelAndView mav = new ModelAndView("chefMenu/chefMenu");
//         Chef chef = chefService.findChefById(userId).orElseThrow(UserNotFoundException::new);
// //        List<Review> reviews = reviewService.getReviewsByChef(chef);
//         mav.addObject("user",chef);
// //        mav.addObject("reviews",reviews);

//         Category[] categories = null;
//         if(category != null) {
//             categories= new Category[category.length];
//             for (int i = 0; i < category.length; i++) {
//                 categories[i] = categoryService.getCategory(category[i]).orElse(null);
//             }
//         }

//         Menu menu = dishService.getMenuByChef(chef, categories);
//         User currentUser = getCurrentUser();
//         if(currentUser != null) {
//             Order order = orderService.lastUnfinishedOrder(currentUser, chef);
//             if (order != null) {
//                 order.setDetails(orderDetailsService.getOrderDetails(order.getIdOrder()));
//             }
//             mav.addObject("order",order);
//         }
//         mav.addObject("entries", menu.getEntries());
//         mav.addObject("mainDishes", menu.getMainDishes());
//         mav.addObject("desserts", menu.getDesserts());
//         mav.addObject("categories",categoryService.getCategoriesAndCantFromChef(chef));
//         mav.addObject("selectedCats", category);
//         mav.addObject("isSearch",false);
//         return mav;

//     }

//     // agregar a permisos q la orden le pertenezca
//     @RequestMapping(method = RequestMethod.GET, path = "/chefMenu/confirmedOrder/{orderId:\\d+}")
//     public ModelAndView confirmedOrder(@PathVariable("orderId")int orderId){
//         LOGGER.atDebug().setMessage("confirmed order {}").addArgument(orderId).log();
//         final ModelAndView mav = new ModelAndView("chefMenu/confirmedOrder");
//         Order order = orderService.getOrderByIdWithDetail(orderId);
//         if(order == null){
//             throw new OrderNotFoundException();
//         }
//         mav.addObject("order",order);

//         return mav;

//     }

//     @RequestMapping(method = RequestMethod.GET, path = "/chefMenu/confirmedOrder/{orderId:\\d+}/{code:\\d+}")
//     public ModelAndView finishedOrder(@PathVariable("orderId")int orderId,
//                                       @PathVariable("code")int code,
//                                       HttpServletRequest request){
//         LOGGER.atDebug().setMessage("finished order {}").addArgument(orderId).log();
//         orderService.finishOrder(orderId, code, getCurrentUser() ,getBaseUrl(request),request.getLocale());
//         return new ModelAndView("redirect:/order/orderDetail/"+orderId);
//     }


//     @RequestMapping(method = RequestMethod.POST, path ="/chefMenu/{chef:\\d+}/makeOrder")
//     public ModelAndView makeOrder(@ModelAttribute("json") String j,
//                                   @PathVariable("chef")int chefId,
//                                   HttpServletRequest request) {

//         if(getCurrentUser()!=null && chefId == getCurrentUser().getId()){
//             return new ModelAndView("redirect:/profile/myProfile");
//         }

//         if(j.length() <2){
//             return new ModelAndView("redirect:/chefMenu/"+chefId);
//         }


//         Chef chef = chefService.findChefById(chefId).orElseThrow(ChefNotFoundException::new);
//         User current = getCurrentUser();
//         if(current == null || chef == null) {
//             throw new UserNotFoundException();
//         }
//         Gson gson = new Gson();
//         JsonArray jsonArray = gson.fromJson(j, JsonArray.class);
//         int[] dishIds = new int[jsonArray.size()];
//         int[] cantidades = new int[jsonArray.size()];
//         for (int i = 0; i < jsonArray.size(); i++) {
//             JsonObject jsonObject = jsonArray.get(i).getAsJsonObject();
//             dishIds[i] = jsonObject.get("id").getAsInt();
//             cantidades[i] = jsonObject.get("cant").getAsInt();
//             if(!dishService.isValid(chef,dishIds[i],cantidades[i])){
//                 throw new InvalidOrderException();
//             }
//         }
//         LocalDateTime time = LocalDateTime.now();
//         Order order =orderService.create(current, chef, time, dishIds,cantidades);
//         return confirmedOrder(order.getIdOrder());
//     }


//     @RequestMapping(method = RequestMethod.GET, path ="/chefMenu/{chef:\\d+}/makeOrder")
//     public ModelAndView makeOrder(@PathVariable("chef")int chefId) {
//         return dishesByChef(chefId,null);
//     }

//     @RequestMapping(method = RequestMethod.GET, path ="/chefMenu/{chef:\\d+}/makeOrderRating")
//     public ModelAndView makeOrderRating(@PathVariable("chef")int chefId) {
//         return dishesByChef(chefId,null);
//     }

//     @RequestMapping(method = RequestMethod.POST, path ="/chefMenu/{chef:\\d+}/makeOrderRating")
//     public ModelAndView makeOrderRating(@ModelAttribute("json") String j,
//                                         @PathVariable("chef")int chefId,
//                                         HttpServletRequest request) {
//         if(j.length() <2){
//             return new ModelAndView("redirect:/chef/rating/"+chefId);
//         }
//         Chef chef = chefService.findChefById(chefId).orElseThrow(ChefNotFoundException::new);
//         User current = getCurrentUser();
//         if(current == null || chef == null) {
//             throw new UserNotFoundException();
//         }
//         Gson gson = new Gson();
//         JsonArray jsonArray = gson.fromJson(j, JsonArray.class);
//         int[] dishIds = new int[jsonArray.size()];
//         int[] cantidades = new int[jsonArray.size()];
//         for (int i = 0; i < jsonArray.size(); i++) {
//             JsonObject jsonObject = jsonArray.get(i).getAsJsonObject();
//             dishIds[i] = jsonObject.get("id").getAsInt();
//             cantidades[i] = jsonObject.get("cant").getAsInt();
//             if(!dishService.isValid(chef,dishIds[i],cantidades[i])){
//                 throw new InvalidOrderException();
//             }
//         }
//         LocalDateTime time = LocalDateTime.now();
//         Order order =orderService.create(current, chef, time, dishIds,cantidades);
//         return new ModelAndView("redirect:/chef/rating/"+chef.getId());
//     }
//     private String getBaseUrl(HttpServletRequest req) {
//         return req.getScheme() + "://" +
//                 req.getServerName() + ":" +
//                 req.getServerPort() +
//                 req.getContextPath();
//     }


// }
