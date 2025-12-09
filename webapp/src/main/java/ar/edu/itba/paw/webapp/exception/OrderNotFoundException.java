package ar.edu.itba.paw.webapp.exception;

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
