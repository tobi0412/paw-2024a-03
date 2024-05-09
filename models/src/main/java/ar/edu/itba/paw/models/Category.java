package ar.edu.itba.paw.models;

public class Category {

    private int idCategory;
    private String name;
    private int cant;

    public Category(int idCategory, String name, int cant) {
        this.idCategory = idCategory;
        this.name = name;
        this.cant = cant;
    }

    public int getId() {
        return idCategory;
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


