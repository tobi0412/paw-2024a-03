package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name="chef")
@PrimaryKeyJoinColumn(name="id_chef")
public class Chef extends User {

    @ManyToOne
    @JoinColumn(name = "fk_neighborhood", nullable = false)
    private Neighborhood neighborhood;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(name="fk_image", nullable = false)
    private int fkImage;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private boolean cash;

    @Column(nullable = false)
    private boolean transfer;

    @Column(nullable = false, length = 255)
    private String cbu;

    @Column(nullable = false)
    private int ratingQty;

    @Column(nullable = false)
    private Double rating;


    @Transient
    private List<Category> categoryList;

    public Chef(String firstName, String lastName, String email, String phoneNumber, String password, boolean isChef, Neighborhood neighborhood, String address, int fkImage,  String description, boolean cash, boolean transfer, String cbu, Double rating, int ratingQty) {
        super(firstName,lastName,email,phoneNumber,password,isChef);
        this.neighborhood = neighborhood;
        this.address = address;
        this.fkImage=fkImage;
        this.description = description;
        this.cash=cash;
        this.transfer=transfer;
        this.cbu=cbu;
        this.ratingQty=ratingQty;
        this.rating=rating;
    }

    public Chef(User u, Neighborhood neighborhood, String address, int fkImage,  String description, boolean cash, boolean transfer, String cbu, Double rating, int ratingQty){
        super(u.getFirstName(), u.getLastName(), u.getEmail(), u.getPhoneNumber(), u.getPassword(), u.isIsChef());
        this.neighborhood = neighborhood;
        this.address = address;
        this.fkImage = fkImage;
        this.description = description;
        this.cash=cash;
        this.transfer=transfer;
        this.cbu=cbu;
        this.ratingQty=ratingQty;
        this.rating=rating;
    }

    public Chef() {
        // Just for hibernate
    }

    public Neighborhood getNeighborhood() {
        return neighborhood;
    }

    public void setNeighborhood(Neighborhood neighborhood) {
        this.neighborhood = neighborhood;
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

    public boolean isCash() {
        return cash;
    }

    public void setCash(boolean cash) {
        this.cash = cash;
    }

    public boolean isTransfer() {
        return transfer;
    }

    public void setTransfer(boolean transfer) {
        this.transfer = transfer;
    }

    public String getCbu() {
        return cbu;
    }

    public void setCbu(String cbu) {
        this.cbu = cbu;
    }

    public Double getRating(){
        return rating;
    }

    public int getRatingQty() {
        return ratingQty;
    }

    public void rate(int rating){
        this.rating = (this.rating * ratingQty + rating) / (++ratingQty);
    }

    public static class Builder{
        private String firstName;
        private String lastName;
        private String email;
        private String phoneNumber;
        private String password;
        private boolean isChef;
        private int userId;
        private Neighborhood neighborhood;
        private String address;
        private int fkImage;
        private String description;
        private boolean cash;
        private boolean transfer;
        private String cbu;
        private int ratingQty;
        private Double rating;

        public Builder(String email, String firstName, String lastName, String password, String phoneNumber, boolean isChef,Neighborhood neighborhood, String address, int fkImage,  String description, boolean cash, boolean transfer, String cbu, Double rating, int ratingQty) {
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.password = password;
            this.phoneNumber = phoneNumber;
            this.isChef = isChef;
            this.neighborhood = neighborhood;
            this.address = address;
            this.fkImage=fkImage;
            this.description = description;
            this.cash=cash;
            this.transfer=transfer;
            this.cbu=cbu;
            this.ratingQty=ratingQty;
            this.rating=rating;
        }

        public Builder chefId(int chefId){
            this.userId=chefId;
            return this;
        }

        public Chef build(){
            Chef chef = new Chef();
            chef.setId(userId);
            chef.setEmail(email);
            chef.setFirstName(firstName);
            chef.setLastName(lastName);
            chef.setPassword(password);
            chef.setPhoneNumber(phoneNumber);
            chef.setChef(true);
            chef.neighborhood = neighborhood;
            chef.address = address;
            chef.fkImage=fkImage;
            chef.description = description;
            chef.cash=cash;
            chef.transfer=transfer;
            chef.cbu=cbu;
            chef.ratingQty=ratingQty;
            chef.rating=rating;
            return chef;
        }
    }
}
