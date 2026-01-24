package ar.edu.itba.paw.webapp.form;


public final class OrderStatusConstants {
    

    public static final String VALIDATION_PATTERN = 
        "PENDING_CONFIRMATION|REJECTED|PENDING_PAYMENT|PAYMENT_MADE|READY_FOR_PICKUP|DELIVERED";
    

    public static final String VALIDATION_MESSAGE = 
        "Status must be one of: PENDING_CONFIRMATION, REJECTED, PENDING_PAYMENT, PAYMENT_MADE, READY_FOR_PICKUP, DELIVERED";
    
    private OrderStatusConstants() {
        // Utility class, no instanciación
    }
}

