package ar.edu.itba.paw.models;

import java.util.List;

public class Chef extends User {

    private int fkNeighborhood;
    private String address;
    private int fkImage;
    private String description;
    private List<Category> categoryList;

    public Chef(int id, String firstName, String lastName, String email, int phoneNumber, String password, boolean isChef, int fkNeighborhood, String address, int fkImage,  String description) {
        super(id,firstName,lastName,email,phoneNumber,password,isChef);
        this.fkNeighborhood = fkNeighborhood;
        this.address = address;
        this.fkImage=fkImage;
        this.description = description;
    }

    public Chef(User u, int fkNeighborhood, String address, int fkImage,  String description ){
        super(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(), u.getPhoneNumber(), u.getPassword(), u.isIsChef());
        this.fkNeighborhood = fkNeighborhood;
        this.address = address;
        this.fkImage = fkImage;
        this.description = description;
    }


    public int getFkImage() {
        return fkImage;
    }

    public int getFkNeighborhood() {
        return fkNeighborhood;
    }

    public void setFkNeighborhood(int fk_neighborhood) {
        this.fkNeighborhood = fk_neighborhood;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setFkImage(int fk_image) {
        this.fkImage = fk_image;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Category> getCategoryList() {
        return categoryList;
    }

    public void setCategoryList(List<Category> category_list) {
        this.categoryList = category_list;
    }
}
