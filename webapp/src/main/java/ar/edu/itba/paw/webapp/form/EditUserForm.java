package ar.edu.itba.paw.webapp.form;

import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class EditUserForm {

    @NotEmpty
    @Size(min=3, max = 255)
    @Pattern(regexp = "[a-zA-ZáéíóúñçÁÉÍÓÚÑÇ ]+")
    private String firstName;

    @NotEmpty
    @Size(min=3, max = 255)
    @Pattern(regexp = "[a-zA-ZáéíóúñçÁÉÍÓÚÑÇ ]+")
    private String lastName;

    @NotEmpty
    @Pattern(regexp = "^(\\+\\d{1,3})?\\d{8,12}$")
    private String phone;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
}

