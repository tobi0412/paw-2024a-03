package ar.edu.itba.paw.webapp.exception;

public class ChefNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public ChefNotFoundException(int chefId) {
        super("Chef not found with ID: " + chefId);
    }
}
