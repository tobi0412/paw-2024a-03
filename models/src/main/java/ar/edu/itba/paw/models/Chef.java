package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name="chef")
@PrimaryKeyJoinColumn(name="id_chef")
public class Chef extends User {

//    @Id
//    @Column(name="id_chef", nullable = false)
//    private int idChef;

    @ManyToOne
    @JoinColumn(name = "fk_neighborhood", nullable = false)
    private Neighborhood neighborhood;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(name="fk_image", nullable = false)
    private int fkImage;

    @Column(nullable = false)
    private String description;
//
//    @ManyToMany
//    @JoinTable(
//            name = "chef_category",
//            joinColumns = @JoinColumn(name = "id_chef"),
//            inverseJoinColumns = @JoinColumn(name = "id_category")
//    )
    @Transient
    private List<Category> categoryList;

    public Chef(String firstName, String lastName, String email, String phoneNumber, String password, boolean isChef, Neighborhood neighborhood, String address, int fkImage,  String description) {
        super(firstName,lastName,email,phoneNumber,password,isChef);
        this.neighborhood = neighborhood;
        this.address = address;
        this.fkImage=fkImage;
        this.description = description;
    }

    public Chef(User u, Neighborhood neighborhood, String address, int fkImage,  String description ){
        super(u.getFirstName(), u.getLastName(), u.getEmail(), u.getPhoneNumber(), u.getPassword(), u.isIsChef());
        this.neighborhood = neighborhood;
        this.address = address;
        this.fkImage = fkImage;
        this.description = description;
    }

    public Chef() {
        // Just for hibernate
    }


    public int getFkImage() {
        return fkImage;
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
