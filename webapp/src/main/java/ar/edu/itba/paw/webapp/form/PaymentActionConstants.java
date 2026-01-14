package ar.edu.itba.paw.webapp.form;

/**
 * Constantes para validación de PaymentAction en formularios.
 * 
 * IMPORTANTE: Estos valores deben mantenerse sincronizados con el enum PaymentAction.
 * Los valores aquí definidos corresponden a los nombres de los valores del enum:
 * - UPLOAD_RECEIPT
 * - REJECT_PAYMENT
 * 
 * Estos valores se usan en anotaciones de validación que requieren constantes
 * de compilación, por lo que no pueden generarse dinámicamente desde el enum.
 */
public final class PaymentActionConstants {
    
    /**
     * Regex pattern para validación de PaymentAction.
     * Debe contener todos los valores del enum PaymentAction separados por |
     */
    public static final String VALIDATION_PATTERN = "UPLOAD_RECEIPT|REJECT_PAYMENT";
    
    /**
     * Mensaje de error para validación de PaymentAction.
     * Debe listar todos los valores válidos del enum PaymentAction.
     */
    public static final String VALIDATION_MESSAGE = 
        "Payment action must be UPLOAD_RECEIPT or REJECT_PAYMENT";
    
    private PaymentActionConstants() {
        // Utility class, no instanciación
    }
}

