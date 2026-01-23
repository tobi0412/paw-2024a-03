package ar.edu.itba.paw.interfaces.exceptions;

public class NeighborhoodNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public NeighborhoodNotFoundException(int id) {
        super("Neighborhood not found with ID: " + id);
    }
    
    public NeighborhoodNotFoundException(String message) {
        super(message);
    }
}
