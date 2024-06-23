package ar.edu.itba.paw.models;

import javax.persistence.*;

@Entity
@Table(name="category")
public class Category {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "category_id_category_seq")
    @Column(name="id_category", nullable = false)
    @SequenceGenerator(sequenceName = "category_id_category_seq", name = "category_id_category_seq", allocationSize = 1)
    private int idCategory;

    @Column(nullable = false)
    private String name;
    @Transient
    private int cant;

    public Category( String name, int cant) {
        this.name = name;
        this.cant = cant;
    }

    public Category(String name){
        this(name,0);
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
    public void setIdCategory(int idCategory) {
        this.idCategory = idCategory;
    }

    public static class Builder {
        private int idCategory;
        private String name;


        public Builder(String name) {
            this.name = name;
        }

       public Builder categoryId(int idCategory){
            this.idCategory=idCategory;
            return this;
       }

       public Category build(){
            Category category = new Category();
            category.idCategory=idCategory;
            category.name=name;
            return category;
       }
    }
}


