package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserService {

    public Optional<User> findById(long id);

    public User create(String username);
}
