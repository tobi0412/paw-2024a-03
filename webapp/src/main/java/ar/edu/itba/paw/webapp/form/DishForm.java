package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.validation.Image;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.*;

public class DishForm {

    @Size(min = 3, max = 56)
    private String name;

    @NotEmpty
    @Size(max = 255)
    private String description;

    @NotNull
    @PositiveOrZero
    private int stock;

    @NotNull
    @Positive
    private Double price;

    @NotEmpty
    @Pattern(regexp = "^\\d{8,10}$")
    private String phone;

    @Email
    @NotEmpty
    private String mail;

    private int category;
    private int neighborhood;
    private int step;

    @NotNull(message = "La imagen es requerida.")
    @Image
    private MultipartFile image;

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getStock() {
        return stock;
    }

    public Double getPrice() {
        return price;
    }

    public String getPhone() {
        return phone;
    }

    public String getMail() {
        return mail;
    }

    public int getCategory() {
        return category;
    }

    public int getNeighborhood() {
        return neighborhood;
    }

    public int getStep() {
        return step;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }


    public void setCategory(int category) {
        this.category = category;
    }

    public void setNeighborhood(int neighborhood) {
        this.neighborhood = neighborhood;
    }

    public void setStep(int step) {
        this.step = step;
    }

    public MultipartFile getImage() {
        return image;
    }

    public void setImage(MultipartFile image) {
        this.image = image;
    }
}
