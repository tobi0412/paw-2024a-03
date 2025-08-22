package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.OrderDetails;

public class OrderDetailsDto {
    private int dishId;
    private String dishName;
    private int quantity;

    public static OrderDetailsDto fromOrderDetails(OrderDetails od) {
        OrderDetailsDto dto = new OrderDetailsDto();
        dto.dishId = od.getDish().getId();
        dto.dishName = od.getDishName();
        dto.quantity = od.getQuantity();
        return dto;
    }

    public int getDishId() { return dishId; }
    public String getDishName() { return dishName; }
    public int getQuantity() { return quantity; }
}


