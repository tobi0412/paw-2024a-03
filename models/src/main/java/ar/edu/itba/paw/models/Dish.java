package ar.edu.itba.paw.models;

import java.text.DecimalFormat;

public class Dish {

    private int dishId;
    private String name;
    private String description;
    private int stock;
    private boolean status;
    private Double price;
    // Ver si podemos mover el formatedPrice al front, no pude hacerlo de ninguna forma mejor
    private String formatedPrice;
    private int fkStep;
    private int fkCategory;
    private int fkImage;
    private int fkUser;


    public Dish(int dishId, String name, String description, int stock, boolean status, Double price, int fkStep, int fkCategory, int fkImage, int fkUser) {
        this.dishId = dishId;
        this.name = name;
        this.description = description;
        this.stock = stock;
        this.status = status;
        this.price = price;
        DecimalFormat formatoMoneda = new DecimalFormat("#,###");
        this.formatedPrice = formatoMoneda.format(price);
        this.fkStep = fkStep;
        this.fkCategory = fkCategory;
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

    public int getFkStep() {
        return fkStep;
    }

    public int getFkCategory() {
        return fkCategory;
    }

    public int getFkImage() {
        return fkImage;
    }


    public String getFormatedPrice(){
        return formatedPrice;
    }
    public void setFormatedPrice(String formatedPrice) {
        this.formatedPrice = formatedPrice;
    }


    public int getFkUser() {
        return fkUser;
    }
}