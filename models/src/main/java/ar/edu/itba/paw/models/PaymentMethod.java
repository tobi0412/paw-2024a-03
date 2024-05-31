package ar.edu.itba.paw.models;

public enum PaymentMethod {
    CASH(0,"cash"),// para algun caso borde
    TRANSFER(1, "transfer");

    private int code;

    private String name;

    PaymentMethod(int i, String transfer) {
        this.code=i;
        this.name=transfer;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


}
