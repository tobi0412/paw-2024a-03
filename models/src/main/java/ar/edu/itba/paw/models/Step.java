package ar.edu.itba.paw.models;

public enum Step {

    ENTRADA (1, "Entrada"),
    PRINCIPAL(2, "Plato principal"),
    POSTRE(3, "Postre");
    private String name;
    private int code;

    Step(int code, String name){
        this.code = code;
        this.name=name;
    }
}
