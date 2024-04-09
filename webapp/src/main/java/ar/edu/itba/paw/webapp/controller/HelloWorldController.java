package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Neighborhood;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.models.Dish;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
        return new ModelAndView("helloworld/landing");
    }

    @RequestMapping(method = RequestMethod.GET, path ="/createDish")
    public ModelAndView createDish() {

        final ModelAndView mav = new ModelAndView("helloworld/createDish");
        List<Category> categories = category_service.getCategories();
        mav.addObject("categories", categories);

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        return mav;
    }
    @RequestMapping(method = RequestMethod.POST, path ="/createDish")
    public ModelAndView createDish(
            @RequestParam("name") String name,
            @RequestParam("category") long category,
            @RequestParam("description") String description,
            @RequestParam("stock") int stock,
            @RequestParam("status") boolean status,
            @RequestParam("price") Double price,
            @RequestParam("step") int step,
            @RequestParam("mail") String mail,
            @RequestParam("phone") String phone,
            @RequestParam("dni") int dni,
            @RequestParam("neighborhood") long neighborhood,
            @RequestParam("image") MultipartFile image
    ) throws IOException {

        if(!isValid(name,mail,phone,image)){
            return createDish();
        }

        uploadInitialDataToDB(dni,mail, Integer.parseInt(phone),neighborhood);

        byte[] fileBytes = convertMultipartFileToByteArray(image);


        int fk_image = image_service.uploadImage(fileBytes);

        final Dish dish = dish_service.create(name, category, description, stock, status, price, step, mail, phone,neighborhood,fk_image,dni);
        return new ModelAndView("helloworld/dishUploaded");
    }

    @RequestMapping(method = RequestMethod.POST, path ="/uploadUser/{dish:\\d+}")
    public ModelAndView uploadUser(
            @PathVariable(value = "dish", required = false) Integer dish,
            @RequestParam("dni") int dni,
            @RequestParam("mail") String mail,
            @RequestParam("phone") String phone,
            @RequestParam("neighborhood") long neighborhood
    ) {

        uploadInitialDataToDB(dni,mail, Integer.parseInt(phone),neighborhood);
        final ModelAndView mav = new ModelAndView("helloworld/postOrder");
        Optional<Dish> d = dish_service.getDishById(dish);
        if(d.isPresent()) {
            Dish di=d.get();
            mav.addObject("mail", di.getMail());
            mav.addObject("name", di.getName());
            mav.addObject("phone", di.getPhone());
        }
        return mav;

    }

    private void uploadInitialDataToDB(int dni, String mail, int phone, long neighborhood){
        user_service.create(dni,mail,phone, (int) neighborhood);
    }

    private boolean isValid(String name, String mail, String phone, MultipartFile img){
        final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        Pattern pattern = Pattern.compile(EMAIL_REGEX);
        Matcher matcher = pattern.matcher(mail);

        if(name.isEmpty() || name.length()>255){
            return false;
        }
        if(mail.isEmpty() || mail.length()>128 || !matcher.matches()){
            return false;
        }
        if(phone.isEmpty() || phone.length()>16 || !phone.matches("\\d{7,16}")){
            return false;
        }
        String fileName = img.getOriginalFilename();
        if (fileName != null && !fileName.isEmpty()) {
            if(!fileName.toLowerCase().endsWith(".jpg")){
               return false;
            }
        }else{
            return false;
        }
        return true;
    }
    private byte[] convertMultipartFileToByteArray(MultipartFile file) throws IOException {
        return file.getBytes();
    }
/*
    @RequestMapping(method = RequestMethod.GET, path = "/showDish")
    public ModelAndView showDishes() {
        final ModelAndView mav = new ModelAndView("helloworld/showDish");

        List<Dish> dishes = dish_service.getDishes();
        mav.addObject("dishes", dishes);

        List<Category> categories = category_service.getCategories();
        mav.addObject("categories", categories);

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        return mav;
    }
*/
    @RequestMapping(method = RequestMethod.GET, path = "/showDish/{page:\\d+}")
    public ModelAndView showDishes(
            @PathVariable(value = "page", required = false) Integer page,
            @RequestParam(value = "neighborhood", required = false) long[] neighborhood,
            @RequestParam(value = "category", required = false, defaultValue = "-1") long category) {

        current_page = page;

        if(current_page < 1){
            current_page = 1;
        }

        final ModelAndView mav = new ModelAndView("helloworld/showDish");
        List<Dish> dishes;

        if (neighborhood == null && category == -1) {
            dishes = dish_service.getDishes(current_page);
        }
        else if(neighborhood == null && category != -1) {
            dishes = dish_service.getDishByCategory(category, current_page);
        }
        else if(neighborhood != null && category == -1) {
            dishes = dish_service.getDishByNeighbourhood(neighborhood,current_page);
        }
        else{
            dishes = dish_service.getDishByCategoryandNeighborhood(category, neighborhood, current_page);
        }


        List<Category> categories = category_service.getCategories();
        mav.addObject("categories", categories);

        List<Neighborhood> neighborhoods = neighborhood_service.getNeighborhoods();
        mav.addObject("neighborhoods", neighborhoods);

        mav.addObject("selected_cat", category);
        mav.addObject("selected_neighbs", neighborhood);
        mav.addObject("page", current_page);

        mav.addObject("dishes", dishes);
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/showDish")
    public ModelAndView showDishes(
            @RequestParam(value = "neighborhood", required = false) long[] neighborhood,
            @RequestParam(value = "category", required = false, defaultValue = "-1") long category) {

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



/*
    @RequestMapping(method = RequestMethod.GET, path = "/{userId:\\d+}")
    public ModelAndView userProfile(@PathVariable("userId") final long userId) {
        final ModelAndView mav = new ModelAndView("helloworld/hello");
        mav.addObject("user", us.findById(userId).orElseThrow(UserNotFoundException::new));

        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/{nonnumeric: [a-z]+}")
    public ModelAndView userProfile() {
        final ModelAndView mav = new ModelAndView("helloworld/hello");
        mav.addObject("user", us.findById(-1).orElseThrow(UserNotFoundException::new));

        return mav;
    }
*/
}
