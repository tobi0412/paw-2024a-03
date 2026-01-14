package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Chef;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class ChefDto {
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phone;
    protected boolean chef;
    protected URI self;
    private URI neighborhood;
    private URI orders;
    private URI reviews;
    private URI dishes;
    private URI sales;
    private URI ordersCount;
    private String address;
    private URI image;
    private String description;
    private boolean cash;
    private boolean transfer;
    private String cbu;
    private Double rating;
    private int ratingQty;
    private int dishCount;

    public static ChefDto fromChef(Chef c) {
        ChefDto dto = new ChefDto();
        // User data
        dto.firstName = c.getFirstName();
        dto.lastName = c.getLastName();
        dto.email = c.getEmail();
        dto.phone = c.getPhoneNumber();
        dto.chef = true;
        dto.address = c.getAddress();
        dto.description = c.getDescription();
        dto.cash = c.isCash();
        dto.transfer = c.isTransfer();
        dto.cbu = c.getCbu();
        dto.rating = c.getRating();
        dto.ratingQty = c.getRatingQty();
        return dto;
    }

    public static ChefDto fromChef(UriInfo uriInfo, Chef c) {
        ChefDto dto = fromChef(c);
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/chefs").path(String.valueOf(c.getId())).build();

        dto.orders = uriInfo.getBaseUriBuilder()
                .path("api/users")
                .path(String.valueOf(c.getId()))
                .path("orders")
                .build();
        
        dto.sales = uriInfo.getBaseUriBuilder()
                .path("api/chefs")
                .path(String.valueOf(c.getId()))
                .path("orders")
                .build();

        dto.ordersCount = uriInfo.getBaseUriBuilder()
                .path("api/chefs")
                .path(String.valueOf(c.getId()))
                .path("orders")
                .path("count")
                .build();

        dto.reviews = uriInfo.getBaseUriBuilder()
                .path("api/chefs").path(String.valueOf(c.getId())).path("reviews").build();

        dto.dishes = uriInfo.getBaseUriBuilder()
                .path("api/dishes").queryParam("chefId", c.getId()).build();

        if (c.getNeighborhood() != null) {
            dto.neighborhood = uriInfo.getBaseUriBuilder()
                    .path("api/neighborhoods")
                    .path(String.valueOf(c.getNeighborhood().getId()))
                    .build();
        }
        
        // Add image URI if image exists
        if (c.getFkImage() > 0) {
            dto.image = uriInfo.getBaseUriBuilder()
                    .path("api/images").path(String.valueOf(c.getFkImage())).build();
        }
        
        return dto;
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isChef() { return chef; }
    public URI getSelf() { return self; }
    public URI getSales() { return sales; }
    public URI getOrdersCount() { return ordersCount; }
    public URI getNeighborhood() { return neighborhood; }
    public URI getOrders() { return orders; }
    public URI getReviews() { return reviews; }
    public URI getDishes() { return dishes; }
    public String getAddress() { return address; }
    public URI getImage() { return image; }
    public String getDescription() { return description; }
    public boolean isCash() { return cash; }
    public boolean isTransfer() { return transfer; }
    public String getCbu() { return cbu; }
    public Double getRating() { return rating; }
    public int getRatingQty() { return ratingQty; }
    public int getDishCount() { return dishCount; }
    public void setDishCount(int dishCount) { this.dishCount = dishCount; }
}


