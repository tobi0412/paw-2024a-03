package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotBlank;

public class PasswordResetRequestForm {
    
    @NotBlank(message = "{validation.passwordResetRequestForm.token.required}")
    private String token;
    
    @NotBlank(message = "{validation.passwordResetRequestForm.password.required}")
    private String password;
    
    @NotBlank(message = "{validation.passwordResetRequestForm.repeatPassword.required}")
    private String repeatPassword;

    @AssertTrue(message = "{validation.passwordResetRequestForm.isPasswordMatch}")
    private boolean isPasswordMatch() {
        if (password == null || repeatPassword == null) {
            return true; // Let @NotBlank handle null validation
        }
        return password.equals(repeatPassword);
    }

    public PasswordResetRequestForm() {
        // Constructor por defecto necesario para deserialización JSON
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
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
}

