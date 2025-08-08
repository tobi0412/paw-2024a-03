package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.models.User;

public class UserDto {
    protected int id;
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phone;
    protected boolean chef;
    protected String self;

    public static UserDto fromModel(User u) {
        UserDto dto = new UserDto();
        dto.mapFromModel(u);
        dto.self = "/api/users/" + dto.id;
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
    public String getSelf() { return self; }
}


