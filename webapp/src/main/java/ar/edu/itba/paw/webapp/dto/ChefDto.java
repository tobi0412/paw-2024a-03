package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Chef;

public class ChefDto extends UserDto {
    private Integer neighborhoodId;
    private String neighborhoodName;
    private String address;
    private int imageId;
    private String description;
    private boolean cash;
    private boolean transfer;
    private String cbu;
    private Double rating;
    private int ratingQty;

    public static ChefDto fromChef(Chef c) {
        ChefDto dto = new ChefDto();
        // User data
        UserDto base = UserDto.fromUser(c);
        dto.id = base.getId();
        dto.firstName = base.getFirstName();
        dto.lastName = base.getLastName();
        dto.email = base.getEmail();
        dto.phone = base.getPhone();
        dto.chef = true;
        dto.self = "/api/chefs/" + dto.id;
        //todo: chequear si es asi o con llamada a API de neighborhood
        if (c.getNeighborhood() != null) {
            dto.neighborhoodId = c.getNeighborhood().getId();
            dto.neighborhoodName = c.getNeighborhood().getName();
        }
        dto.address = c.getAddress();
        dto.imageId = c.getFkImage();
        dto.description = c.getDescription();
        dto.cash = c.isCash();
        dto.transfer = c.isTransfer();
        dto.cbu = c.getCbu();
        dto.rating = c.getRating();
        dto.ratingQty = c.getRatingQty();
        return dto;
    }

    public Integer getNeighborhoodId() { return neighborhoodId; }
    public String getNeighborhoodName() { return neighborhoodName; }
    public String getAddress() { return address; }
    public int getImageId() { return imageId; }
    public String getDescription() { return description; }
    public boolean isCash() { return cash; }
    public boolean isTransfer() { return transfer; }
    public String getCbu() { return cbu; }
    public Double getRating() { return rating; }
    public int getRatingQty() { return ratingQty; }
}


