package ar.edu.itba.paw.models;

public class Dish {

    private long dish_id;
    private String name;
    private int dni;
    private String category;
    private String description;
    private int stock;
    private boolean status;
    private Double price;
    private String step;


    public Dish(long dish_id, String name, int dni, String category, String description, int stock, boolean status, Double price, String step) {
        this.dish_id = dish_id;
        this.name = name;
        this.dni = dni;
        this.category = category;
        this.description = description;
        this.stock = stock;
        this.status = status;
        this.price = price;
        this.step = step;
    }

    public long getDish_id() {
        return dish_id;
    }

    public String getName() {
        return name;
    }

    public int getDni() {
        return dni;
    }

    public String getCategory() {
        return category;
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

    public String getStep() {
        return step;
    }
}