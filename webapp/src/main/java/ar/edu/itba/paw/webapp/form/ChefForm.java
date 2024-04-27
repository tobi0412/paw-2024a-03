package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.validation.Image;
import ar.edu.itba.paw.webapp.validation.UniqueEmail;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.*;

public class ChefForm {

    @NotEmpty
    @Size(min=3, max = 255)
    private String address;

    private int fk_neighborhood;

    @NotEmpty
    private String description;

    @NotNull(message = "La imagen es requerida.")
    @Image
    private MultipartFile image;

    public String getAddress() {
        return address;
    }

    public void setAddress(String address){
        this.address = address;
    }

    public int getFk_neighborhood(){
        return fk_neighborhood;
    }

    public void setFk_neighborhood(int fk_neighborhood) {
        this.fk_neighborhood = fk_neighborhood;
    }

    public MultipartFile getImage(){
        return image;
    }

    public void setImage(MultipartFile image) {
        this.image = image;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

