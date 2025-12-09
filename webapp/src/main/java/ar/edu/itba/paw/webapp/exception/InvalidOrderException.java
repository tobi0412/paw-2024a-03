package ar.edu.itba.paw.webapp.exception;

public class InvalidOrderException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public InvalidOrderException(String message) {
        super(message);
    }
    
    public InvalidOrderException(String message, Throwable cause) {
        super(message, cause);
    }
}
