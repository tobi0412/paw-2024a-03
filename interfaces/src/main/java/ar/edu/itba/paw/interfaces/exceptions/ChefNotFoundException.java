package ar.edu.itba.paw.interfaces.exceptions;

public class ChefNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public ChefNotFoundException(int chefId) {
        super("Chef not found with ID: " + chefId);
    }
    
    public ChefNotFoundException(String message) {
        super(message);
    }
    
    public ChefNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

