package ar.edu.itba.paw.webapp.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

public class DishUpdateForm {
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    private String name;
    
    @Size(min = 1, max = 500, message = "Description must be between 1 and 500 characters")
    private String description;
    
    @Min(value = 0, message = "Price cannot be negative")
    private Double price;
    
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;
    
    private Boolean available;
    private Integer categoryId;
    private Integer stepId; // 1=ENTRADA, 2=PRINCIPAL, 3=POSTRE

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    
    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
    
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    
    public Integer getStepId() { return stepId; }
    public void setStepId(Integer stepId) { this.stepId = stepId; }
}
