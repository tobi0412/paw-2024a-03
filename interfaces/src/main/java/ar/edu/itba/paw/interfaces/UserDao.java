package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserDao {
    Optional<User> findByDNI(int dni);

    Optional<User> findByUsername(String username);

    public User create(final int dni, final String email, final int phone_number, final int fkNeighborhood);

    User login(String mail, String password);
    User register(final String first_name, final String last_name, final String email, final String password, final String phone);
    boolean mailAvailable(final String mail);
}

