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
    private URI user; 
    private URI chef; 
    private URI paymentImage;
    private ChefInfo chefInfo; 
    private String chefName; 

    public static class ChefInfo {
        private String cbu;
        private String address;
        private String phone;

        public ChefInfo() {
        }

        public ChefInfo(String cbu, String address, String phone) {
            this.cbu = cbu;
            this.address = address;
            this.phone = phone;
        }

        public String getCbu() {
            return cbu;
        }

        public void setCbu(String cbu) {
            this.cbu = cbu;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
    }

    public static OrderDto fromOrder(UriInfo uriInfo, Order o) {
        OrderDto dto = new OrderDto();
        dto.id = o.getIdOrder();
        dto.userId = o.getUser() != null ? o.getUser().getId() : 0;
        dto.chefId = o.getChef() != null ? o.getChef().getId() : 0;
        dto.date = o.getDate();
        dto.status = o.getStatus();
        dto.paymentMethod = o.getPaymentMethod();
        dto.paid = o.isPaid();
        // Considerar confirmado si tiene el flag o si el estado implica confirmación
        // (cualquier estado posterior a REJECTED/PENDING_CONFIRMATION)
        boolean isEffectivelyConfirmed = o.isConfirmed() ||
                o.getStatus() == OrderStatus.PENDING_PAYMENT ||
                o.getStatus() == OrderStatus.PAYMENT_MADE ||
                o.getStatus() == OrderStatus.READY_FOR_PICKUP ||
                o.getStatus() == OrderStatus.DELIVERED;

        dto.confirmed = isEffectivelyConfirmed;
        // Solo crear URI de imagen de pago si existe
        if (o.getFkImagePayment() != null && o.getFkImagePayment() > 0) {
            dto.paymentImage = uriInfo.getBaseUriBuilder()
                    .path("api/images").path(String.valueOf(o.getFkImagePayment())).build();
        } else {
            dto.paymentImage = null;
        }
        dto.rated = o.isRated();
        if (o.getDetails() != null) {
            dto.items = o.getDetails().stream().map(od -> OrderDetailsDto.fromOrderDetails(uriInfo, od))
                    .collect(Collectors.toList());
        }
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/orders").path(String.valueOf(dto.id)).build();

        
        if (o.getUser() != null) {
            dto.user = uriInfo.getBaseUriBuilder()
                    .path("api/users").path(String.valueOf(o.getUser().getId())).build();
        }
        
        if (o.getChef() != null) {
            dto.chef = uriInfo.getBaseUriBuilder()
                    .path("api/chefs").path(String.valueOf(o.getChef().getId())).build();
        }
        
        // Incluir nombre del chef siempre
        if (o.getChef() != null) {
            dto.chefName = o.getChef().getFirstName() + " " + o.getChef().getLastName();
            
            // Incluir información completa del chef (incluyendo CBU) si el pedido está confirmado
            // o en estados que requieren información de pago (PENDING_PAYMENT, PAYMENT_MADE, etc.)
            if (isEffectivelyConfirmed) {
                dto.chefInfo = new ChefInfo(
                    o.getChef().getCbu(),
                    o.getChef().getAddress(),
                    o.getChef().getPhoneNumber()
                );
            }
        }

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
    public URI getUser() { return user; }
    public URI getChef() { return chef; }
    public URI getPaymentImage() { return paymentImage; }
    public ChefInfo getChefInfo() { return chefInfo; }
    public void setChefInfo(ChefInfo chefInfo) { this.chefInfo = chefInfo; }
    public String getChefName() { return chefName; }
    public void setChefName(String chefName) { this.chefName = chefName; }
}
