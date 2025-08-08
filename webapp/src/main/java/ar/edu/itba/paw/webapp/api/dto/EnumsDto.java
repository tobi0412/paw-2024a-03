package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.models.OrderStatus;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.models.Step;

public class EnumsDto {
    public static class OrderStatusDto {
        private int code; private String name; private String key;
        public static OrderStatusDto from(OrderStatus s) {
            OrderStatusDto d = new OrderStatusDto();
            d.code = s.getCode();
            d.name = s.getStatus();
            d.key = s.name();
            return d;
        }
        public int getCode(){return code;} public String getName(){return name;} public String getKey(){return key;}
    }

    public static class PaymentMethodDto {
        private int code; private String name; private String key;
        public static PaymentMethodDto from(PaymentMethod m){
            PaymentMethodDto d = new PaymentMethodDto();
            d.code = m.getCode();
            d.name = m.getName();
            d.key = m.name();
            return d;
        }
        public int getCode(){return code;} public String getName(){return name;} public String getKey(){return key;}
    }

    public static class StepDto {
        private int code; private String name; private String key;
        public static StepDto from(Step s){
            StepDto d = new StepDto();
            d.code = s.getCode();
            d.name = s.getName();
            d.key = s.name();
            return d;
        }
        public int getCode(){return code;} public String getName(){return name;} public String getKey(){return key;}
    }
}


