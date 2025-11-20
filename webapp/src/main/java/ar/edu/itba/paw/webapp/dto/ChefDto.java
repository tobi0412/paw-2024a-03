package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Chef;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class ChefDto {
    protected int id;
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phone;
    protected boolean chef;
    protected URI self;
    private Integer neighborhoodId;
    private String neighborhoodName;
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
        dto.id = c.getId();
        dto.firstName = c.getFirstName();
        dto.lastName = c.getLastName();
        dto.email = c.getEmail();
        dto.phone = c.getPhoneNumber();
        dto.chef = true;
        //todo: chequear si es asi o con llamada a API de neighborhood
        if (c.getNeighborhood() != null) {
            dto.neighborhoodId = c.getNeighborhood().getId();
            dto.neighborhoodName = c.getNeighborhood().getName();
        }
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
                .path("api/chef").path(String.valueOf(dto.id)).build();
        
        // Add image URI if image exists
        if (c.getFkImage() > 0) {
            dto.image = uriInfo.getBaseUriBuilder()
                    .path("api/images").path(String.valueOf(c.getFkImage())).build();
        }
        
        return dto;
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isChef() { return chef; }
    public URI getSelf() { return self; }
    public Integer getNeighborhoodId() { return neighborhoodId; }
    public String getNeighborhoodName() { return neighborhoodName; }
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


