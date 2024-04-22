package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    Optional<User> findById(int id);
    User login(String mail, String password);
    User register(final String first_name, final String last_name, final String email, final String password, final String phone);
    boolean mailAvailable(final String mail);
    Optional<User> findByMail(String username);
    void changePassword(String email,String password);
    void registerChef(int fk_neighborhood, String address, int fk_image, String mail);
    List<User> getChefs();

}
