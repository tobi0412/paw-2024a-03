package ar.edu.itba.paw.models;

public class Neighborhood {

    private int idNeighborhood;
    private String name;
    private int cant;

    public Neighborhood(int idNeighborhood, String name, int cant) {
        this.idNeighborhood = idNeighborhood;
        this.name = name;
        this.cant = cant;
    }

    public int getId() {
        return idNeighborhood;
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
