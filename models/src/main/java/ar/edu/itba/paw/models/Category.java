package ar.edu.itba.paw.models;

import javax.persistence.*;

@Entity
@Table(name="category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "category_id_seq")
    @Column(name="id_category", nullable = false)
    @SequenceGenerator(sequenceName = "category_id_seq", name = "category_id_seq", allocationSize = 1)
    private int idCategory;

    @Column(nullable = false)
    private String name;
    private int cant;

    public Category(int idCategory, String name, int cant) {
        this.idCategory = idCategory;
        this.name = name;
        this.cant = cant;
    }

    public Category(int idCategory,String name){
        new Category(idCategory,name,0);
    }

    public Category() {
        //Just for hibernate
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


