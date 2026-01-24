package ar.edu.itba.paw.webapp.form;

public final class PaymentActionConstants {
    

    public static final String VALIDATION_PATTERN = "UPLOAD_RECEIPT|REJECT_PAYMENT";
    

    public static final String VALIDATION_MESSAGE = 
        "Payment action must be UPLOAD_RECEIPT or REJECT_PAYMENT";
    
    private PaymentActionConstants() {
        // Utility class, no instanciación
    }
}

