package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
//import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.models.Dish;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.util.*;


@Controller
public class MainController  {

    private final DishService dishService;
    private final CategoryService categoryService;
    private final NeighborhoodService neighborhoodService;
    private final ImageService imageService;
    private final UserService userService;
    private final ChefService chefService;

    protected int currentPage = 1;

    @Autowired
    public MainController(final UserService userService, final DishService dishService, final ImageService imageService, final CategoryService categoryService, final NeighborhoodService neighborhoodService, final ChefService chefService) {
        this.dishService = dishService;
        this.categoryService = categoryService;
        this.neighborhoodService = neighborhoodService;
        this.imageService = imageService;
        this.userService = userService;
        this.chefService = chefService;
    }



    @RequestMapping(method = RequestMethod.GET, path="/")
    public ModelAndView landing(){
        return new ModelAndView("redirect:/landing/");
    }

    @RequestMapping(method = RequestMethod.GET, path = "/landing/{page:\\d+}")
    public ModelAndView showDishes(
            @PathVariable(value = "page", required = false) Integer page,
            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
            @RequestParam(value = "category", required = false) int[] category,
            @ModelAttribute("currentUser") User current) {

        currentPage = page;
        if(currentPage < 1){
            currentPage = 1;
        }
        final ModelAndView mav = new ModelAndView("main/landing");
        Category[] categories = null;
        if(category != null) {
             categories= new Category[category.length];
            for (int i = 0; i < category.length; i++) {
                categories[i] = categoryService.getCategory(category[i]).orElse(null);
            }
        }
        Neighborhood [] neighborhoods = null;
        if(neighborhood != null) {
            neighborhoods = new Neighborhood[neighborhood.length];
            for (int i = 0; i < neighborhood.length; i++) {
                neighborhoods[i] = neighborhoodService.getNeighborhood(neighborhood[i]).orElse(null);
            }
        }




        List<Chef> chefs=chefService.getChefs(categories, neighborhoods);
//        for(Chef c : chefs){
//            c.setCategoryList(categoryService.getCategoriesFromChef(c));
//        }
        mav.addObject("chefs", chefs);
        mav.addObject("categories", categoryService.getCategoriesAndCant(current));
        mav.addObject("neighborhoods", neighborhoodService.getNeighborhoodsAndCant(current));
        mav.addObject("selectedCats", category);
        mav.addObject("selectedNeighbs", neighborhood);
        mav.addObject("page", currentPage);
        mav.addObject("dishes", dishService.getDishes(categories, neighborhoods,currentPage,current));
        mav.addObject("isSearch",false);
        mav.addObject("nextPage",dishService.nextPage(categories,neighborhoods,currentPage,current));
        return mav;
    }
    @RequestMapping(method = RequestMethod.GET, path = "/searchDish")
    public ModelAndView searchDish(@Valid @ModelAttribute("search") SearchForm form,
                                   final BindingResult errors,
                                   @ModelAttribute("currentUser") User current)  {

        final ModelAndView mav = new ModelAndView("main/landing");
        List<Dish> dishes = dishService.searchDishesByName(form.getText());
        List<Chef> chefs = new ArrayList<>();
        mav.addObject("chefs", chefs);
        mav.addObject("categories", categoryService.getCategoriesAndCant(current));
        mav.addObject("neighborhoods", neighborhoodService.getNeighborhoodsAndCant(current));
        mav.addObject("page", currentPage);
        mav.addObject("dishes", dishes);
        mav.addObject("isSearch",true);
        mav.addObject("searchResult",form.getText());
        return mav;
    }
    @RequestMapping(method = RequestMethod.GET, path = "/landing")
    public ModelAndView showDishes(
            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
            @RequestParam(value = "category", required = false) int[] category,
            @ModelAttribute("currentUser") User current) {



        return showDishes(0, neighborhood, category,current);
    }
    @GetMapping("/getImage/{imageId}")
    public ResponseEntity<Resource> getImage(@PathVariable("imageId") int imageId) throws IOException {
        byte[] bytes = imageService.getImage(Math.toIntExact(imageId));
        ByteArrayResource resource = new ByteArrayResource(bytes);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(bytes.length)
                .body(resource);
    }

    @RequestMapping(method = RequestMethod.GET, path="/login")
    public ModelAndView login(){
        ModelAndView mav = new ModelAndView("main/login");
        mav.addObject("loginForm", new LoginForm()); // Agregar el objeto loginForm a la solicitud
        return mav;
    }
    @RequestMapping(method = RequestMethod.POST, path ="/register")
    public ModelAndView register(@Valid @ModelAttribute("userForm") UserForm form,
                                 final BindingResult errors)  {
        if(!form.getPassword().equals(form.getRepeatPassword())){
            errors.rejectValue("repeatPassword", "password.mismatch", "Las contraseñas no coinciden");
        }
        if(errors.hasErrors()) {
            return register(form);
        }
        userService.register(form.getFirstName(), form.getLastName(), form.getMail(), form.getPassword(), form.getPhone());
        return new ModelAndView("/main/welcome");

    }

    @RequestMapping(method = RequestMethod.GET, path ="/register")
    public ModelAndView register(@ModelAttribute("userForm") UserForm form)  {
        return new ModelAndView("main/createUser");
    }


}
