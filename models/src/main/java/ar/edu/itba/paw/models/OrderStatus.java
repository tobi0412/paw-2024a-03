package ar.edu.itba.paw.models;

public enum OrderStatus {

    PENDING_CONFIRMATION(1, "pendiente_conf"),
    REJECTED(2, "rechazado"),
    PENDING_PAYMENT(3, "pendiente_pago"),
    PAYMENT_MADE(4, "pago_realizado"),
    READY_FOR_PICKUP(5, "entrega"),
    DELIVERED(6, "fin");

    public static final String VALIDATION_PATTERN = "PENDING_CONFIRMATION|REJECTED|PENDING_PAYMENT|PAYMENT_MADE|READY_FOR_PICKUP|DELIVERED";

    public static final String VALIDATION_MESSAGE = "Status must be one of: PENDING_CONFIRMATION, REJECTED, PENDING_PAYMENT, PAYMENT_MADE, READY_FOR_PICKUP, DELIVERED";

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
