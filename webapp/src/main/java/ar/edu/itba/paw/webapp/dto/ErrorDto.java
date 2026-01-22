package ar.edu.itba.paw.webapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO para respuestas de error de la API.
 * Usa Jackson para serialización automática a JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorDto {
    private String error;
    private String message;
    private String dishName;
    private Integer available;
    private Integer requested;
    private Boolean valid;

    public ErrorDto() {
    }

    public ErrorDto(String error) {
        this.error = error;
    }

    public ErrorDto(String error, String message) {
        this.error = error;
        this.message = message;
    }

    public static ErrorDto withError(String error) {
        return new ErrorDto(error);
    }

    public static ErrorDto withMessage(String message) {
        ErrorDto dto = new ErrorDto();
        dto.message = message;
        return dto;
    }

    public static ErrorDto withInsufficientStock(String error, String dishName, int available, int requested) {
        ErrorDto dto = new ErrorDto(error);
        dto.dishName = dishName;
        dto.available = available;
        dto.requested = requested;
        return dto;
    }

    public static ErrorDto withTokenValidation(String error, boolean valid) {
        ErrorDto dto = new ErrorDto(error);
        dto.valid = valid;
        return dto;
    }

    // Getters y setters
    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDishName() {
        return dishName;
    }

    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    public Integer getAvailable() {
        return available;
    }

    public void setAvailable(Integer available) {
        this.available = available;
    }

    public Integer getRequested() {
        return requested;
    }

    public void setRequested(Integer requested) {
        this.requested = requested;
    }

    public Boolean getValid() {
        return valid;
    }

    public void setValid(Boolean valid) {
        this.valid = valid;
    }
}

