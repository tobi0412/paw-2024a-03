package ar.edu.itba.paw.interfaces.exceptions;

public class EmailAlreadyTakenException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    private final String email;
    
    public EmailAlreadyTakenException(String email) {
        super("Email already taken: " + email);
        this.email = email;
    }
    
    public EmailAlreadyTakenException(String email, String message) {
        super(message);
        this.email = email;
    }
    
    public EmailAlreadyTakenException(String email, String message, Throwable cause) {
        super(message, cause);
        this.email = email;
    }
    
    public String getEmail() {
        return email;
    }
}

