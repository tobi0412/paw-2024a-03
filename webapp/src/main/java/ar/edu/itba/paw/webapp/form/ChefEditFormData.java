package ar.edu.itba.paw.webapp.form;

import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

public class ChefEditFormData {
    
    @FormDataParam("firstName")
    @NotBlank(message = "First name is required")
    @Size(min = 3, max = 255, message = "First name must be between 3 and 255 characters")
    @Pattern(regexp = "[a-zA-ZáéíóúñÁÉÍÓÚÑ ]+", message = "First name must contain only letters and spaces")
    private String firstName;

    @FormDataParam("lastName")
    @NotBlank(message = "Last name is required")
    @Size(min = 3, max = 255, message = "Last name must be between 3 and 255 characters")
    @Pattern(regexp = "[a-zA-ZáéíóúñÁÉÍÓÚÑ ]+", message = "Last name must contain only letters and spaces")
    private String lastName;

    @FormDataParam("phone")
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^(\\+\\d{1,3})?\\d{8,12}$", message = "Phone must be a valid phone number")
    private String phone;

    @FormDataParam("address")
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @FormDataParam("description")
    @NotBlank(message = "Description is required")
    private String description;

    @FormDataParam("neighborhoodId")
    @NotNull(message = "Neighborhood ID is required")
    @Positive(message = "Neighborhood ID must be positive")
    private Integer neighborhoodId;

    @FormDataParam("cash")
    @NotNull(message = "Cash payment method is required")
    private Boolean cash;

    @FormDataParam("transfer")
    @NotNull(message = "Transfer payment method is required")
    private Boolean transfer;

    @FormDataParam("cbu")
    @Size(max = 63, message = "CBU must not exceed 63 characters")
    private String cbu;

    @FormDataParam("image")
    private java.io.InputStream imageInputStream;

    @AssertTrue(message = "At least one payment method (cash or transfer) must be selected")
    private boolean isAtLeastOnePaymentMethodSelected() {
        return cash != null && cash || transfer != null && transfer;
    }

    @AssertTrue(message = "CBU is required when transfer payment method is selected")
    private boolean isCbuRequiredForTransfer() {
        if (transfer == null || !transfer) {
            return true; // CBU not required if transfer is not selected
        }
        return cbu != null && !cbu.trim().isEmpty();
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getNeighborhoodId() {
        return neighborhoodId;
    }

    public void setNeighborhoodId(Integer neighborhoodId) {
        this.neighborhoodId = neighborhoodId;
    }

    public Boolean getCash() {
        return cash;
    }

    public void setCash(Boolean cash) {
        this.cash = cash;
    }

    public Boolean getTransfer() {
        return transfer;
    }

    public void setTransfer(Boolean transfer) {
        this.transfer = transfer;
    }

    public String getCbu() {
        return cbu;
    }

    public void setCbu(String cbu) {
        this.cbu = cbu;
    }

    public java.io.InputStream getImageInputStream() {
        return imageInputStream;
    }

    public void setImageInputStream(java.io.InputStream imageInputStream) {
        this.imageInputStream = imageInputStream;
    }
}

