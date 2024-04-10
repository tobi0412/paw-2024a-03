package ar.edu.itba.paw.models;

public class Dish {

    private long dish_id;
    private String name;
    private String description;
    private int stock;
    private boolean status;
    private Double price;
    private String phone;
    private String mail;
    private long fk_step;
    private long fk_category;
    private long fk_image;
    private long fk_neighborhood;
    private int dni;

    public Dish(long dish_id, String name, String description, int stock, boolean status, Double price, String phone, String mail, long fk_step, long fk_category, long fk_image, long fk_neighborhood, int dni) {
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


    public long getId() {
        return dish_id;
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

    public String getPhone() {
        return phone;
    }

    public String getMail() {
        return mail;
    }

    public long getFk_step() {
        return fk_step;
    }

    public long getFk_category() {
        return fk_category;
    }

    public long getFk_image() {
        return fk_image;
    }

    public long getFk_neighborhood() {
        return fk_neighborhood;
    }
}