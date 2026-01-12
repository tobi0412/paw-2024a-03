package ar.edu.itba.paw.interfaces;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

public class UpdateDishRequest {
    private String name;
    private Integer categoryId;
    private String description;
    private Integer stepCode;
    private Integer stock;
    private Double price;
    private Boolean available;
    private InputStream imageInputStream;
    private MultipartFile imageFile;
    
    public UpdateDishRequest() {
    }
    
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
    
    public Integer getStepCode() {
        return stepCode;
    }
    
    public void setStepCode(Integer stepCode) {
        this.stepCode = stepCode;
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
    
    public Boolean getAvailable() {
        return available;
    }
    
    public void setAvailable(Boolean available) {
        this.available = available;
    }
    
    public InputStream getImageInputStream() {
        return imageInputStream;
    }
    
    public void setImageInputStream(InputStream imageInputStream) {
        this.imageInputStream = imageInputStream;
    }
    
    public MultipartFile getImageFile() {
        return imageFile;
    }
    
    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
    }
    
    public boolean hasImage() {
        return imageInputStream != null || imageFile != null;
    }
    
    public void setImageFromInputStream(InputStream imageInputStream, MultipartFileFactory multipartFileFactory) throws IOException {
        if (imageInputStream != null) {
            byte[] bytes = readInputStream(imageInputStream);
            if (bytes.length > 0) {
                this.imageFile = multipartFileFactory.createMultipartFile("file", "dish-image.jpg", "image/jpeg", bytes);
            }
        }
    }
    
    private byte[] readInputStream(InputStream inputStream) throws IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int nRead;
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }
    
    @FunctionalInterface
    public interface MultipartFileFactory {
        MultipartFile createMultipartFile(String name, String originalFilename, String contentType, byte[] content);
    }
}

