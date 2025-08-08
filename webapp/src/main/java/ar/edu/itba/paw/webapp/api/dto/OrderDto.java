package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.PaymentMethod;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class OrderDto {
    private int id;
    private int userId;
    private int chefId;
    private LocalDateTime date;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private boolean paid;
    private boolean confirmed;
    private Integer paymentImageId;
    private boolean rated;
    private List<OrderDetailsDto> items;
    private String self;

    public static OrderDto fromModel(Order o) {
        OrderDto dto = new OrderDto();
        dto.id = o.getIdOrder();
        dto.userId = o.getUser() != null ? o.getUser().getId() : 0;
        dto.chefId = o.getChef() != null ? o.getChef().getId() : 0;
        dto.date = o.getDate();
        dto.status = o.getStatus();
        dto.paymentMethod = o.getPaymentMethod();
        dto.paid = o.isPaid();
        dto.confirmed = o.isConfirmed();
        dto.paymentImageId = o.getFkImagePayment();
        dto.rated = o.isRated();
        if (o.getDetails() != null) {
            dto.items = o.getDetails().stream().map(OrderDetailsDto::fromModel).collect(Collectors.toList());
        }
        dto.self = "/api/orders/" + dto.id;
        return dto;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getChefId() { return chefId; }
    public LocalDateTime getDate() { return date; }
    public OrderStatus getStatus() { return status; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public boolean isPaid() { return paid; }
    public boolean isConfirmed() { return confirmed; }
    public Integer getPaymentImageId() { return paymentImageId; }
    public boolean isRated() { return rated; }
    public List<OrderDetailsDto> getItems() { return items; }
    public String getSelf() { return self; }
}


