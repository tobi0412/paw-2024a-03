package ar.edu.itba.paw.models;

public enum Step {

    NULL (1, "Error"),
    ENTRADA (2, "Entrada"),
    PRINCIPAL(3, "Plato principal"),
    POSTRE(4, "Postre");

    private String name;
    private int code;

    Step(int code, String name){
        this.code = code;
        this.name=name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public static Step fromCode(int code){
        for(Step step : Step.values()){
            if(step.getCode() == code){
                return step;
            }
        }
        return null;
    }

}
