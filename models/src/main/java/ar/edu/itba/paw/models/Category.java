package ar.edu.itba.paw.models;

public class Category {

    private long id_category;
    private String name;

    public Category(long id_category, String name) {
        this.id_category = id_category;
        this.name = name;
    }

    public long getId() {
        return id_category;
    }

    public String getName() {
        return name;
    }
}


