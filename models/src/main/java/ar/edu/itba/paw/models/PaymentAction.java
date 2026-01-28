package ar.edu.itba.paw.models;

public enum PaymentAction {
    UPLOAD_RECEIPT,
    REJECT_PAYMENT;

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

    public static boolean isValid(String action) {
        return fromString(action) != null;
    }
}

