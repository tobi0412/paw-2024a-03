package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Step;
import ar.edu.itba.paw.webapp.validation.Image;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.*;

public class UpdateDishForm {

    @NotEmpty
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

    private int category;
    private int step;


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


    public int getCategory() {
        return category;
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


    public void setCategory(int category) {
        this.category = category;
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
