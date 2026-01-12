package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserService {
    Optional<User> findById(int id);

    /**
     * Finds a user by ID or throws UserNotFoundException if not found.
     * 
     * @param id The user ID
     * @return The user
     * @throws ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException if the user is not found
     */
    User findByIdOrThrow(int id);

    User register(final String firstName, final String lastName, final String email, final String password, final String phone);

    boolean mailAvailable(final String mail);

    Optional<User> findByMail(String username);

    void changePassword(String email,String password);

    void setIsChef(int idUser);

    String getUserName (int idUser);

    User editUser(int id, String firstName, String lastName, String phone);

}
