package ar.edu.itba.paw.models;

public class User {

    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private int phoneNumber;
    private String password;
    private boolean isChef;



    public User(int id, String firstName, String lastName, String email, int phoneNumber, String password, boolean isChef) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password =  password;
        this.isChef = isChef;
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getName(){
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public int getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    public boolean isChef() {
        return isChef;
    }

    public void setChef(boolean chef) {
        this.isChef = chef;
    }
}
