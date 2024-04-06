package ar.edu.itba.paw.models;

public class Neighborhood {

    private long id_neighborhood;
    private String name;

    public Neighborhood(long id_neighborhood, String name) {
        this.id_neighborhood = id_neighborhood;
        this.name = name;
    }

    public long getId() {
        return id_neighborhood;
    }

    public String getName() {
        return name;
    }
}
