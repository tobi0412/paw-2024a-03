package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Step;

public class StepDto {

    private int code;
    private String name;
    private String key;
    public static StepDto from(Step s){
            StepDto d = new StepDto();
            d.code = s.getCode();
            d.name = s.getName();
            d.key = s.name();
            return d;
    }


        public int getCode(){return code;}
    public String getName(){return name;}
    public String getKey(){return key;}

}


