package ar.edu.itba.paw.models;

public enum PaymentMethod {
    UNDEFINED(0,"undefined"),
    CASH(1,"cash"),
    TRANSFER(2, "transfer");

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
