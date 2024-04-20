package ar.edu.itba.paw.models;

public class Neighborhood {

    private int id_neighborhood;
    private String name;
    private int cant;

    public Neighborhood(int id_neighborhood, String name, int cant) {
        this.id_neighborhood = id_neighborhood;
        this.name = name;
        this.cant = cant;
    }

    public int getId() {
        return (int) id_neighborhood;
    }

    public String getName() {
        return name;
    }

    public int getCant() {
        return cant;
    }

    public void setCant(int cant) {
        this.cant = cant;
    }
}
