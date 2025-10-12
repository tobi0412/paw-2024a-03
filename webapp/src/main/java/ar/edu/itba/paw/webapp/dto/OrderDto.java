package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.PaymentMethod;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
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
    private boolean rated;
    private List<OrderDetailsDto> items;
    private URI self;
    private URI paymentImage;

    public static OrderDto fromOrder(UriInfo uriInfo, Order o) {
        OrderDto dto = new OrderDto();
        dto.id = o.getIdOrder();
        dto.userId = o.getUser() != null ? o.getUser().getId() : 0;
        dto.chefId = o.getChef() != null ? o.getChef().getId() : 0;
        dto.date = o.getDate();
        dto.status = o.getStatus();
        dto.paymentMethod = o.getPaymentMethod();
        dto.paid = o.isPaid();
        dto.confirmed = o.isConfirmed();
        dto.paymentImage = uriInfo.getBaseUriBuilder()
                .path("api/images").path(String.valueOf(o.getFkImagePayment())).build();
        dto.rated = o.isRated();
        if (o.getDetails() != null) {
            dto.items = o.getDetails().stream().map(od -> OrderDetailsDto.fromOrderDetails(uriInfo, od)).collect(Collectors.toList());
        }
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/orders").path(String.valueOf(dto.id)).build();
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
    public boolean isRated() { return rated; }
    public List<OrderDetailsDto> getItems() { return items; }
    public URI getSelf() { return self; }
    public URI getPaymentImage() { return paymentImage; }
}


