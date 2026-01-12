package ar.edu.itba.paw.interfaces;

public class PatchDishRequest {
    private Integer stock;
    private Boolean available;
    
    public PatchDishRequest() {
    }
    
    public Integer getStock() {
        return stock;
    }
    
    public void setStock(Integer stock) {
        this.stock = stock;
    }
    
    public Boolean getAvailable() {
        return available;
    }
    
    public void setAvailable(Boolean available) {
        this.available = available;
    }
    
    public boolean hasStock() {
        return stock != null;
    }
    
    public boolean hasAvailable() {
        return available != null;
    }
}

