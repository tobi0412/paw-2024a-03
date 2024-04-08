package ar.edu.itba.paw.models;

public class User {

    private int dni;
    private String first_name;
    private String last_name;
    private String email;
    private int phone_number;
    private String address;
    private int fkNeighborhood;


    public User(int dni, String first_name, String last_name, String email, int phone_number, String address, int fkNeighborhood) {
        this.dni = dni;
        this.first_name = first_name;
        this.last_name = last_name;
        this.email = email;
        this.phone_number = phone_number;
        this.address = address;
        this.fkNeighborhood = fkNeighborhood;
    }
    public User(int dni,String email, int phone_number, int fkNeighborhood) {
        this.dni = dni;
        this.email = email;
        this.phone_number = phone_number;
        this.fkNeighborhood = fkNeighborhood;

    }

    public int getDni() {
        return dni;
    }

    public String getFirst_name() {
        return first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public String getEmail() {
        return email;
    }

    public int getPhone_number() {
        return phone_number;
    }

    public String getAddress() {
        return address;
    }

    public int getFkNeighborhood() {
        return fkNeighborhood;
    }

    @Override
    public String toString() {
        return first_name+ " " + last_name;
    }

}
