package ar.edu.itba.paw.models;

public enum OrderStatus {

    PENDING_CONFIRMATION(1, "pendiente_conf"),
    REJECTED(2, "rechazado"),
    PENDING_PAYMENT(3, "pendiente_pago"),
    PAYMENT_MADE(4, "pago_realizado"),
    READY_FOR_PICKUP(5, "entrega"),
    DELIVERED(6, "fin");

    /**
     * Regex pattern para validación de formularios.
     * Generado dinámicamente desde los valores del enum.
     */
    public static final String VALIDATION_PATTERN;

    /**
     * Mensaje de error para validación de formularios.
     * Generado dinámicamente desde los valores del enum.
     */
    public static final String VALIDATION_MESSAGE;

    static {
        StringBuilder pattern = new StringBuilder();
        StringBuilder message = new StringBuilder("Status must be one of: ");
        OrderStatus[] values = OrderStatus.values();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                pattern.append("|");
                message.append(", ");
            }
            pattern.append(values[i].name());
            message.append(values[i].name());
        }
        VALIDATION_PATTERN = pattern.toString();
        VALIDATION_MESSAGE = message.toString();
    }

    private int code;
    private String status;

    OrderStatus(int code, String status) {
        this.code = code;
        this.status = status;
    }

    public int getCode() {
        return code;
    }

    public String getStatus() {
        return status;
    }

    public static OrderStatus getStatusByCode(int code) {

        for (OrderStatus status : OrderStatus.values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }

}
