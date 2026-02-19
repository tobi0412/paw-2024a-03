package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.AssertTrue;

public class PasswordResetRequestForm {
    
    private String token;
    
    private String password;
    
    private String repeatPassword;

    private String language;

    @AssertTrue(message = "{validation.passwordResetRequestForm.isPasswordResetValid}")
    private boolean isPasswordResetValid() {
        boolean hasLanguage = language != null && !language.trim().isEmpty();
        boolean hasToken = token != null && !token.trim().isEmpty();
        boolean hasPassword = password != null && !password.trim().isEmpty();
        boolean hasRepeatPassword = repeatPassword != null && !repeatPassword.trim().isEmpty();
        
        // Si solo se envía language, es válido
        if (hasLanguage && !hasToken && !hasPassword && !hasRepeatPassword) {
            return true;
        }
        
        // Si se envía token/password, todos son requeridos
        if (hasToken || hasPassword || hasRepeatPassword) {
            return hasToken && hasPassword && hasRepeatPassword;
        }
        
        // Si no se envía nada, es inválido
        return false;
    }

    @AssertTrue(message = "{validation.passwordResetRequestForm.isPasswordMatch}")
    private boolean isPasswordMatch() {
        // Solo validar si se están enviando passwords
        if (password == null && repeatPassword == null) {
            return true;
        }
        if (password == null || repeatPassword == null) {
            return false; // Si uno está presente, ambos deben estar
        }
        return password.equals(repeatPassword);
    }

    @AssertTrue(message = "{validation.passwordResetRequestForm.isLanguageValid}")
    private boolean isLanguageValid() {
        if (language == null || language.trim().isEmpty()) {
            return true;
        }
        return language.equals("es") || language.equals("en");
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

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}

