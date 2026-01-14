package ar.edu.itba.paw.webapp.form;

/**
 * Constantes para validación de OrderStatus en formularios.
 * 
 * IMPORTANTE: Estos valores deben mantenerse sincronizados con el enum OrderStatus.
 * Los valores aquí definidos corresponden a los nombres de los valores del enum:
 * - PENDING_CONFIRMATION
 * - REJECTED
 * - PENDING_PAYMENT
 * - PAYMENT_MADE
 * - READY_FOR_PICKUP
 * - DELIVERED
 * 
 * Estos valores se usan en anotaciones de validación que requieren constantes
 * de compilación, por lo que no pueden generarse dinámicamente desde el enum.
 */
public final class OrderStatusConstants {
    
    /**
     * Regex pattern para validación de OrderStatus.
     * Debe contener todos los valores del enum OrderStatus separados por |
     */
    public static final String VALIDATION_PATTERN = 
        "PENDING_CONFIRMATION|REJECTED|PENDING_PAYMENT|PAYMENT_MADE|READY_FOR_PICKUP|DELIVERED";
    
    /**
     * Mensaje de error para validación de OrderStatus.
     * Debe listar todos los valores válidos del enum OrderStatus.
     */
    public static final String VALIDATION_MESSAGE = 
        "Status must be one of: PENDING_CONFIRMATION, REJECTED, PENDING_PAYMENT, PAYMENT_MADE, READY_FOR_PICKUP, DELIVERED";
    
    private OrderStatusConstants() {
        // Utility class, no instanciación
    }
}

