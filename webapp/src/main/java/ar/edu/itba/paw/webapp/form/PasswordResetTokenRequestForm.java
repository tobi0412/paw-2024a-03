package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class PasswordResetTokenRequestForm {
    
    @NotNull(message = "{validation.passwordResetTokenRequestForm.email.required}")
    @NotBlank(message = "{validation.passwordResetTokenRequestForm.email.required}")
    @Email(message = "{validation.passwordResetTokenRequestForm.email.invalid}")
    private String email;

    public PasswordResetTokenRequestForm() {
        // Constructor por defecto necesario para deserialización JSON
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

