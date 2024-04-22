package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public User create(String username, String password) {
        //return login(username,password);
        return login(username, passwordEncoder.encode(password));
    }

    @Override
    public Optional<User> findById(int id) {
        return userDao.findById(id);
    }


    @Override
    public User login(String mail, String password){return userDao.login(mail,password);}

    @Override
    public User register(String first_name, String last_name, String email, String password, String phone) {
        return userDao.register(first_name,last_name,email,passwordEncoder.encode(password),phone);
        //return userDao.register(first_name,last_name,email,password,phone);
    }

    @Override
    public boolean mailAvailable(final String mail){
        return userDao.mailAvailable(mail);
    }

    @Override
    public Optional<User> findByMail(String username) {
        return userDao.findByMail(username);
    }

    @Override
    public void changePassword(String email,String password){
        userDao.changePassword(email,passwordEncoder.encode(password));
    }

    @Override
    public void registerChef(int fk_neighborhood, String address, int fk_image, String mail) {
        userDao.registerChef(fk_neighborhood,address,fk_image,mail);
    }
    @Override
    public List<User> getChefs() { return userDao.getChefs(); }

}
