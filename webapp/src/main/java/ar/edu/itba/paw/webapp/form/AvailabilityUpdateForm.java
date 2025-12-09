package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotNull;

public class AvailabilityUpdateForm {
    @NotNull(message = "Available status is required")
    private Boolean available;

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
}
