package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Dish;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class DishDto {
    private int id;
    private String name;
    private String description;
    private int stock;
    private Double price;
    private boolean available;
    private URI self;
    private URI image;
    private URI chef;  
    private URI category; 
    private Integer categoryId;
    private String categoryName;
    private String step;
    private Integer chefId;
    private String chefName;

    public static DishDto fromDish(UriInfo uriInfo, Dish dish) {
        DishDto dto = new DishDto();
        dto.id = dish.getId();
        dto.name = dish.getName();
        dto.description = dish.getDescription();
        dto.stock = dish.getStock();
        dto.price = dish.getPrice();
        dto.available = dish.isStatus();
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/dishes").path(String.valueOf(dto.id)).build();
        
        // Add image URI if image exists
        if (dish.getFkImage() > 0) {
            dto.image = uriInfo.getBaseUriBuilder()
                    .path("api/images").path(String.valueOf(dish.getFkImage())).build();
        }
        
        // Add category information
        if (dish.getCategory() != null) {
            dto.categoryId = dish.getCategory().getId();
            dto.categoryName = dish.getCategory().getName();
            dto.category = uriInfo.getBaseUriBuilder()
                    .path("api/categories").path(String.valueOf(dish.getCategory().getId())).build();
        }
        
        // Add step information (usando getName() del enum Step para obtener nombre en español)
        if (dish.getStep() != null) {
            dto.step = dish.getStep().getName();
        }
        
        // Add chef information
        if (dish.getChef() != null) {
            dto.chefId = dish.getChef().getId();
            dto.chefName = dish.getChef().getFirstName() + " " + dish.getChef().getLastName();
            dto.chef = uriInfo.getBaseUriBuilder()
                    .path("api/chefs").path(String.valueOf(dish.getChef().getId())).build();
        }
        
        return dto;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getStock() { return stock; }
    public Double getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public URI getSelf() { return self; }
    public URI getImage() { return image; }
    public URI getChef() { return chef; }
    public URI getCategory() { return category; }
    public Integer getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getStep() { return step; }
    public Integer getChefId() { return chefId; }
    public String getChefName() { return chefName; }
}


