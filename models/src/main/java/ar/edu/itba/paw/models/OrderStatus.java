package ar.edu.itba.paw.models;

public class OrderStatus {
    private int code;
    private String status;

    public OrderStatus(int code, String status) {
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
