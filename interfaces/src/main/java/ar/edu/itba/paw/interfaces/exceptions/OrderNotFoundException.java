package ar.edu.itba.paw.interfaces.exceptions;

public class OrderNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public OrderNotFoundException(int orderId) {
        super("Order not found with ID: " + orderId);
    }
    
    public OrderNotFoundException(String message) {
        super(message);
    }
    
    public OrderNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

