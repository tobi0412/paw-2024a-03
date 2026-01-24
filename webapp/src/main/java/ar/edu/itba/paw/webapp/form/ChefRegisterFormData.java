package ar.edu.itba.paw.webapp.form;

import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

public class ChefRegisterFormData {
    
    @FormDataParam("neighborhoodId")
    @NotNull(message = "{validation.chefRegisterFormData.neighborhoodId.required}")
    @Positive(message = "{validation.chefRegisterFormData.neighborhoodId.positive}")
    private Integer neighborhoodId;

    @FormDataParam("address")
    @NotBlank(message = "{validation.chefRegisterFormData.address.required}")
    @Size(max = 255, message = "{validation.chefRegisterFormData.address.size}")
    private String address;

    @FormDataParam("description")
    @NotBlank(message = "{validation.chefRegisterFormData.description.required}")
    private String description;

    @FormDataParam("cash")
    @NotNull(message = "{validation.chefRegisterFormData.cash.required}")
    private Boolean cash;

    @FormDataParam("transfer")
    @NotNull(message = "{validation.chefRegisterFormData.transfer.required}")
    private Boolean transfer;

    @FormDataParam("cbu")
    @Size(max = 63, message = "{validation.chefRegisterFormData.cbu.size}")
    private String cbu;

    @FormDataParam("image")
    private java.io.InputStream imageInputStream;

    @AssertTrue(message = "{validation.chefRegisterFormData.isAtLeastOnePaymentMethodSelected}")
    private boolean isAtLeastOnePaymentMethodSelected() {
        return cash != null && cash || transfer != null && transfer;
    }

    @AssertTrue(message = "{validation.chefRegisterFormData.isCbuRequiredForTransfer}")
    private boolean isCbuRequiredForTransfer() {
        if (transfer == null || !transfer) {
            return true; // CBU not required if transfer is not selected
        }
        return cbu != null && !cbu.trim().isEmpty();
    }

    public Integer getNeighborhoodId() {
        return neighborhoodId;
    }

    public void setNeighborhoodId(Integer neighborhoodId) {
        this.neighborhoodId = neighborhoodId;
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

