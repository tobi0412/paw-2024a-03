package ar.edu.itba.paw.webapp.form;

import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class DishUpdateFormData {
    
    @FormDataParam("name")
    @NotBlank(message = "{validation.dishUpdateFormData.name.required}")
    private String name;

    @FormDataParam("category")
    @NotNull(message = "{validation.dishUpdateFormData.category.required}")
    @Positive(message = "{validation.dishUpdateFormData.category.positive}")
    private Integer categoryId;

    @FormDataParam("description")
    @NotBlank(message = "{validation.dishUpdateFormData.description.required}")
    private String description;

    @FormDataParam("stock")
    @NotNull(message = "{validation.dishUpdateFormData.stock.required}")
    @Min(value = 0, message = "{validation.dishUpdateFormData.stock.min}")
    private Integer stock;

    @FormDataParam("price")
    @NotNull(message = "{validation.dishUpdateFormData.price.required}")
    @Positive(message = "{validation.dishUpdateFormData.price.positive}")
    private Double price;

    @FormDataParam("step")
    @NotNull(message = "{validation.dishUpdateFormData.step.required}")
    @Min(value = 1, message = "{validation.dishUpdateFormData.step.range}")
    @Max(value = 3, message = "{validation.dishUpdateFormData.step.range}")
    private Integer stepId;

    @FormDataParam("available")
    @NotNull(message = "{validation.dishUpdateFormData.available.required}")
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

