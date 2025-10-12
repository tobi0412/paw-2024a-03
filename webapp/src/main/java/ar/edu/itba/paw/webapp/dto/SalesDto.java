package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.PaymentMethod;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class SalesDto {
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

//todo hice salesDTO solo porque el URI es distinto que en OrderDTO, capaz se puede mejorar con herencia o algo asi

    public static SalesDto fromSale(UriInfo uriInfo, Order s) {
        SalesDto dto = new SalesDto();
        dto.id = s.getIdOrder();
        dto.userId = s.getUser() != null ? s.getUser().getId() : 0;
        dto.chefId = s.getChef() != null ? s.getChef().getId() : 0;
        dto.date = s.getDate();
        dto.status = s.getStatus();
        dto.paymentMethod = s.getPaymentMethod();
        dto.paid = s.isPaid();
        dto.confirmed = s.isConfirmed();
        dto.paymentImage = uriInfo.getBaseUriBuilder()
                .path("api/images").path(String.valueOf(s.getFkImagePayment())).build();
        dto.rated = s.isRated();
        if (s.getDetails() != null) {
            dto.items = s.getDetails().stream().map(od -> OrderDetailsDto.fromOrderDetails(uriInfo, od)).collect(Collectors.toList());
        }
        dto.self = uriInfo.getBaseUriBuilder()
                .path("sales").path(String.valueOf(dto.id)).build();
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


