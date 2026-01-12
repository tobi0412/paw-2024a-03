package ar.edu.itba.paw.interfaces.exceptions;

public class StepNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public StepNotFoundException(int stepCode) {
        super("Step not found with code: " + stepCode);
    }
    
    public StepNotFoundException(String message) {
        super(message);
    }
    
    public StepNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

