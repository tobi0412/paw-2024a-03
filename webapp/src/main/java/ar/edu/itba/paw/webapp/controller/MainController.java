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

//    private final DishService dish_service;
//    private final CategoryService category_service;
//    private final NeighborhoodService neighborhood_service;
//    private final ImageService image_service;
//    @Autowired
//    @Qualifier("userServiceImpl")
//    private final UserService user_service;
//
//    private final OrderService order_service;
//    private final OrderDetailsService order_details_service;
//    private final EmailService email_service;
//    private final ChefService chef_service;

    private int current_page = 1;

    // En algún método de tu controlador
    PawUserDetails user_details;


    @Autowired
    public MainController(@Qualifier("userServiceImpl") final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
/*        this.dish_service = dish_service;
        this.category_service = category_service;
        this.neighborhood_service = neighborhood_service;
        this.image_service = image_service;
        this.order_service = order_service;
        this.order_details_service = order_details_service;
        this.user_service = user_service;
        this.email_service = email_service;
        this.chef_service = chef_service;*/
        super(user_service,dish_service,image_service, category_service,neighborhood_service,order_service,order_details_service,email_service,chef_service);
        //        user_details = (PawUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    //Main
    @ModelAttribute("currentUser")
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName();
        User user = user_service.findByMail(mail).orElseGet(()-> null );
        if(user != null && user.isIs_chef()){
            return chef_service.findChefById(user.getId()).orElseGet(()->null);
        }
        return user;
    }

    //Main
    @RequestMapping(method = RequestMethod.GET, path="/")
    public ModelAndView landing(){
        return showDishes(null,null);
    }

    private byte[] convertMultipartFileToByteArray(MultipartFile file) throws IOException {
        return file.getBytes();
    }
    //Main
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
    //Main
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
    //Main
    @RequestMapping(method = RequestMethod.GET, path = "/showDish")
    public ModelAndView showDishes(
            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
            @RequestParam(value = "category", required = false) int[] category) {

        return showDishes(0, neighborhood, category);
    }
    //Main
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

    //Main
    @RequestMapping(method = RequestMethod.GET, path="/login")
    public ModelAndView login(){
        ModelAndView mav = new ModelAndView("helloworld/login");
        mav.addObject("loginForm", new LoginForm()); // Agregar el objeto loginForm a la solicitud
        return mav;
    }
    //Main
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

    //------------------------------------------HASTA ACA EL MAIN----------------------------------------------------//
    //Dish
    @RequestMapping(method = RequestMethod.POST, path ="/createDish")
    public ModelAndView createDish(@Valid @ModelAttribute("dishform") DishForm form,
                                   final BindingResult errors) throws IOException {
        if(errors.hasErrors()) {
            return createDish(form);
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName(); // Nombre de usuario, en este caso el email

        Optional<User> u = user_service.findByMail(mail);
        User user = u.get();
        byte[] fileBytes = convertMultipartFileToByteArray(form.getImage());
        int fk_image = image_service.uploadImage(fileBytes);
        final Dish dish = dish_service.create(form.getName(), form.getCategory(), form.getDescription(), form.getStock(), true, form.getPrice(), form.getStep(), fk_image, user.getId());
        return showSelectedDish(dish.getId());
    }
    //Dish
    @RequestMapping(method = RequestMethod.GET, path ="/createDish")
    public ModelAndView createDish(@ModelAttribute("dishform") DishForm form) {

        final ModelAndView mav = new ModelAndView("helloworld/createDish");
        List<Category> categories = category_service.getCategories();
        mav.addObject("categories", categories);

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        return mav;
    }

    //Dish
    @RequestMapping(method = RequestMethod.GET, path = "/showSelectedDish/{dishId:\\d+}")
    public ModelAndView showSelectedDish(@PathVariable("dishId") int dishId){

        final ModelAndView mav = new ModelAndView("helloworld/showSelectedDish");

        Optional<Dish> dishOptional = dish_service.getDishById(dishId);
        if(dishOptional.isPresent()) {
            Dish dish = dishOptional.get();
            mav.addObject("dish", dish);
            List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
            mav.addObject("neighborhoods", neighborhoods);
            Optional<User> opt_chef = user_service.findById(dish.getFk_user());
            if(opt_chef.isPresent()) {
                User chef = opt_chef.get();
                mav.addObject("chef", chef);
            }
        }
        else{
            mav.addObject("errorMessage", "El plato seleccionado no esta disponible.");
        }
        return mav;
    }

    //------------------------------------------HASTA ACA DISH---------------------------------
    //Profile
    @RequestMapping(method = RequestMethod.GET, path ="/registerChef")
    public ModelAndView registerChef(@ModelAttribute("ChefForm") ChefForm form) {

        final ModelAndView mav = new ModelAndView("helloworld/registerChef");

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        return mav;
    }

    //Profile
    @RequestMapping(method = RequestMethod.POST, path ="/registerChef")
    public ModelAndView registerChef(@Valid @ModelAttribute("ChefForm") ChefForm form, final BindingResult errors) throws IOException {
        if(errors.hasErrors()) {
            return registerChef(form);
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName(); // Nombre de usuario, en este caso el email

        byte[] fileBytes = convertMultipartFileToByteArray(form.getImage());
        int fk_image = image_service.uploadImage(fileBytes);
        User user = getCurrentUser();
        user_service.setIsChef(user.getId());
        chef_service.registerChef(user.getId(), form.getFk_neighborhood(),form.getAddress(),fk_image,form.getDescription());
        // TODO: llevarlo al profile
        return showDishes(null,null);
    }

    //Profile
    @RequestMapping(method = RequestMethod.POST, path ="/myProfile/changePassword")
    public ModelAndView changePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
                                   final BindingResult errors)  {
        // TODO: corregir las validaciones y q muestre el texto de error
        if(!form.getPassword().equals(form.getRepeatPassword())){
            errors.rejectValue("repeatPassword", "password.mismatch", "Las contraseñas no coinciden");
        }
        if(errors.hasErrors()) {
            return changePassword(form);
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String mail = auth.getName(); // Nombre de usuario, en este caso el email
        Optional<User> u = user_service.findByMail(mail);
        if(u.isPresent()) {
            User user = u.get();
            user_service.changePassword(user.getEmail(), form.getPassword());

        }else{
            return login();
        }

        return myProfile();
    }
    //Profile
    @RequestMapping(method = RequestMethod.GET, path="/myProfile/changePassword")
    public ModelAndView changePassword(@ModelAttribute("changePasswordForm") ChangePasswordForm form){
        ModelAndView mav = new ModelAndView("helloworld/changePassword");
        //mav.addObject("changePasswordForm", new ChangePasswordForm()); // Agregar el objeto loginForm a la solicitud
        return mav;
    }

    // Profile
    @RequestMapping(method = RequestMethod.GET, path = "/myProfile")
    public ModelAndView myProfile(){

        final ModelAndView mav = new ModelAndView("helloworld/myProfile");
        return mav;
    }


    //Profile
    @RequestMapping(method = RequestMethod.GET, path = "/myOrders")
    public ModelAndView myOrders(){
        User current = getCurrentUser();
        final ModelAndView mav = new ModelAndView("helloworld/myOrders");
        List<Order> orders = order_service.getOrders(current.getId());
        List<User> chefs = new ArrayList<>();
        Optional<User> chef;
        for(Order order : orders) {
            order.setDetails(order_details_service.getOrderDetails(order.getId_order()));
            chef = user_service.findById(order.getChef());
            if(chef.isPresent()) {
                chefs.add(chef.get());
            }
            else{
                chefs.add(null);
            }
        }
        mav.addObject("chefs", chefs);
        mav.addObject("orders", orders);
        return mav;
    }

    //--------------------------------------------HASTA ACA PROFILE---------------------------------------------

    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/myDishes")
    public ModelAndView myDishes(){
        User current = getCurrentUser();
        final ModelAndView mav = new ModelAndView("helloworld/myDishes");
        List<Dish> dishes;
        dishes = dish_service.getDishByUserWithoutStatus(current.getId());

        mav.addObject("dishes", dishes);
        return mav;
    }

    // Chef
    @RequestMapping(method = RequestMethod.GET, path = "/mySales")
    public ModelAndView mySales(){
        User current = getCurrentUser();
        final ModelAndView mav = new ModelAndView("helloworld/mySales");
        List<Order> sales = order_service.getSales(current.getId());
        Optional<User> op;
        for (Order o : sales){
            o.setDetails(order_details_service.getOrderDetails(o.getId_order()));
            op = user_service.findById(o.getUser());
            if(op.isPresent()) {
                o.setClient(op.get());
            }
        }
        mav.addObject("user", current);
        mav.addObject("sales", sales);
        return mav;
    }

    //Chef
    @RequestMapping(method = RequestMethod.POST, path = "/updateStockDish")
    public ModelAndView updateStockDish(@Valid @ModelAttribute("updateStockForm") UpdateStockForm form/*, final BindingResult errors*/){
        User current = getCurrentUser();
//        if(errors.hasErrors()){
//            myDishes();
//        }
        dish_service.updateStock(current.getId(), form.getStock(), form.getIdDish());
        return myDishes();
    }
    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/deleteDish")
    public ModelAndView deleteDish(
            @RequestParam(value = "dishId", required = true) int dishId) {
        dish_service.deleteDish(getCurrentUser().getId(),dishId);
        return myDishes();

    }
    //Chef
    @RequestMapping(method = RequestMethod.GET, path = "/changeAvailability")
    public ModelAndView changeAvailability(
            @RequestParam(value = "dishId", required = true) int dishId,
            @RequestParam(value = "available", required = true) boolean available) {
        User current = getCurrentUser();
        dish_service.setAvailability(dishId,available);
        return myDishes();
    }

    //----------------------------------------------HASTA ACA CHEF-----------------------------------------------


    //Orders
    @RequestMapping(method = RequestMethod.GET, path = "/orderDetail/{orderId:\\d+}")
    public ModelAndView myOrder(@PathVariable("orderId") int orderId){

        final ModelAndView mav = new ModelAndView("helloworld/orderDetail");

        List<OrderDetails> orderDetails = order_details_service.getOrderDetails(orderId);
        mav.addObject("orderDetails", orderDetails);
        return mav;
    }

    // Orders
    @RequestMapping(method = RequestMethod.GET, path = "/saleDetail/{saleId:\\d+}")
    public ModelAndView mySale(@PathVariable("orderId") int orderId){

        final ModelAndView mav = new ModelAndView("helloworld/saleDetail");

        List<OrderDetails> orderDetails = order_details_service.getOrderDetails(orderId);
        mav.addObject("orderDetails", orderDetails);
        return mav;
    }
    //--------------------------------------------HASTA ACA ORDERS---------------------------------------------


    // ChefMenu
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
    @RequestMapping(method = RequestMethod.POST, path ="/makeOrder")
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


        return myOrders();
    }

    //--------------------------------------------HASTA ACA CHEFMENU--------------------------------------------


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
