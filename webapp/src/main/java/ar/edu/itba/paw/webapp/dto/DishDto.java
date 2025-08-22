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

    public static DishDto fromDish(UriInfo uriInfo, Dish dish) {
        DishDto dto = new DishDto();
        dto.id = dish.getId();
        dto.name = dish.getName();
        dto.description = dish.getDescription();
        dto.stock = dish.getStock();
        dto.price = dish.getPrice();
        dto.available = dish.isStatus();
        dto.self = uriInfo.getBaseUriBuilder()
                .path("dishes").path(String.valueOf(dto.id)).build();
        return dto;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getStock() { return stock; }
    public Double getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public URI getSelf() { return self; }
}


