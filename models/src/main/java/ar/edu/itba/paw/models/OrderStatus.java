package ar.edu.itba.paw.models;

public enum OrderStatus {

    PENDING_CONFIRMATION(1, "Pendiente de confirmación"),
    REJECTED(2, "Rechazado"),
    PENDING_PAYMENT(3, "Pendiente de pago"),
    PAYMENT_MADE(4, "Pago realizado"),
    READY_FOR_PICKUP(5, "Listo para retirar");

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
}

