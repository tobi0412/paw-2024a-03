package ar.edu.itba.paw.interfaces.exceptions;

public class InsufficientStockException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    private final String dishName;
    private final int available;
    private final int requested;
    
    public InsufficientStockException(String dishName, int available, int requested) {
        super(buildMessage(dishName, available, requested));
        this.dishName = dishName;
        this.available = available;
        this.requested = requested;
    }
    
    private static String buildMessage(String dishName, int available, int requested) {
        String name = dishName != null ? dishName : "el plato";
        if (available == 0) {
            return "Lo sentimos, " + name + " ya no está disponible. El stock se ha agotado.";
        } else if (available == 1) {
            return "Lo sentimos, solo queda 1 unidad disponible de " + name + ". Has solicitado " + requested + ".";
        } else {
            return "Lo sentimos, solo quedan " + available + " unidades disponibles de " + name + ". Has solicitado " + requested + ".";
        }
    }
    
    public String getDishName() {
        return dishName;
    }
    
    public int getAvailable() {
        return available;
    }
    
    public int getRequested() {
        return requested;
    }
}

