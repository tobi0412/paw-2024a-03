package ar.edu.itba.paw.webapp.exception;

public class UserNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 676070613730583976L;
    
    public UserNotFoundException(int userId) {
        super("User not found with ID: " + userId);
    }
    
    public UserNotFoundException(String email) {
        super("User not found with email: " + email);
    }
    
    public UserNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
