package ar.edu.itba.paw.interfaces.exceptions;

public class OrderStatusNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public OrderStatusNotFoundException(int code) {
        super("Order status not found with code: " + code);
    }
    
    public OrderStatusNotFoundException(String message) {
        super(message);
    }
}
