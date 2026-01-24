package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;

public class EditUserForm {

    @NotBlank(message = "{validation.editUserForm.firstName.required}")
    private String firstName;

    @NotBlank(message = "{validation.editUserForm.lastName.required}")
    private String lastName;

    @NotBlank(message = "{validation.editUserForm.phone.required}")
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

