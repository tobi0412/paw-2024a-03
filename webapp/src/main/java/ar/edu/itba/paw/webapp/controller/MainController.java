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
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.models.Dish;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.validation.Valid;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

import org.springframework.security.core.context.SecurityContextHolder;


@Controller
public class MainController extends MainAbstractController {

    PawUserDetails user_details;


    @Autowired
    public MainController(@Qualifier("userServiceImpl") final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
        super(user_service,dish_service,image_service, category_service,neighborhood_service,order_service,order_details_service,email_service,chef_service);
    }


    @RequestMapping(method = RequestMethod.GET, path="/")
    public ModelAndView landing(){
        return showDishes(null,null);
    }



    @RequestMapping(method = RequestMethod.GET, path = "/showDish/{page:\\d+}")
    public ModelAndView showDishes(
            @PathVariable(value = "page", required = false) Integer page,
            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
            @RequestParam(value = "category", required = false) int[] category) {

        current_page = page;

        if(current_page < 1){
            current_page = 1;
        }

        final ModelAndView mav = new ModelAndView("helloworld/showDish");
        List<Dish> dishes;
        List<Chef> chefs;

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


        mav.addObject("chefs", chefs);

        List<Category> categories = category_service.getCategoriesAndCant();
        mav.addObject("categories", categories);


        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoodsAndCant();
        mav.addObject("neighborhoods", neighborhoods);

        mav.addObject("selected_cats", category);
        mav.addObject("selected_neighbs", neighborhood);
        mav.addObject("page", current_page);

        mav.addObject("dishes", dishes);
        return mav;
    }
    @RequestMapping(method = RequestMethod.POST, path = "/searchDish")
    public ModelAndView searchDish(@Valid @ModelAttribute("search") SearchForm form,
                                   final BindingResult errors)  {

        final ModelAndView mav = new ModelAndView("helloworld/showDish");
        List<Dish> dishes = dish_service.searchDishesByName(form.getText());
        List<Chef> chefs = new ArrayList<>();


        mav.addObject("chefs", chefs);

        List<Category> categories = category_service.getCategoriesAndCant();
        mav.addObject("categories", categories);


        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoodsAndCant();
        mav.addObject("neighborhoods", neighborhoods);

        mav.addObject("page", current_page);

        mav.addObject("dishes", dishes);
        return mav;
    }
    @RequestMapping(method = RequestMethod.GET, path = "/showDish")
    public ModelAndView showDishes(
            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
            @RequestParam(value = "category", required = false) int[] category) {

        return showDishes(0, neighborhood, category);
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
        ModelAndView mav = new ModelAndView("helloworld/login");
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
        return new ModelAndView("helloworld/createUser");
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
