package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.ChangePasswordForm;
import ar.edu.itba.paw.webapp.form.DishForm;
import ar.edu.itba.paw.webapp.form.LoginForm;
import ar.edu.itba.paw.webapp.form.UserForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.models.Dish;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Optional;


@Controller
public class HelloWorldController {


    private final DishService dish_service;
    private final CategoryService category_service;
    private final NeighborhoodService neighborhood_service;
    private final ImageService image_service;
    private final UserService user_service;

    private int current_page = 1;

    @Autowired
    public HelloWorldController(final UserService us, final DishService dish_service, final ImageService image_service,final CategoryService category_service, final NeighborhoodService neighborhood_service) {
        this.dish_service = dish_service;
        this.category_service = category_service;
        this.neighborhood_service = neighborhood_service;
        this.image_service = image_service;
        user_service = us;
    }

    @RequestMapping(method = RequestMethod.GET, path="/")
    public ModelAndView landing(){
        return showDishes(null,null);
    }

    @RequestMapping(method = RequestMethod.GET, path="/login")
    public ModelAndView login(){
        ModelAndView mav = new ModelAndView("helloworld/login");
        mav.addObject("loginForm", new LoginForm()); // Agregar el objeto loginForm a la solicitud
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path="/changePassword")
    public ModelAndView changePassword(){
        ModelAndView mav = new ModelAndView("helloworld/changePassword");
        mav.addObject("changePasswordForm", new ChangePasswordForm()); // Agregar el objeto loginForm a la solicitud
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path="/register")
    public ModelAndView register(){
        ModelAndView mav = new ModelAndView("helloworld/registerForm");
        mav.addObject("userForm", new UserForm());
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path ="/createDish")
    public ModelAndView createDish(@Valid @ModelAttribute("dishform") DishForm form,
                                   final BindingResult errors) throws IOException {
        if(errors.hasErrors()) {
            return createDish(form);
        }
        MultipartFile image = form.getImage();
        if (!image.getContentType().equals("image/jpeg")) {
            // El archivo no es un JPEG
            errors.rejectValue("image", "file.type", "La imagen debe ser un archivo JPG");
            return createDish(form);
        }
        byte[] fileBytes = convertMultipartFileToByteArray(form.getImage());
        int fk_image = image_service.uploadImage(fileBytes);
        final Dish dish = dish_service.create(form.getName(), form.getCategory(), form.getDescription(), form.getStock(), true, form.getPrice(), form.getStep(), form.getMail(), form.getPhone(),form.getNeighborhood(),fk_image,12345678);
        return showSelectedDish(dish.getId());
    }

    @RequestMapping(method = RequestMethod.GET, path ="/createDish")
    public ModelAndView createDish(@ModelAttribute("dishform") DishForm form) {

        final ModelAndView mav = new ModelAndView("helloworld/createDish");
        List<Category> categories = category_service.getCategories();
        mav.addObject("categories", categories);

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        return mav;
    }
    @RequestMapping(method = RequestMethod.POST, path ="/createUser")
    public ModelAndView createUser(@Valid @ModelAttribute("userForm") UserForm form,
                                   final BindingResult errors)  {
        // TODO: corregir las validaciones y q muestre el texto de error
//        if(errors.hasErrors()) {
//            return createUser(form);
//        }

        if (!user_service.mailAvailable(form.getMail())) {
            System.out.println("Mail repetido");
            // La logica esta bien, el msj no se ve
            errors.rejectValue("mail", "mail", "El mail "+form.getMail()+" no esta disponible");
            return createUser(form);
        }

        User u = user_service.register(form.getFirst_name(), form.getLast_name(), form.getMail(), form.getPassword(), form.getPhone());

        if(u == null){
            System.out.println("Ocurrio un error");
            errors.rejectValue("mail", "mail", "El mail "+form.getMail()+" no esta disponible");
            return createUser(form);
        }
        else {
            return showDishes(null, null);
        }
    }

    @RequestMapping(method = RequestMethod.GET, path ="/createUser")
    public ModelAndView createUser(@Valid @ModelAttribute("userForm") UserForm form)  {

        // TODO: CAMBIAR
        return register();
    }

    @RequestMapping(method = RequestMethod.POST, path ="/updatePassword")
    public ModelAndView updatePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
                                   final BindingResult errors)  {
        // TODO: corregir las validaciones y q muestre el texto de error
//        if(errors.hasErrors()) {
//            return createUser(form);
//        }

        System.out.println("Data que llego: oldPassword: "+ form.getOldPassword()+"  password "+form.getPassword()+" rep "+form.getRepeatPassword());

        return showDishes(null,null);
    }

    @RequestMapping(method = RequestMethod.GET, path ="/updatePassword")
    public ModelAndView updatePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form)  {

        // TODO: CAMBIAR
        return register();
    }

    @RequestMapping(method = RequestMethod.POST, path ="/loginUser")
    public ModelAndView loginUser(@Valid @ModelAttribute("loginForm") LoginForm form,
                                  final BindingResult errors) throws IOException {

        System.out.println("Mail: "+form.getMail()+" pass: "+form.getPassword());
        if(errors.hasErrors()) {
            return loginUser(form);
        }
        User u = user_service.login(form.getMail(), form.getPassword());
        if(u != null){
            // hay q crear una session?
            return showDishes(null,null);
        }
        // Hay q avisar q el login fue fallido
        return login();
        //return loginUser(form);

    }

    @RequestMapping(method = RequestMethod.GET, path ="/loginUser")
    public ModelAndView loginUser(@Valid @ModelAttribute("loginForm") LoginForm form)  {

        return login();
    }

    @RequestMapping(method = RequestMethod.POST, path ="/uploadUser/{dish:\\d+}")
    public ModelAndView uploadUser(
            @PathVariable(value = "dish", required = false) Integer dish,
            @RequestParam("dni") int dni,
            @RequestParam("mail") String mail,
            @RequestParam("phone") String phone,
            @RequestParam("neighborhood") int neighborhood
    ) {

        uploadInitialDataToDB(dni,mail, Integer.parseInt(phone),neighborhood);
        final ModelAndView mav = new ModelAndView("helloworld/postOrder");
        Optional<Dish> optionalDish = dish_service.getDishById(dish);
        if(optionalDish.isPresent()) {
            Dish selectedDish = optionalDish.get();
            mav.addObject("dish", selectedDish);
        }
        return mav;

    }

    private void uploadInitialDataToDB(int dni, String mail, int phone, int neighborhood){
        user_service.create(dni,mail,phone, neighborhood);
    }


    private byte[] convertMultipartFileToByteArray(MultipartFile file) throws IOException {
        return file.getBytes();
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

        if (neighborhood == null && category == null) {
            dishes = dish_service.getDishes(current_page);
        }
        else if(neighborhood == null) {
            dishes = dish_service.getDishByCategory(category, current_page);
        }
        else if(category == null) {
            dishes = dish_service.getDishByNeighbourhood(neighborhood,current_page);
        }
        else{
            dishes = dish_service.getDishByCategoryandNeighborhood(category, neighborhood, current_page);
        }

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

    @RequestMapping(method = RequestMethod.GET, path = "/showDish")
    public ModelAndView showDishes(
            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
            @RequestParam(value = "category", required = false) int[] category) {

      return showDishes(0, neighborhood, category);
    }

    @Async
    @GetMapping("/getImage/{imageId}")
    public ResponseEntity<Resource> getImage(@PathVariable("imageId") Long imageId) throws IOException {
        byte[] bytes = image_service.getImage(Math.toIntExact(imageId));
        // Si imageBytes es null, puedes devolver un 404 o manejarlo según tus necesidades

        ByteArrayResource resource = new ByteArrayResource(bytes);

        // Configura los encabezados de la respuesta
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG); // Establece el tipo de contenido de la respuesta como imagen JPEG

       return ResponseEntity.ok()
                .headers(headers)
                .contentLength(bytes.length)
                .body(resource);
    }


    @RequestMapping(method = RequestMethod.GET, path = "/showSelectedDish/{dishId:\\d+}")
    public ModelAndView showSelectedDish(@PathVariable("dishId") int dishId){

        final ModelAndView mav = new ModelAndView("helloworld/showSelectedDish");

        Optional<Dish> dishOptional = dish_service.getDishById(dishId);
        if(dishOptional.isPresent()) {
            Dish dish = dishOptional.get();
            mav.addObject("dish", dish);
            List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
            mav.addObject("neighborhoods", neighborhoods);
        }
        else{
            mav.addObject("errorMessage", "El plato seleccionado no existe.");
        }
        return mav;
    }
}
