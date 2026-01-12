package ar.edu.itba.paw.interfaces.exceptions;

public class CategoryNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public CategoryNotFoundException(int categoryId) {
        super("Category not found with ID: " + categoryId);
    }
    
    public CategoryNotFoundException(String message) {
        super(message);
    }
    
    public CategoryNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

