package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.validation.Image;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class EditChefForm {

    @NotEmpty
    @Size(min=3, max = 255)
    @Pattern(regexp = "[a-zA-ZáéíóúñçÁÉÍÓÚÑÇ ]+")
    private String firstName;

    @NotEmpty
    @Size(min=3, max = 255)
    @Pattern(regexp = "[a-zA-ZáéíóúñçÁÉÍÓÚÑÇ ]+")
    private String lastName;

    @NotEmpty
    @Pattern(regexp = "^(\\+\\d{1,3})?\\d{8,12}$")
    private String phone;

    @NotEmpty
    @Size(min=3, max = 255)
    private String address;

    private int fkNeighborhood;

    @NotEmpty
    private String description;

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

    public void setFkNeighborhood(int fkNeighborhood) {
        this.fkNeighborhood = fkNeighborhood;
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


    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
}

