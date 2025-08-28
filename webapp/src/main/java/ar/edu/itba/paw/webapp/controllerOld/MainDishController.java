//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.*;
//import ar.edu.itba.paw.models.Chef;
//import ar.edu.itba.paw.models.Dish;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.webapp.form.LoginForm;
//import ar.edu.itba.paw.webapp.form.SearchForm;
//import ar.edu.itba.paw.webapp.form.UserForm;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.io.ByteArrayResource;
//import org.springframework.core.io.Resource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Controller;
//import org.springframework.validation.BindingResult;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.ModelAndView;
//
//import javax.validation.Valid;
//import java.io.IOException;
//import java.util.Arrays;
//import java.util.List;
//
//
//@Controller
//public class MainDishController extends AbstractController{
//
//    private final DishService dishService;
//    private final CategoryService categoryService;
//    private final NeighborhoodService neighborhoodService;
//
//    protected int currentPage = 1;
//
//    @Autowired
//    public MainDishController(final DishService dishService, final CategoryService categoryService, final NeighborhoodService neighborhoodService, final ChefService chefService, final UserService userService) {
//        super(userService, chefService);
//        this.dishService = dishService;
//        this.categoryService = categoryService;
//        this.neighborhoodService = neighborhoodService;
//    }
//
//
//
//    @RequestMapping(method = RequestMethod.GET, path = "/landingDish/{page:\\d+}")
//    public ModelAndView showDishes(
//            @PathVariable(value = "page", required = false) Integer page,
//            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
//            @RequestParam(value = "category", required = false) int[] category,
//            @RequestParam(value = "orderBy", required = false, defaultValue = "0") int orderBy,
//            @RequestParam(value="minPrice", required = false, defaultValue = "0") String minPrice,
//            @RequestParam(value="maxPrice", required = false, defaultValue = "0") String maxPrice
//            //@RequestParam(value="rating", required=false, defaultValue="0") int rating
//            ) {
//
//
//        User current = getCurrentUser();
//
//        int minPriceValue;
//        int maxPriceValue;
//        try {
//            minPriceValue = Integer.parseInt(minPrice);
//            maxPriceValue = Integer.parseInt(maxPrice);
//        } catch (NumberFormatException e) {
//            return showDishes(page,neighborhood,category,orderBy,"0","0");
//        }
//
//        currentPage = page;
//        if(currentPage < 1){
//            currentPage = 1;
//        }
//        final ModelAndView mav = new ModelAndView("main/landingDish");
//        List <Dish> list = dishService.queryBuilder(neighborhood,category,current,currentPage,minPriceValue,maxPriceValue,orderBy/*, rating*/);
//        if(list.isEmpty() && currentPage != 1){
//            return showDishes(1,neighborhood,category,orderBy, minPrice, maxPrice/*, rating*/);
//        }
//        mav.addObject("categories", categoryService.getCategoriesAndCant(current));
//        mav.addObject("neighborhoods", neighborhoodService.getNeighborhoodsAndCant(current));
//        mav.addObject("selectedCats", category);
//        mav.addObject("selectedNeighbs", neighborhood);
//        mav.addObject("page", currentPage);
//        mav.addObject("dishes", list);
//        mav.addObject("isSearch",false);
//        mav.addObject("orderBy", orderBy);
//        mav.addObject("minPrice", minPrice);
//        mav.addObject("maxPrice", maxPrice);
//        //mav.addObject("rating", rating);
//        mav.addObject("nextPage",dishService.nextPage(category,neighborhood,currentPage,current,minPriceValue,maxPriceValue,orderBy/*, rating*/));
//        return mav;
//    }
//    @RequestMapping(method = RequestMethod.GET, path = "/searchDish")
//    public ModelAndView searchDish(@ModelAttribute("search") SearchForm form)  {
//
//        User current = getCurrentUser();
//        final ModelAndView mav = new ModelAndView("main/landingDish");
//        List<Dish> dishes = dishService.searchDishesByName(form.getText());
//        mav.addObject("categories", categoryService.getCategoriesAndCant(current));
//        mav.addObject("neighborhoods", neighborhoodService.getNeighborhoodsAndCant(current));
//        mav.addObject("page", currentPage);
//        mav.addObject("dishes", dishes);
//        mav.addObject("isSearch",true);
//        mav.addObject("searchResult",form.getText());
//        return mav;
//    }
//    @RequestMapping(method = RequestMethod.GET, path = "/landingDish")
//    public ModelAndView showDishes(
//            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
//            @RequestParam(value = "category", required = false) int[] category,
//            @RequestParam(value = "orderBy", required = false, defaultValue = "0") int orderBy,
//            @RequestParam(value="minPrice", required = false, defaultValue = "0") String minPrice,
//            @RequestParam(value="maxPrice", required = false, defaultValue = "0") String maxPrice
//            //,@RequestParam(value="rating", required=false, defaultValue="0") int rating
//            ) {
//
//        return showDishes(0, neighborhood, category, orderBy, minPrice, maxPrice/*, rating*/);
//    }
//
//
//}
