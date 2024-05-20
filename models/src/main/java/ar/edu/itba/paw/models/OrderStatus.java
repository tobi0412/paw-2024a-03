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

    public static OrderStatus getStatusByCode (int code){

        for (OrderStatus status : OrderStatus.values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
//        if(code == PENDING_CONFIRMATION.code){
//            return PENDING_CONFIRMATION;
//        }else if(code == REJECTED.code){
//            return REJECTED;
//        }else if(code == PENDING_PAYMENT.code){
//            return PENDING_PAYMENT;
//        }else if(code == PAYMENT_MADE.code){
//            return PAYMENT_MADE;
//        }else if(code == READY_FOR_PICKUP.code){
//            return READY_FOR_PICKUP;
//        }
        return null;
    }
}

