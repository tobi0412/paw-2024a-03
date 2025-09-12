package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.PaymentMethod;

public class PaymentMethodDto {
    private int code;
    private String name;
    private String key;

    public static PaymentMethodDto from(PaymentMethod m){
        PaymentMethodDto d = new PaymentMethodDto();
        d.code = m.getCode();
        d.name = m.getName();
        d.key = m.name(); // devuelve el key del enum
        return d;
    }
    public int getCode(){return code;}
    public String getName(){return name;}
    public String getKey(){return key;}
}
