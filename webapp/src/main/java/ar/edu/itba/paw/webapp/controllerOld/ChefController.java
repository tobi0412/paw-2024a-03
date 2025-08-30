//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.*;
//import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.webapp.exception.DishNotFoundException;
//import ar.edu.itba.paw.webapp.exception.OrderNotFoundException;
//import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
//import ar.edu.itba.paw.webapp.form.DishForm;
//import ar.edu.itba.paw.webapp.form.UpdateDishForm;
//import ar.edu.itba.paw.webapp.form.UpdateStatusPayment;
//import ar.edu.itba.paw.webapp.form.UpdateStockForm;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.validation.BindingResult;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.ModelAndView;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.validation.Valid;
//import java.io.IOException;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Optional;
//
//@Controller
//public class ChefController extends AbstractController {
//
//    private final static Logger LOGGER = LoggerFactory.getLogger(ChefController.class);
//    private final DishService dishService;
//    private final CategoryService categoryService;
//    private final NeighborhoodService neighborhoodService;
//    private final OrderService orderService;
//    private final ReviewService reviewService;
//
//    private int currentPage=1;
//
//    private int currentReviewPage = 1;
//
//
//    @Autowired
//    public ChefController(final UserService userService,
//                          final ChefService chefService,
//                          final DishService dishService,
//                          final CategoryService categoryService,
//                          final NeighborhoodService neighborhoodService,
//                          final OrderService orderService,
//                          final ReviewService reviewService) {
//        super(userService,chefService);
//        this.dishService = dishService;
//        this.categoryService = categoryService;
//        this.neighborhoodService = neighborhoodService;
//        this.orderService = orderService;
//        this.reviewService = reviewService;
//    }
//
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/myDishes")
//    public ModelAndView myDishes(@ModelAttribute("updateStockForm") UpdateStockForm form){
//        User current = getCurrentUser();
//        final ModelAndView mav = new ModelAndView("chef/myDishes");
//        LOGGER.atDebug().setMessage("Showing my dishes").log();
//        mav.addObject("dishes", dishService.getDishByUserWithoutStatus(current));
//        return mav;
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path = "/chef/updateStockDish/{dishId:\\d+}")
//    public ModelAndView updateStockDish(@Valid @ModelAttribute("updateStockForm") UpdateStockForm form,
//                                        final BindingResult errors,
//                                        @PathVariable(value = "dishId", required = true) int dishId){
//       if(errors.hasErrors() ){
//            LOGGER.atInfo().setMessage("Update stock form empty or negative").log();
//            return updateStockDish(form,dishId);
//        }
//
//        dishService.updateStock( form.getStock(), dishId);
//        LOGGER.atDebug().setMessage("Update stock and recirect to myDishes").log();
//        return new ModelAndView("redirect:/chef/myDishes");
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/updateStockDish/{dishId:\\d+}")
//    public ModelAndView updateStockDish(@ModelAttribute("updateStockForm") UpdateStockForm form,
//                                        @PathVariable int dishId){
//        return new ModelAndView("redirect:/chef/myDishes");
//    }
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/mySales")
//    public ModelAndView mySales() {
//        return new ModelAndView("redirect:/chef/mySales/1/1");
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/mySales/{code:\\d+}")
//    public ModelAndView mySales(@PathVariable(value = "code", required = true) int code) {
//        return new ModelAndView("redirect:/chef/mySales/"+code+"/1");
//    }
//
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/mySales/{code:\\d+}/{page:\\d+}")
//    public ModelAndView mySales(@PathVariable(value = "code", required = true) int code,
//                                @PathVariable(value = "page", required = true) Integer page){
//        User current = getCurrentUser();
//        final ModelAndView mav = new ModelAndView("chef/mySales");
//        if(page == null || page < 1){
//            currentPage = 1;
//        }else{
//            currentPage = page;
//        }
//        List<Order> sales;
//        if(code == 1) {
//            sales = orderService.getOrdersFromChefByStatus((Chef) current,1,currentPage);
//            mav.addObject("nextPage",orderService.nextPage((Chef) current,1,currentPage));
//        }
//        else if(code == 2) {
//            sales = orderService.getOrdersFromChefByStatus((Chef) current,4,currentPage);
//            mav.addObject("nextPage",orderService.nextPage((Chef) current,4,currentPage));
//        }
//        else if(code == 3) {
//            sales = orderService.getOrdersFromChefByStatus((Chef) current,5,currentPage);
//            mav.addObject("nextPage",orderService.nextPage((Chef) current,5,currentPage));
//        }
//        else if(code == 4) {
//            sales = orderService.getOrdersFromChefByStatus((Chef) current,3,currentPage);
//            mav.addObject("nextPage",orderService.nextPage((Chef) current,3,currentPage));
//        }else if(code == 5) {
//            sales = orderService.getOrdersFromChefByStatus((Chef) current,6,currentPage);
//            mav.addObject("nextPage",orderService.nextPage((Chef) current,6,currentPage));
//        }
//        else{
//            LOGGER.atError().setMessage("An error has ocurred, 404").log();
//            return new ModelAndView("redirect:/errors/error404");
//        }
//        if(sales.isEmpty() && currentPage != 1){
//            return mySales(code,1);
//        }
//        LOGGER.atDebug().setMessage("Getting {} from my sales").addArgument(code).log();
//        mav.addObject("cants",orderService.getCantSales((Chef) current));
//        mav.addObject("user", current);
//        mav.addObject("sales", sales);
//        mav.addObject("code",code);
//
//        return mav;
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/updateStatusPayment/{idOrder:\\d+}/{newStatus:\\d+}")
//    public ModelAndView updateStatusPayment(@PathVariable(value = "idOrder", required = true) int idOrder,
//                                            @PathVariable(value = "newStatus", required = true) int newStatus) {
//        if (newStatus <= 3) {
//            return new ModelAndView("redirect:/chef/mySales/1/1");
//        } else {
//            return new ModelAndView("redirect:/chef/mySales/2/1");
//        }
//    }
//
//        @RequestMapping(method = RequestMethod.POST, path = "/chef/updateStatusPayment/{idOrder:\\d+}/{newStatus:\\d+}")
//    public ModelAndView updateStatusPayment(@PathVariable(value = "idOrder", required = true) int idOrder,
//                                            @PathVariable(value = "newStatus", required = true) int newStatus,
//                                            HttpServletRequest request){
//        Order myOrder = orderService.getOrderById(idOrder).orElseThrow(OrderNotFoundException::new);
//        if(newStatus == 6){
//            orderService.rejectPayment(idOrder, getBaseUrl(request), request.getLocale());
//            return new ModelAndView("redirect:/chef/mySales/2/1");
//        }else {
//            if(newStatus == 7){
//                orderService.updatePaymentStatus(idOrder, OrderStatus.READY_FOR_PICKUP.getCode() + 1, getBaseUrl(request), request.getLocale(),true);
//            }else if(newStatus == 8){
//                orderService.updatePaymentStatus(idOrder, 6, getBaseUrl(request), request.getLocale(),true);
//            }else {
//                if(myOrder.getPaymentMethod().getCode() == PaymentMethod.CASH.getCode()){
//                    if(newStatus == 2){
//                        orderService.updatePaymentStatus(idOrder,OrderStatus.REJECTED.getCode(), getBaseUrl(request),request.getLocale(),true);
//                    }else {
//                        orderService.updatePaymentStatus(idOrder, OrderStatus.PAYMENT_MADE.getCode(), getBaseUrl(request), request.getLocale(), true);
//                    }
//                }else {
//                    orderService.updatePaymentStatus(idOrder, newStatus + 1, getBaseUrl(request), request.getLocale(),true);
//                }
//            }
//            LOGGER.atDebug().setMessage("Update status payment").log();
//            if (newStatus <= 3) {
//                return new ModelAndView("redirect:/chef/mySales/1/1");
//            } else if(newStatus == 8){
//                return new ModelAndView("redirect:/chef/mySales/5/1");
//            }else {
//                return new ModelAndView("redirect:/chef/mySales/2/1");
//            }
//        }
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/deleteDish/{dishId:\\d+}")
//    public ModelAndView deleteDish( @PathVariable int dishId) {
//        User current = getCurrentUser();
//        dishService.deleteDish(current.getId(),dishId);
//        LOGGER.atDebug().setMessage("Dish {} deleted").addArgument(dishId).log();
//        return new ModelAndView("redirect:/chef/myDishes?deleted=1");
//
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/changeAvailability/{dishId:\\d+}")
//    public ModelAndView changeAvailability(
//            @PathVariable int dishId,
//            @RequestParam(value = "available", required = true) boolean available) {
//        LOGGER.atDebug().setMessage("Change availability dish {} to {}").addArgument(dishId).addArgument(available).log();
//        dishService.setAvailability(dishId,available);
//        return new ModelAndView("redirect:/chef/myDishes");
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/editDish/{dishId:\\d+}")
//    public ModelAndView editDish(@PathVariable int dishId,
//                                 @ModelAttribute("UpdateDishForm") UpdateDishForm form) {
//
//        LOGGER.atDebug().setMessage("Edit dish dish {} ").addArgument(dishId).log();
//        final ModelAndView mav = new ModelAndView("dish/editDish");
//        mav.addObject("categories", categoryService.getCategories());
//        mav.addObject("neighborhoods", neighborhoodService.getNeighborhoods());
//        Dish dish = dishService.getDishById(dishId).orElseThrow(DishNotFoundException::new);
//        mav.addObject("dish",dish);
//        if(form.getName() == null && form.getDescription() == null && form.getPrice() == null) {
//            form.setName(dish.getName());
//            form.setCategory(dish.getCategory().getId());
//            form.setDescription(dish.getDescription());
//            form.setPrice(dish.getPrice());
//            form.setStock(dish.getStock());
//            form.setStep(dish.getStep().getCode());
//        }
//        return mav;
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path = "/chef/editDish/{dishId:\\d+}")
//    public ModelAndView editDish(@PathVariable int dishId,
//                                 @ModelAttribute("UpdateDishForm") UpdateDishForm form,
//                                 final BindingResult errors) throws IOException {
//
//        if(errors.hasErrors()){
//            return editDish(dishId,form);
//        }
//        Category category = categoryService.getCategory(form.getCategory()).orElse(null);
//        dishService.updateDish(dishId, form.getName(), category, form.getDescription(), form.getStock(), form.getPrice(), Step.fromCode(form.getStep()), form.getImage());
//        return new ModelAndView("redirect:/chef/myDishes");
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/rating/{chefId:\\d+}")
//    public ModelAndView chefRating(@PathVariable int chefId,
//                                   @RequestParam(value ="orderBy", required = false, defaultValue = "0") int orderBy
//                                   ){
//        return new ModelAndView("redirect:/chef/rating/"+chefId+"/1");
//    }
//
//    @RequestMapping(method = RequestMethod.GET, path = "/chef/rating/{chefId:\\d+}/{page:\\d+}")
//    public ModelAndView chefRating(@PathVariable int chefId,
//                                   @PathVariable int page,
//                                   @RequestParam(value ="orderBy", required = false, defaultValue = "0") int orderBy
//                                   ){
//        currentReviewPage = page;
//        if(currentReviewPage < 1){
//            currentReviewPage = 1;
//        }
//        final ModelAndView mav = new ModelAndView("chef/rating");
//        Chef chef = chefService.findChefById(chefId).orElseThrow(UserNotFoundException::new);
//        List<Review> reviews = reviewService.getReviewsByChef(chef, orderBy,currentReviewPage);
//        int[] ratingQuantity = reviewService.getRatingQuantity(chef);
//        mav.addObject("chef", chef);
//        mav.addObject("reviews", reviews);
//        mav.addObject("ratingQuantity", ratingQuantity);
//        mav.addObject("orderBy", orderBy);
//        mav.addObject("nextPage",reviewService.nextPage(chef,currentReviewPage));
//        return mav;
//    }
//
//    private String getBaseUrl(HttpServletRequest req) {
//        return req.getScheme() + "://" +
//                req.getServerName() + ":" +
//                req.getServerPort() +
//                req.getContextPath();
//    }
//}
