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
    private LocalDateTime date;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private boolean paid;
    private boolean confirmed;
    private boolean rated;
    private List<OrderDetailsDto> items;
    private URI self;
    private URI paymentImage;
    private URI chef;
    private URI user;


//todo hice salesDTO solo porque el URI es distinto que en OrderDTO, capaz se puede mejorar con herencia o algo asi

    public static SalesDto fromSale(UriInfo uriInfo, Order s) {
        SalesDto dto = new SalesDto();
        dto.id = s.getIdOrder();
        dto.date = s.getDate();
        dto.status = s.getStatus();
        dto.paymentMethod = s.getPaymentMethod();
        dto.paid = s.isPaid();
        dto.confirmed = s.isConfirmed();
        if (s.getFkImagePayment() != null && s.getFkImagePayment() > 0) {
            dto.paymentImage = uriInfo.getBaseUriBuilder()
                    .path("api/images").path(String.valueOf(s.getFkImagePayment())).build();
        } else {
            dto.paymentImage = null;
        }
        dto.rated = s.isRated();
        if (s.getDetails() != null) {
            dto.items = s.getDetails().stream().map(od -> OrderDetailsDto.fromOrderDetails(uriInfo, od)).collect(Collectors.toList());
        }
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/sales").path(String.valueOf(dto.id)).build();
        if (s.getChef() != null) {
            dto.chef = uriInfo.getBaseUriBuilder()
                    .path("api/chef").path(String.valueOf(s.getChef().getId())).build();
        }
        if (s.getUser() != null) {
            dto.user = uriInfo.getBaseUriBuilder()
                    .path("api/user").path(String.valueOf(s.getUser().getId())).build();
        }
        return dto;
    }

    public int getId() { return id; }
    public LocalDateTime getDate() { return date; }
    public OrderStatus getStatus() { return status; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public boolean isPaid() { return paid; }
    public boolean isConfirmed() { return confirmed; }
    public boolean isRated() { return rated; }
    public List<OrderDetailsDto> getItems() { return items; }
    public URI getSelf() { return self; }
    public URI getPaymentImage() { return paymentImage; }
    public URI getChef() { return chef; }
    public URI getUser() { return user; }
}


