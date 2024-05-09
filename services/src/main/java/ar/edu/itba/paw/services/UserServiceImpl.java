package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    private final static Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);


    @Autowired
    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<User> findById(int id) {
        LOGGER.atDebug().setMessage("Searching user {}").addArgument(id).log();
        return userDao.findById(id);
    }


    @Transactional (readOnly = true)
    @Override
    public User login(String mail, String password) {
        LOGGER.atDebug().setMessage("Login user with mail: {}").addArgument(mail).log();
        return userDao.login(mail,passwordEncoder.encode(password));
    }

    @Transactional (readOnly = false)
    @Override
    public User register(String first_name, String last_name, String email, String password, String phone) {
        LOGGER.atDebug()
                .setMessage("Register user with name:{}, surname: {}, mail: {}, phone: {}")
                .addArgument(first_name)
                .addArgument(last_name)
                .addArgument(email)
                .addArgument(phone)
                .log();
        return userDao.register(first_name,last_name,email,passwordEncoder.encode(password),phone);
    }

    @Transactional (readOnly = true)
    @Override
    public boolean mailAvailable(final String mail){
        LOGGER.atDebug().setMessage("Checking if mail {} is available").addArgument(mail).log();
        return userDao.mailAvailable(mail);
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<User> findByMail(String username) {
        LOGGER.atDebug().setMessage("Searching user with mail {}").addArgument(username).log();
        return userDao.findByMail(username);
    }

    @Transactional (readOnly = false)
    @Override
    public void changePassword(String email,String password){
        LOGGER.atDebug().setMessage("Changing password for user with email: {}").addArgument(email).log();
        userDao.changePassword(email,passwordEncoder.encode(password));
    }

    @Transactional (readOnly = false)
    @Override
    public void setIsChef(int id_user){
        LOGGER.atDebug().setMessage("Set chef for user with id: {}").addArgument(id_user).log();
        userDao.setIsChef(id_user);
    }

}
