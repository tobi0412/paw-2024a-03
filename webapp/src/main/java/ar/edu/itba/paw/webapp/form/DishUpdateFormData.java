package ar.edu.itba.paw.webapp.form;

import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class DishUpdateFormData {
    
    @FormDataParam("name")
    @NotBlank(message = "Name is required")
    private String name;

    @FormDataParam("category")
    @NotNull(message = "Category is required")
    @Positive(message = "Category ID must be positive")
    private Integer categoryId;

    @FormDataParam("description")
    @NotBlank(message = "Description is required")
    private String description;

    @FormDataParam("stock")
    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    @FormDataParam("price")
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private Double price;

    @FormDataParam("step")
    @NotNull(message = "Step is required")
    @Min(value = 1, message = "Step code must be between 1 and 3")
    @Max(value = 3, message = "Step code must be between 1 and 3")
    private Integer stepId;

    @FormDataParam("available")
    @NotNull(message = "Available status is required")
    private Boolean available;

    @FormDataParam("image")
    private java.io.InputStream imageInputStream;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getStepId() {
        return stepId;
    }

    public void setStepId(Integer stepId) {
        this.stepId = stepId;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public java.io.InputStream getImageInputStream() {
        return imageInputStream;
    }

    public void setImageInputStream(java.io.InputStream imageInputStream) {
        this.imageInputStream = imageInputStream;
    }
}

