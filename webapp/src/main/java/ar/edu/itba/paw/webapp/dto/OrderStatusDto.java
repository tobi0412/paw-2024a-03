package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.OrderStatus;

public class OrderStatusDto {
    private String status;
    private String key;

    public static OrderStatusDto from(OrderStatus s) {
        OrderStatusDto d = new OrderStatusDto();
        d.status = s.getStatus();
        d.key = s.name(); // devuelve el key del enum
        return d;
    }

    public String getName() {
        return key;
    }

    public String getStatus() {
        return status;
    }
}
