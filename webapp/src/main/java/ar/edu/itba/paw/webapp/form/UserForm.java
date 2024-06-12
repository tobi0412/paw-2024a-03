package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.validation.PasswordMatches;
import ar.edu.itba.paw.webapp.validation.UniqueEmail;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
@PasswordMatches
public class UserForm {

    @NotEmpty
    @Size(min=3, max = 255)
    @Pattern(regexp = "[a-zA-ZáéíóúñçÁÉÍÓÚÑÇ ]+")
    private String firstName;

    @NotEmpty
    @Size(min=3, max = 255)
    @Pattern(regexp = "[a-zA-ZáéíóúñçÁÉÍÓÚÑÇ ]+")
    private String lastName;

    @Email
    @NotEmpty
    @UniqueEmail
    private String mail;

    //pattern that accept phone numbers accepting "+" before the number

    @NotEmpty
    @Pattern(regexp = "^(\\+\\d{1,3})?\\d{8,12}$")
    private String phone;


    @NotEmpty
    @Size(min = 8)
    private String password;


    @NotEmpty
    private String repeatPassword;

    public String getRepeatPassword() {
        return repeatPassword;
    }

    public void setRepeatPassword(String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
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

