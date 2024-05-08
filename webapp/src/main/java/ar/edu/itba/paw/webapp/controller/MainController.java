package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
//import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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

import javax.validation.Valid;
import java.io.IOException;
import java.util.*;


@Controller
public class MainController  {

    PawUserDetails user_details;

    private final DishService dish_service;
    private final CategoryService category_service;
    private final NeighborhoodService neighborhood_service;
    private final ImageService image_service;
    private final UserService user_service;
    private final ChefService chef_service;

    protected int current_page = 1;

    @Autowired
    public MainController(final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service,  final ChefService chef_service) {
        this.dish_service = dish_service;
        this.category_service = category_service;
        this.neighborhood_service = neighborhood_service;
        this.image_service = image_service;
        this.user_service = user_service;
        this.chef_service = chef_service;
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

        current_page = page;

        if(current_page < 1){
            current_page = 1;
        }

        final ModelAndView mav = new ModelAndView("main/landing");
        List<Dish> dishes;
        List<Chef> chefs;
        List<Category> categories;
        List<Neighborhood> neighborhoods;
        if(current == null) {
            if (neighborhood == null && category == null) {
                dishes = dish_service.getDishes(current_page);
                chefs = chef_service.getChefs();
            }
            else if(neighborhood == null) {
                dishes = dish_service.getDishByCategory(category, current_page);
                chefs = chef_service.getChefsByCategory(category);
            }
            else if(category == null) {
                dishes = dish_service.getDishByNeighbourhood(neighborhood,current_page);
                chefs = chef_service.getChefsByNeighborhood(neighborhood);
            }
            else{
                dishes = dish_service.getDishByCategoryandNeighborhood(category, neighborhood, current_page);
                chefs = chef_service.getChefsByCategoryAndNeighborhood(category,neighborhood);
            }
            categories = category_service.getCategoriesAndCant();
            neighborhoods = neighborhood_service.getNeighborhoodsAndCant();
        } else {
        if (neighborhood == null && category == null) {
            dishes = dish_service.getDishes(current_page, current.getId());
            chefs = chef_service.getChefs();
        }
        else if(neighborhood == null) {
            dishes = dish_service.getDishByCategory(category, current_page, current.getId());
            chefs = chef_service.getChefsByCategory(category);
        }
        else if(category == null) {
            dishes = dish_service.getDishByNeighbourhood(neighborhood,current_page, current.getId());
            chefs = chef_service.getChefsByNeighborhood(neighborhood);
        }
        else{
            dishes = dish_service.getDishByCategoryandNeighborhood(category, neighborhood, current_page,current.getId());
            chefs = chef_service.getChefsByCategoryAndNeighborhood(category,neighborhood);
        }
            categories = category_service.getCategoriesAndCant(current.getId());
            neighborhoods = neighborhood_service.getNeighborhoodsAndCant(current.getId());
        }

        for(Chef c : chefs){
            c.setCategory_list(category_service.getCategoriesFromChef(c.getId()));
        }

        mav.addObject("chefs", chefs);
        mav.addObject("categories", categories);
        mav.addObject("neighborhoods", neighborhoods);

        mav.addObject("selected_cats", category);
        mav.addObject("selected_neighbs", neighborhood);
        mav.addObject("page", current_page);

        mav.addObject("dishes", dishes);
        mav.addObject("isSearch",false);
        return mav;
    }
    @RequestMapping(method = RequestMethod.POST, path = "/searchDish")
    public ModelAndView searchDish(@Valid @ModelAttribute("search") SearchForm form,
                                   final BindingResult errors,
                                   @ModelAttribute("currentUser") User current)  {

        final ModelAndView mav = new ModelAndView("main/landing");
        List<Dish> dishes = dish_service.searchDishesByName(form.getText());
        List<Chef> chefs = new ArrayList<>();


        mav.addObject("chefs", chefs);

        List<Category> categories = category_service.getCategoriesAndCant(current.getId());
        mav.addObject("categories", categories);


        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoodsAndCant(current.getId());
        mav.addObject("neighborhoods", neighborhoods);

        mav.addObject("page", current_page);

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
        byte[] bytes = image_service.getImage(Math.toIntExact(imageId));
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

        user_service.register(form.getFirst_name(), form.getLast_name(), form.getMail(), form.getPassword(), form.getPhone());

        return login();

    }
    // Main
    @RequestMapping(method = RequestMethod.GET, path ="/register")
    public ModelAndView register(@ModelAttribute("userForm") UserForm form)  {
        return new ModelAndView("main/createUser");
    }




    //    public ModelAndView myProfile(){
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        String mail = auth.getName(); // Nombre de usuario, en este caso el email
//
//        Optional<User> u = user_service.findByMail(mail);
//        if(u.isPresent()) {
//            User user = u.get();
//            return myProfile(user.getId());
//        }else{
//            return login();
//        }
//    }


}
