package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.text.DecimalFormat;
import java.util.Objects;

@Entity
@Table(name="dish")
public class Dish {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "dish_id_dish_seq")
    @Column(name="id_dish", nullable = false)
    @SequenceGenerator(sequenceName = "dish_id_dish_seq", name = "dish_id_dish_seq", allocationSize = 1)
    private int dishId;

    @Column(nullable = false, length = 255)
    private String name;


    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private boolean status;

    @Column(nullable = false)
    private Double price;

    @Enumerated(EnumType.ORDINAL)
    @Column(name="fk_step", nullable = false)
    private Step step;

    @ManyToOne
    @JoinColumn(name = "fk_category", nullable = false)
    private Category category;

    @Column(name="fk_image", nullable = false)
    private int fkImage;

    @ManyToOne
    @JoinColumn(name="fk_user", nullable = false)
    private Chef chef;

    @Column(name="deleted", nullable = false)
    private boolean deleted;



    public Dish(){
        // Just for hibernate
    }

    public Dish( String name, String description, int stock, boolean status, Double price, Step step, Category category, int fkImage, Chef chef, boolean deleted) {
        this.name = name;
        this.description = description;
        this.stock = stock;
        this.status = status;
        this.price = price;
        this.step = step;
        this.category = category;
        this.fkImage = fkImage;
        this.chef=chef;
        this.deleted=deleted;
    }

    public int getId() {
        return dishId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getStock() {
        return stock;
    }

    public boolean isStatus() {
        return status;
    }

    public Double getPrice() {
        return price;
    }

    public int getFkImage() {
        return fkImage;
    }

    public Chef getChef() {
        return chef;
    }

    public void setChef(Chef chef) {
        this.chef = chef;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public void setStep(Step step) {
        this.step = step;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setFkImage(int fkImage) {
        this.fkImage = fkImage;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
    public Step getStep() {
        return step;
    }

    public Category getCategory() {
        return category;
    }

    @Override
    public int hashCode() {
        return Objects.hash(dishId);
    }

    @Override
    public boolean equals(Object obj) {
        if(obj instanceof Dish)
            return dishId==(((Dish)obj).getId());
        return false;
    }


    public static class Builder{
        private int dishId;
        private String name;
        private String description;
        private int stock;
        private boolean status;
        private Double price;
        private Step step;
        private Category category;
        private int fkImage;
        private Chef chef;
        private boolean deleted;

        public Builder(String name,String description,int stock, boolean status, Double price, Step step, Category category, int fkImage, Chef chef, boolean deleted){
            this.name = name;
            this.description = description;
            this.stock = stock;
            this.status = status;
            this.price = price;
            this.step = step;
            this.category = category;
            this.fkImage = fkImage;
            this.chef=chef;
            this.deleted=deleted;
        }

        public Builder dishId(int dishId){
            this.dishId=dishId;
            return this;
        }

        public Dish build(){
            Dish dish = new Dish();
            dish.dishId=dishId;
            dish.description = description;
            dish.stock = stock;
            dish.status = status;
            dish.price = price;
            dish.step = step;
            dish.category = category;
            dish.fkImage = fkImage;
            dish.chef=chef;
            dish.deleted=deleted;
            return dish;
        }
    }
}