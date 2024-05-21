package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.webapp.validation.Image;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.*;

public class ChefForm {

    @NotEmpty
    @Size(min=3, max = 255)
    private String address;


    private int fkNeighborhood;
//    private Neighborhood neighborhood;

    @NotEmpty
    private String description;

    @NotNull()
    @Image
    private MultipartFile image;

    public String getAddress() {
        return address;
    }

    public void setAddress(String address){
        this.address = address;
    }

    public int getFkNeighborhood() {
        return fkNeighborhood;
    }

//    public Neighborhood getNeighborhood(){
//            return neighborhood;
//    }

    public void setFkNeighborhood(int fkNeighborhood) {
        this.fkNeighborhood = fkNeighborhood;
    }

//    public void setNeighborhood(Neighborhood neighborhood) {
//        this.neighborhood = neighborhood;
//    }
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

