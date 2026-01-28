package ar.edu.itba.paw.webapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO para respuestas de validación de token de reset de contraseña.
 * Usa Jackson para serialización automática a JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TokenValidationResponseDto {
    private int userId;
    private boolean valid;

    public TokenValidationResponseDto() {
    }

    public TokenValidationResponseDto(int userId, boolean valid) {
        this.userId = userId;
        this.valid = valid;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }
}
