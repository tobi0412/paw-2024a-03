package ar.edu.itba.paw.models;

public class Neighborhood {

    private long id_neighborhood;
    private String name;
    private int cant;

    public Neighborhood(long id_neighborhood, String name) {
        this.id_neighborhood = id_neighborhood;
        this.name = name;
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
