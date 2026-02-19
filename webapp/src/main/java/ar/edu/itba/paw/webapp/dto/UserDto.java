package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.User;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class UserDto {
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phone;
    protected boolean chef;
    protected String language;
    protected URI self;
    protected URI orders;

    public static UserDto fromUser(User u) {
        UserDto dto = new UserDto();
        dto.mapFromModel(u);
        return dto;
    }

    public static UserDto fromUser(UriInfo uriInfo, User u) {
        UserDto dto = fromUser(u);
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/users").path(String.valueOf(u.getId())).build();
        dto.orders = uriInfo.getBaseUriBuilder()
                .path("api/users")
                .path(String.valueOf(u.getId()))
                .path("orders")
                .build();
        return dto;
    }

    protected void mapFromModel(User u) {
        this.firstName = u.getFirstName();
        this.lastName = u.getLastName();
        this.email = u.getEmail();
        this.phone = u.getPhoneNumber();
        this.chef = u.isIsChef();
        this.language = u.getLanguage();
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isChef() { return chef; }
    public String getLanguage() { return language; }
    public URI getSelf() { return self; }
    public URI getOrders() { return orders; }
}


