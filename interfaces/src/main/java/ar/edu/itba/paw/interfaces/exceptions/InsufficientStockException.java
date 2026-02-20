package ar.edu.itba.paw.interfaces.exceptions;

public class InsufficientStockException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    private final String dishName;
    private final int available;
    private final int requested;
    
    public InsufficientStockException(String dishName, int available, int requested) {
        super("Insufficient stock");
        this.dishName = dishName;
        this.available = available;
        this.requested = requested;
    }
    
    public String getDishName() {
        return dishName;
    }
    
    public int getAvailable() {
        return available;
    }
    
    public int getRequested() {
        return requested;
    }
}

