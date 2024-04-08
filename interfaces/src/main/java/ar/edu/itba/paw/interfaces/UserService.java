package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserService {

    Optional<User> findByDNI(int dni);

    User create(int dni, String email, int phone_number, int fkNeighborhood);
}
