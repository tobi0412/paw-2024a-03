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
    @NotBlank(message = "{NotBlank.ChefEditFormData.firstName}")
    @Size(min = 3, max = 255, message = "{Size.ChefEditFormData.firstName}")
    @Pattern(regexp = "[a-zA-ZáéíóúñÁÉÍÓÚÑ ]+", message = "{Pattern.ChefEditFormData.firstName}")
    private String firstName;

    @FormDataParam("lastName")
    @NotBlank(message = "{NotBlank.ChefEditFormData.lastName}")
    @Size(min = 3, max = 255, message = "{Size.ChefEditFormData.lastName}")
    @Pattern(regexp = "[a-zA-ZáéíóúñÁÉÍÓÚÑ ]+", message = "{Pattern.ChefEditFormData.lastName}")
    private String lastName;

    @FormDataParam("phone")
    @NotBlank(message = "{NotBlank.ChefEditFormData.phone}")
    @Pattern(regexp = "^(\\+\\d{1,3})?\\d{8,12}$", message = "{Pattern.ChefEditFormData.phone}")
    private String phone;

    @FormDataParam("address")
    @NotBlank(message = "{NotBlank.ChefEditFormData.address}")
    @Size(max = 255, message = "{Size.ChefEditFormData.address}")
    private String address;

    @FormDataParam("description")
    @NotBlank(message = "{NotBlank.ChefEditFormData.description}")
    private String description;

    @FormDataParam("neighborhoodId")
    @NotNull(message = "{NotNull.ChefEditFormData.neighborhoodId}")
    @Positive(message = "{Positive.ChefEditFormData.neighborhoodId}")
    private Integer neighborhoodId;

    @FormDataParam("cash")
    @NotNull(message = "{NotNull.ChefEditFormData.cash}")
    private Boolean cash;

    @FormDataParam("transfer")
    @NotNull(message = "{NotNull.ChefEditFormData.transfer}")
    private Boolean transfer;

    @FormDataParam("cbu")
    @Size(max = 63, message = "{Size.ChefEditFormData.cbu}")
    private String cbu;

    @FormDataParam("image")
    private java.io.InputStream imageInputStream;

    @AssertTrue(message = "{AssertTrue.ChefEditFormData.isAtLeastOnePaymentMethodSelected}")
    private boolean isAtLeastOnePaymentMethodSelected() {
        return cash != null && cash || transfer != null && transfer;
    }

    @AssertTrue(message = "{AssertTrue.ChefEditFormData.isCbuRequiredForTransfer}")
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

