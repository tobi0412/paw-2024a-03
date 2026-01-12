package ar.edu.itba.paw.interfaces.exceptions;

public class UnauthorizedOperationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public UnauthorizedOperationException(String message) {
        super(message);
    }
    
    public UnauthorizedOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}

