package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.User;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class UserDto {
    protected int id;
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phone;
    protected boolean chef;
    protected URI self;

    public static UserDto fromUser(User u) {
        UserDto dto = new UserDto();
        dto.mapFromModel(u);
        return dto;
    }

    public static UserDto fromUser(UriInfo uriInfo, User u) {
        UserDto dto = fromUser(u);
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/user").path(String.valueOf(dto.id)).build();
        return dto;
    }

    protected void mapFromModel(User u) {
        this.id = u.getId();
        this.firstName = u.getFirstName();
        this.lastName = u.getLastName();
        this.email = u.getEmail();
        this.phone = u.getPhoneNumber();
        this.chef = u.isIsChef();
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isChef() { return chef; }
    public URI getSelf() { return self; }
}


