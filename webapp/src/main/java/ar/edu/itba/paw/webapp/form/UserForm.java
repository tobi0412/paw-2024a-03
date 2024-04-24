package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.webapp.validation.UniqueEmail;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class UserForm {

    @NotEmpty
    @Size(min=3, max = 255)
    @Pattern(regexp = "[a-zA-Z ]+")
    private String first_name;

    @NotEmpty
    @Size(min=3, max = 255)
    @Pattern(regexp = "[a-zA-Z ]+")
    private String last_name;

    @Email
    @NotEmpty
    @UniqueEmail
    private String mail;

    @NotEmpty
    @Pattern(regexp = "^\\d{8,10}$")
    private String phone;


    @NotEmpty
    @Size(min = 8)
    private String password;

    @NotEmpty
    @Size(min = 8)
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

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }
}

