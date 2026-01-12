package ar.edu.itba.paw.interfaces.exceptions;

public class DishNotBelongsToChefException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    private final int dishId;
    private final int chefId;
    
    public DishNotBelongsToChefException(int dishId, int chefId) {
        super("Dish ID " + dishId + " does not belong to the specified chef (ID: " + chefId + ")");
        this.dishId = dishId;
        this.chefId = chefId;
    }
    
    public DishNotBelongsToChefException(String message) {
        super(message);
        this.dishId = 0;
        this.chefId = 0;
    }
    
    public int getDishId() {
        return dishId;
    }
    
    public int getChefId() {
        return chefId;
    }
}

