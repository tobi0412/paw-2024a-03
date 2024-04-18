package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.models.User;
import org.springframework.security.core.userdetails.UserDetails;

public class PawUserDetails extends User {
    public PawUserDetails(int dni, String first_name, String last_name, String email, int phone_number, String address, int fkNeighborhood) {
        super(dni, first_name, last_name, email, phone_number, address, fkNeighborhood);
    }

    public PawUserDetails(int dni, String email, int phone_number, int fkNeighborhood) {
        super(dni, email, phone_number, fkNeighborhood);
    }
}
