package ar.edu.itba.paw.models;

public class User {

    private int id;
    private String first_name;
    private String last_name;
    private String email;
    private int phone_number;
    private String password;
    private int fk_neighborhood;
    private String address;
    private int fk_image;
    private boolean is_chef;


    public User(int id, String first_name, String last_name, String email, int phone_number, String password, int fk_neighborhood, String address, int fk_image, boolean is_chef) {
        this.id = id;
        this.first_name = first_name;
        this.last_name = last_name;
        this.email = email;
        this.phone_number = phone_number;
        this.password =  password;
        this.fk_neighborhood = fk_neighborhood;
        this.address = address;
        this.fk_image=fk_image;
        this.is_chef=is_chef;
    }

    public int getId() {
        return id;
    }

    public String getFirst_name() {
        return first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public String getName(){
        return first_name + " " + last_name;
    }

    public String getEmail() {
        return email;
    }

    public int getPhone_number() {
        return phone_number;
    }


    @Override
    public String toString() {
        return first_name+ " " + last_name;
    }


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getFk_image() {
        return fk_image;
    }

    public boolean getIs_chef(){
        return is_chef;
    }
}
