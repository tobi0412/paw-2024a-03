package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

public class CreateOrderRequestForm {
    
    @NotNull(message = "Chef ID is required")
    @Positive(message = "Chef ID must be positive")
    private Integer chefId;
    
    @NotNull(message = "Dish IDs are required")
    @Size(min = 1, message = "At least one dish is required")
    private int[] dishIds;
    
    @NotNull(message = "Quantities are required")
    @Size(min = 1, message = "At least one quantity is required")
    private int[] quantities;
    
    private String paymentMethod; // Puede ser "CASH" o "TRANSFER" (opcional)

    @AssertTrue(message = "Dish IDs and quantities must have the same length")
    private boolean isDishIdsAndQuantitiesSameLength() {
        if (dishIds == null || quantities == null) {
            return true; // Let @NotNull handle null validation
        }
        return dishIds.length == quantities.length;
    }

    @AssertTrue(message = "All quantities must be greater than 0")
    private boolean areAllQuantitiesPositive() {
        if (quantities == null) {
            return true; // Let @NotNull handle null validation
        }
        for (int quantity : quantities) {
            if (quantity <= 0) {
                return false;
            }
        }
        return true;
    }

    public Integer getChefId() {
        return chefId;
    }

    public void setChefId(Integer chefId) {
        this.chefId = chefId;
    }

    public int[] getDishIds() {
        return dishIds;
    }

    public void setDishIds(int[] dishIds) {
        this.dishIds = dishIds;
    }

    public int[] getQuantities() {
        return quantities;
    }

    public void setQuantities(int[] quantities) {
        this.quantities = quantities;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}

