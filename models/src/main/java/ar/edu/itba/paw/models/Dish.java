package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.text.DecimalFormat;

@Entity
@Table(name="dish")
public class Dish {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "dish_id_seq")
    @Column(name="id_dish", nullable = false)
    @SequenceGenerator(sequenceName = "dish_id_seq", name = "dish_id_seq", allocationSize = 1)
    private int dishId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private boolean status;

    @Column(nullable = false, length = 255)
    private Double price;

    @Enumerated(EnumType.STRING)
    @Column(name="fk_step", nullable = false)
    private Step step;

    @ManyToOne
    @JoinColumn(name = "fk_category", nullable = false)
    private Category category;

    @Column(name="fk_image", nullable = false)
    private int fkImage;

    @Column(name="fk_user", nullable = false)
    private int fkUser;


    public Dish(){
        // Just for hibernate
    }

    public Dish( String name, String description, int stock, boolean status, Double price, Step step, Category category, int fkImage, int fkUser) {
        this.name = name;
        this.description = description;
        this.stock = stock;
        this.status = status;
        this.price = price;
        this.step = step;
        this.category = category;
        this.fkImage = fkImage;
        this.fkUser = fkUser;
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

    public int getFkUser() {
        return fkUser;
    }
}