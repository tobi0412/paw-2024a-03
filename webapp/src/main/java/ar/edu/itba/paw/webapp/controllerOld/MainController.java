// package ar.edu.itba.paw.webapp.controller;

// import ar.edu.itba.paw.interfaces.*;
// import ar.edu.itba.paw.models.*;
// import ar.edu.itba.paw.webapp.auth.PawUserDetails;
// //import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
// import ar.edu.itba.paw.webapp.form.*;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.MessageSource;
// import org.springframework.core.io.ByteArrayResource;
// import org.springframework.core.io.Resource;
// import org.springframework.http.HttpHeaders;
// import org.springframework.http.MediaType;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.authentication.AuthenticationManager;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.Authentication;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.stereotype.Controller;
// import org.springframework.validation.BindingResult;
// import org.springframework.web.bind.annotation.*;
// import org.springframework.web.servlet.ModelAndView;
// import ar.edu.itba.paw.models.Dish;

// import javax.servlet.http.HttpServletRequest;
// import javax.validation.Valid;
// import java.io.IOException;
// import java.util.*;


// @Controller
// public class MainController extends AbstractController {

//     private final AuthenticationManager authenticationManager;
//     private final DishService dishService;
//     private final CategoryService categoryService;
//     private final ImageService imageService;
//     private final OrderService orderService;
//     private final OrderDetailsService orderDetailsService;


//     private static final int TOP_DISHES_QTY = 8;
//     private static final int TOP_CHEFS_QTY = 4;

//     private int currentPage=1;


//     @Autowired
//     public MainController(
//             final UserService userService,
//             final DishService dishService,
//             final ImageService imageService,
//             final CategoryService categoryService,
//             final ChefService chefService,
//             final AuthenticationManager authenticationManager,
//             final OrderDetailsService orderDetailsService,
//             final OrderService orderService

//     ) {
//         super(userService,chefService);
//         this.dishService = dishService;
//         this.categoryService = categoryService;
//         this.imageService = imageService;
//         this.authenticationManager = authenticationManager;
//         this.orderService=orderService;
//         this.orderDetailsService=orderDetailsService;
//     }


//     @RequestMapping(method = RequestMethod.GET, path = "/")
//     public ModelAndView showDishes() {
//         // Servir SPA como landing
//         return new ModelAndView("redirect:/app/index.html");
// //        final ModelAndView mav = new ModelAndView("main/landing");
// //        List<Chef> chefs=chefService.getTopChefs(TOP_CHEFS_QTY);
// //        for(Chef c : chefs){
// //            c.setCategoryList(categoryService.getCategoriesFromChef(c));
// //        }
// //        mav.addObject("chefs", chefs);
// //        mav.addObject("dishes", dishService.getTopDishes(TOP_DISHES_QTY));
// //        return mav;
//     }

//     @RequestMapping(method = RequestMethod.GET, path = "/{page:\\d+}")
//     public ModelAndView showDishes(@PathVariable(value = "page", required = false) Integer page) {

//         currentPage = page;
//         if(currentPage < 1){
//             currentPage = 1;
//         }
//         final ModelAndView mav = new ModelAndView("main/landing");
//         mav.addObject("page", currentPage);
//         User current = getCurrentUser();
//         List<Order> currentOrders = null;
//         if(current != null) {
//             currentOrders = orderService.getCurrentOrders(current, currentPage);
//             if ((currentOrders == null || currentOrders.isEmpty()) && currentPage > 1) {
//                 return new ModelAndView("redirect:/1");
//             }
//             if (currentOrders != null) {
//                 for (Order order : currentOrders) {
//                     order.setDetails(orderDetailsService.getOrderDetails(order.getIdOrder()));
//                 }
//             }
//             mav.addObject("nextPage", !orderService.getCurrentOrders(current, currentPage+1).isEmpty());
//         }
//         mav.addObject("page", currentPage);
//         mav.addObject("orders", currentOrders);
//         List<Chef> chefs=chefService.getTopChefs(TOP_CHEFS_QTY);
//         for(Chef c : chefs){
//             c.setCategoryList(categoryService.getCategoriesFromChef(c));
//         }
//         mav.addObject("chefs", chefs);
//         mav.addObject("dishes", dishService.getTopDishes(TOP_DISHES_QTY));
//         return mav;
//     }
//     @GetMapping("/getImage/{imageId}")
//     public ResponseEntity<Resource> getImage(@PathVariable("imageId") int imageId) throws IOException {
//         byte[] bytes = imageService.getImage(Math.toIntExact(imageId));
//         ByteArrayResource resource = new ByteArrayResource(bytes);
//         HttpHeaders headers = new HttpHeaders();
//         headers.setContentType(MediaType.IMAGE_JPEG);
//         return ResponseEntity.ok()
//                 .headers(headers)
//                 .contentLength(bytes.length)
//                 .body(resource);
//     }

//     @RequestMapping(method = RequestMethod.GET, path="/login")
//     public ModelAndView login(){
//         ModelAndView mav = new ModelAndView("main/login");
//         mav.addObject("loginForm", new LoginForm()); // Agregar el objeto loginForm a la solicitud
//         return mav;
//     }
//     @RequestMapping(method = RequestMethod.POST, path ="/register")
//     public ModelAndView register(@Valid @ModelAttribute("userForm") UserForm form,
//                                  final BindingResult errors)  {

//         if(errors.hasErrors()) {
//             return register(form);
//         }
//         userService.register(form.getFirstName(), form.getLastName(), form.getMail(), form.getPassword(), form.getPhone());

//         UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(form.getMail(), form.getPassword());
//         Authentication authentication = authenticationManager.authenticate(token);
//         SecurityContextHolder.getContext().setAuthentication(authentication);

//         return new ModelAndView("redirect:/");

//     }

//     @RequestMapping(method = RequestMethod.GET, path ="/register")
//     public ModelAndView register(@ModelAttribute("userForm") UserForm form)  {
//         return new ModelAndView("main/createUser");
//     }


// }
