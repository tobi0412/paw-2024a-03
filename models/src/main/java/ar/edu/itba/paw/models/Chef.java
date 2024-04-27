package ar.edu.itba.paw.models;

import java.util.List;

public class Chef extends User {

    private int fk_neighborhood;
    private String address;
    private int fk_image;
    private String description;
    private List<Category> category_list;

    public Chef(int id, String first_name, String last_name, String email, int phone_number, String password, boolean is_chef, int fk_neighborhood, String address, int fk_image,  String description) {
        super(id,first_name,last_name,email,phone_number,password,is_chef);
        this.fk_neighborhood = fk_neighborhood;
        this.address = address;
        this.fk_image=fk_image;
        this.description = description;
    }

    public Chef(User u, int fk_neighborhood, String address, int fk_image,  String description ){
        super(u.getId(), u.getFirst_name(), u.getLast_name(), u.getEmail(), u.getPhone_number(), u.getPassword(), u.isIs_chef());
        this.fk_neighborhood = fk_neighborhood;
        this.address = address;
        this.fk_image = fk_image;
        this.description = description;
    }


    public int getFk_image() {
        return fk_image;
    }

    public int getFk_neighborhood() {
        return fk_neighborhood;
    }

    public void setFk_neighborhood(int fk_neighborhood) {
        this.fk_neighborhood = fk_neighborhood;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setFk_image(int fk_image) {
        this.fk_image = fk_image;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Category> getCategory_list() {
        return category_list;
    }

    public void setCategory_list(List<Category> category_list) {
        this.category_list = category_list;
    }
}
