package ar.edu.itba.paw.models;

public class Cooker extends User{

    private int fk_neighborhood;
    private String address;
    public Cooker(int id, String first_name, String last_name, String email, int phone_number, String password, int fk_neighborhood, String address) {
        super(id, first_name, last_name, email, phone_number, password);
        this.fk_neighborhood = fk_neighborhood;
        this.address = address;
    }
}
