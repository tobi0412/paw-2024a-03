package ar.edu.itba.paw.interfaces.exceptions;

public class PaymentMethodNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public PaymentMethodNotFoundException(int code) {
        super("Payment method not found with code: " + code);
    }
    
    public PaymentMethodNotFoundException(String message) {
        super(message);
    }
}
