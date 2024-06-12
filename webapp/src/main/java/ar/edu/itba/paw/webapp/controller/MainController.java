package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
//import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
public class MainController extends AbstractController {

    private final AuthenticationManager authenticationManager;
    private final DishService dishService;
    private final CategoryService categoryService;
    private final ImageService imageService;


    private static final int TOP_DISHES_QTY = 8;
    private static final int TOP_CHEFS_QTY = 4;


    @Autowired
    public MainController(
            final UserService userService,
            final DishService dishService,
            final ImageService imageService,
            final CategoryService categoryService,
            final ChefService chefService,
            final AuthenticationManager authenticationManager
    ) {
        super(userService,chefService);
        this.dishService = dishService;
        this.categoryService = categoryService;
        this.imageService = imageService;
        this.authenticationManager = authenticationManager;
    }


    @RequestMapping(method = RequestMethod.GET, path = "/")
    public ModelAndView showDishes() {
        final ModelAndView mav = new ModelAndView("main/landing");
        List<Chef> chefs=chefService.getTopChefs(TOP_CHEFS_QTY);
        for(Chef c : chefs){
            c.setCategoryList(categoryService.getCategoriesFromChef(c));
        }
        mav.addObject("chefs", chefs);
        mav.addObject("dishes", dishService.getTopDishes(TOP_DISHES_QTY));
        return mav;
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
//        if(!form.getPassword().equals(form.getRepeatPassword())){
//            errors.rejectValue("repeatPassword", "password.mismatch", "Las contraseñas no coinciden");
//        }
        if(errors.hasErrors()) {
            return register(form);
        }
        userService.register(form.getFirstName(), form.getLastName(), form.getMail(), form.getPassword(), form.getPhone());

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(form.getMail(), form.getPassword());
        Authentication authentication = authenticationManager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return new ModelAndView("redirect:/");

    }

    @RequestMapping(method = RequestMethod.GET, path ="/register")
    public ModelAndView register(@ModelAttribute("userForm") UserForm form)  {
        return new ModelAndView("main/createUser");
    }


}
