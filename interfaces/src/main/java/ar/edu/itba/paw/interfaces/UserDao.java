package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserDao {
    Optional<User> findByDNI(int dni);

    public User create(final int dni, final String email, final int phone_number, final int fkNeighborhood);
}

