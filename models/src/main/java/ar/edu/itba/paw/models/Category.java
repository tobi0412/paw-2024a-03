package ar.edu.itba.paw.models;

public class Category {

    private long id_category;
    private String name;
    private int cant;

    public Category(long id_category, String name) {
        this.id_category = id_category;
        this.name = name;
    }

    public int getId() {
        return (int) id_category;
    }

    public String getName() {
        return name;
    }
    public void setCant(int cant){
        this.cant = cant;
    }
    public int getCant(){
        return this.cant;
    }
}


