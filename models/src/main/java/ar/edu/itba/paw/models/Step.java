package ar.edu.itba.paw.models;

public enum Step {

    ENTRADA ("Entrada"),PRINCIPAL("Plato principal"),POSTRE("Postre");
    private String name;

    Step(String name){
        this.name=name;
    }
}
