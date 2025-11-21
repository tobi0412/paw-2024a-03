package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.OrderDetails;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class OrderDetailsDto {
    private URI dish;
    private int quantity;
    private String dishName;
    private Double price;

    public static OrderDetailsDto fromOrderDetails(UriInfo uriInfo, OrderDetails od) {
        OrderDetailsDto dto = new OrderDetailsDto();
        dto.dish = uriInfo.getBaseUriBuilder()
                .path("api").path("dish").path(String.valueOf(od.getDish().getId()))
                .build();

        dto.quantity = od.getQuantity();
        dto.dishName = od.getDishName();
        dto.price = od.getDish().getPrice();
        return dto;
    }

    public URI getDish() { return dish; }
    public int getQuantity() { return quantity; }
    public String getDishName() { return dishName; }
    public void setDishName(String dishName) { this.dishName = dishName; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}


