package ar.edu.itba.paw.models;

public class Category {

    private int id_category;
    private String name;
    private int cant;

    public Category(int id_category, String name, int cant) {
        this.id_category = id_category;
        this.name = name;
        this.cant = cant;
    }

    public int getId() {
        return id_category;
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


