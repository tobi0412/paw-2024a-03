package ar.edu.itba.paw.interfaces.exceptions;

/**
 * Thrown when a chef attempts to create a new dish but has already reached
 * the maximum allowed number of dishes (e.g. 500).
 */
public class ChefMaxDishesExceededException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final int currentCount;
    private final int maxAllowed;

    public ChefMaxDishesExceededException(int currentCount, int maxAllowed) {
        super("Chef has exceeded the maximum number of dishes allowed");
        this.currentCount = currentCount;
        this.maxAllowed = maxAllowed;
    }

    public int getCurrentCount() {
        return currentCount;
    }

    public int getMaxAllowed() {
        return maxAllowed;
    }
}
