package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.PaymentMethod;

import java.util.Locale;

/**
 * Request object for creating an order.
 * Encapsulates all data needed to create an order, including validation.
 */
public class CreateOrderRequest {
    private int chefId;
    private int[] dishIds;
    private int[] quantities;
    private String paymentMethod; // Will be parsed to PaymentMethod enum
    private String baseUrl;
    private Locale locale;
    
    public CreateOrderRequest() {
    }
    
    public int getChefId() {
        return chefId;
    }
    
    public void setChefId(int chefId) {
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
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
    
    public Locale getLocale() {
        return locale;
    }
    
    public void setLocale(Locale locale) {
        this.locale = locale;
    }
    
    /**
     * Checks if a payment method was provided
     */
    public boolean hasPaymentMethod() {
        return paymentMethod != null && !paymentMethod.trim().isEmpty();
    }
}

