// package ar.edu.itba.paw.webapp.controller;

// import ar.edu.itba.paw.interfaces.*;
// import ar.edu.itba.paw.models.Chef;
// import ar.edu.itba.paw.models.User;
// import ar.edu.itba.paw.webapp.form.SearchForm;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Controller;
// import org.springframework.validation.BindingResult;
// import org.springframework.web.bind.annotation.*;
// import org.springframework.web.servlet.ModelAndView;

// import javax.validation.Valid;
// import java.util.List;


// @Controller
// public class MainChefController extends AbstractController {

//     private final CategoryService categoryService;
//     private final NeighborhoodService neighborhoodService;

//     protected int currentPage = 1;

//     @Autowired
//     public MainChefController(final CategoryService categoryService, final NeighborhoodService neighborhoodService, final ChefService chefService, final UserService userService) {
//         super(userService,chefService);
//         this.categoryService = categoryService;
//         this.neighborhoodService = neighborhoodService;
//     }


//     @RequestMapping(method = RequestMethod.GET, path = "/landingChef/{page:\\d+}")
//     public ModelAndView showChefs(
//             @PathVariable(value = "page", required = false) Integer page,
//             @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
//             @RequestParam(value = "category", required = false) int[] category,
//             @RequestParam(value = "orderBy", required = false, defaultValue = "0") int orderBy,
//             @RequestParam(value="rating", required=false, defaultValue="0") int rating) {
//         User current = getCurrentUser();
//         currentPage = page;
//         if(currentPage < 1){
//             currentPage = 1;
//         }
//         final ModelAndView mav = new ModelAndView("main/landingChef");


//         List<Chef> chefs=chefService.getChefs(category, neighborhood, current, currentPage, orderBy, rating);
//         if((chefs == null || chefs.isEmpty()) && currentPage > 1){
//             return showChefs(1,neighborhood,category,orderBy,rating);
//         }
//         for(Chef c : chefs){
//             c.setCategoryList(categoryService.getCategoriesFromChef(c));
//         }
//         mav.addObject("chefs", chefs);
//         mav.addObject("categories", categoryService.getCategoriesAndCantChef(current));
//         mav.addObject("neighborhoods", neighborhoodService.getNeighborhoodsAndCantChef(current));
//         mav.addObject("selectedCats", category);
//         mav.addObject("selectedNeighbs", neighborhood);
//         mav.addObject("page", currentPage);
//         mav.addObject("isSearch",false);
//         mav.addObject("orderBy", orderBy);
//         mav.addObject("rating", rating);
//         mav.addObject("nextPage",chefService.nextPage(category,neighborhood,currentPage,current, orderBy, rating));
//         return mav;
//     }

//     @RequestMapping(method = RequestMethod.GET, path = "/searchChef")
//     public ModelAndView searchChef(@ModelAttribute("search") SearchForm form)  {
//         User current = getCurrentUser();

//         final ModelAndView mav = new ModelAndView("main/landingChef");
//         mav.addObject("chefs", chefService.searchChefsByName(form.getText()));
//         mav.addObject("categories", categoryService.getCategoriesAndCantChef(current));
//         mav.addObject("neighborhoods", neighborhoodService.getNeighborhoodsAndCant(current));
//         mav.addObject("page", currentPage);
//         mav.addObject("isSearch",true);
//         mav.addObject("searchResult",form.getText());
//         return mav;
//     }
//     @RequestMapping(method = RequestMethod.GET, path = "/landingChef/")
//     public ModelAndView showChefs(
//             @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
//             @RequestParam(value = "category", required = false) int[] category,
//             @RequestParam(value = "orderBy", required = false, defaultValue = "0") int orderBy,
//             @RequestParam(value="rating", required=false, defaultValue="0") int rating) {

//         return showChefs(1, neighborhood, category, orderBy, rating);
//     }


// }
