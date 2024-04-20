package ar.edu.itba.paw.models;

import java.text.DecimalFormat;

public class Dish {

    private int dish_id;
    private String name;
    private String description;
    private int stock;
    private boolean status;
    private Double price;
    private String phone;
    private String mail;
    private int fk_step;
    private int fk_category;
    private int fk_image;
    private int fk_neighborhood;
    private int dni;//todo hay que sacar dni de aca, no?

    public Dish(int dish_id, String name, String description, int stock, boolean status, Double price, String phone, String mail, int fk_step, int fk_category, int fk_image, int fk_neighborhood, int dni) {
        this.dish_id = dish_id;
        this.name = name;
        this.description = description;
        this.stock = stock;
        this.status = status;
        this.price = price;
        this.phone = phone;
        this.mail = mail;
        this.fk_step = fk_step;
        this.fk_category = fk_category;
        this.fk_image = fk_image;
        this.fk_neighborhood = fk_neighborhood;
        this.dni = dni;
    }


    public int getId() {
        return  dish_id;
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

    public String getPrice() {
        return this.getFormatedPrice();
    }

    public String getPhone() {
        return phone;
    }

    public String getMail() {
        return mail;
    }

    public int getFk_step() {
        return fk_step;
    }

    public int getFk_category() {
        return fk_category;
    }

    public int getFk_image() {
        return fk_image;
    }

    public int getFk_neighborhood() {
        return fk_neighborhood;
    }

    public String getFormatedPrice(){
        DecimalFormat formato = new DecimalFormat("#,###");
        return formato.format(this.price);
    }
}