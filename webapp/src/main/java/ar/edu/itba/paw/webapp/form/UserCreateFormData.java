package ar.edu.itba.paw.webapp.form;

import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class UserCreateFormData {
    
    @FormDataParam("firstName")
    @NotBlank(message = "First name is required")
    private String firstName;

    @FormDataParam("lastName")
    @NotBlank(message = "Last name is required")
    private String lastName;

    @FormDataParam("email")
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    @FormDataParam("password")
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @FormDataParam("repeatPassword")
    @NotBlank(message = "Repeat password is required")
    private String repeatPassword;

    @FormDataParam("phone")
    @NotBlank(message = "Phone is required")
    private String phone;

    @AssertTrue(message = "Passwords must match")
    private boolean isPasswordMatch() {
        if (password == null || repeatPassword == null) {
            return true; // Let @NotBlank handle null validation
        }
        return password.equals(repeatPassword);
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRepeatPassword() {
        return repeatPassword;
    }

    public void setRepeatPassword(String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}

