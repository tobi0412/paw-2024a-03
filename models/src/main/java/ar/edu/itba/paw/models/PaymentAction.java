package ar.edu.itba.paw.models;

/**
 * Enum que representa las acciones de pago disponibles para órdenes.
 * 
 * UPLOAD_RECEIPT: El comprador sube un comprobante de pago (transferencia bancaria)
 * REJECT_PAYMENT: El chef rechaza un comprobante de pago subido por el comprador
 */
public enum PaymentAction {
    UPLOAD_RECEIPT,
    REJECT_PAYMENT;

    /**
     * Convierte un string a PaymentAction de forma case-insensitive.
     * 
     * @param action String a convertir
     * @return PaymentAction correspondiente o null si no es válido
     */
    public static PaymentAction fromString(String action) {
        if (action == null || action.trim().isEmpty()) {
            return null;
        }
        try {
            return PaymentAction.valueOf(action.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Verifica si un string es un valor válido de PaymentAction.
     * 
     * @param action String a verificar
     * @return true si es válido, false en caso contrario
     */
    public static boolean isValid(String action) {
        return fromString(action) != null;
    }
}

