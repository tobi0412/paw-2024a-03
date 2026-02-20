package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserService {
    Optional<User> findById(int id);

    User findByIdOrThrow(int id);

    User register(final String firstName, final String lastName, final String email, final String password, final String phone);

    boolean mailAvailable(final String mail);

    Optional<User> findByMail(String username);

    void changePassword(String email,String password);

    void setIsChef(int idUser);

    User editUser(int id, String firstName, String lastName, String phone);

    String getLanguage(int idUser);

    void setLanguage(int idUser, String language);

    void resetPasswordAndUpdateLanguage(int userId, String token, String newPassword, String repeatPassword, String language);

}
