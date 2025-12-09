package ar.edu.itba.paw.webapp.exception;

public class DishNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public DishNotFoundException(int dishId) {
        super("Dish not found with ID: " + dishId);
    }
    
    public DishNotFoundException(String message) {
        super(message);
    }
    
    public DishNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
