package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;

    @Autowired
    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public Optional<User> findByDNI(int dni) {
        return userDao.findByDNI(dni);
    }

    @Override
    public User create(int dni, String email, int phone_number, int fkNeighborhood) { return userDao.create(dni, email, phone_number, fkNeighborhood);}

    // TODO: cambiar a mail
    @Override
    public Optional<User> findByUsername(String username) {
        return userDao.findByDNI(1);
    }

    @Override
    public User login(String mail, String password){return userDao.login(mail,password);}

    @Override
    public User register(String first_name, String last_name, String email, String password, String phone) {
        return userDao.register(first_name,last_name,email,password,phone);
    }

    @Override
    public boolean mailAvailable(final String mail){
        return userDao.mailAvailable(mail);
    }


}
